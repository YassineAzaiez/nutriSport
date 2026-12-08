package com.example.nutrisport.architecture

/**
 * Every rule returns its violations. The rules reject what they do not recognise, so a new
 * folder name or a typo fails instead of escaping the checks.
 */
object Rules {

    // ---- Structure: the other rules rely on these ----

    private val featureFolders = setOf("data", "domain", "ui", "di", "utils")

    /** A feature file lives in com/example/<feature>/<known folder>/. */
    fun unknownFeatureFolders(files: List<SourceFile>) = files
        .filter { it.group == "feature" }
        .filterNot {
            it.folders.take(3) == listOf("com", "example", it.module.lowercase()) &&
                it.folders.getOrNull(3) in featureFolders
        }
        .map { it.path }

    /** Imports are checked by package and layers by folder, so the two must agree. */
    fun packagesNotMatchingFolders(files: List<SourceFile>) = files
        .filter { it.packageName != it.folders.joinToString(".") }
        .map { "${it.path} declares package '${it.packageName}'" }

    // ---- Module boundaries ----

    fun featureImports(files: List<SourceFile>, features: List<String>): List<String> {
        val featurePackages = features.map { "com.example.${it.lowercase()}." }
        return files.filter { it.group == "feature" || it.group == "core" }.forbiddenImports { file, import ->
            val own = if (file.group == "feature") "com.example.${file.module.lowercase()}." else null
            featurePackages.any { it != own && import.startsWith(it) }
        }
    }

    private val featureDependency = Regex("""projects\.feature\.|["']:feature:""")

    fun buildFilesDeclaringFeatures(buildFiles: Map<String, String>) = buildFiles
        .filter { (_, content) ->
            content.lines().any { !it.trimStart().startsWith("//") && featureDependency.containsMatchIn(it) }
        }
        .keys.toList()

    // ---- Layers ----

    private val domainForbiddenLibraries = listOf(
        "android.",
        "androidx.",
        "org.jetbrains.compose.",
        "dev.gitlive.",
        "com.mmk.",
        "io.ktor.",
        "org.koin."
    )

    private fun String.isAppLayer(layer: String) = startsWith("com.example.") && layer in split('.')

    private fun List<SourceFile>.inFolder(folder: String) = filter { folder in it.folders }

    fun domainImportingOuterLayers(files: List<SourceFile>) = files.inFolder("domain")
        .forbiddenImports { _, import -> import.isAppLayer("ui") || import.isAppLayer("data") }

    fun domainImportingFrameworks(files: List<SourceFile>) = files.inFolder("domain")
        .forbiddenImports { _, import -> domainForbiddenLibraries.any { import.startsWith(it) } }

    /** Whatever a data class is called, only `data` and `di` code may use it. */
    fun dataUsedOutsideDataAndDi(files: List<SourceFile>) = files
        .filter { "data" !in it.folders && "di" !in it.folders }
        .forbiddenImports { _, import -> import.isAppLayer("data") }

    /** `utils` may hold Firebase helpers, so only `ui` is restricted. */
    fun firebaseInUi(files: List<SourceFile>) = files.inFolder("ui")
        .forbiddenImports { _, import -> import.startsWith("dev.gitlive.") }

    // ---- Classes, found by what they extend rather than by their name ----

    private val androidObjects = setOf(
        "android.content.Context",
        "android.app.Application",
        "androidx.lifecycle.AndroidViewModel"
    )

    fun viewModelsUsingAndroidObjects(files: List<SourceFile>) = files
        .filter { file -> file.classes.any { "ViewModel" in it.parents || "AndroidViewModel" in it.parents } }
        .forbiddenImports { _, import -> import in androidObjects }

    fun publicImplementationsInData(files: List<SourceFile>): List<String> {
        val projectInterfaces = files.flatMap { it.interfaces }.toSet()
        return files.inFolder("data").flatMap { file ->
            file.classes
                .filter { declared ->
                    !declared.isInternalOrPrivate &&
                        declared.interfaceParents.any { it in projectInterfaces }
                }
                .map { "${file.path}: ${it.name}" }
        }
    }

    fun mutableStateInDomain(files: List<SourceFile>) = files.inFolder("domain")
        .filter { file ->
            file.imports.any { it.startsWith("kotlinx.coroutines.flow.Mutable") } ||
                file.classes.any { it.hasMutableProperty }
        }
        .map { it.path }

    private fun List<SourceFile>.forbiddenImports(forbidden: (SourceFile, String) -> Boolean) =
        flatMap { file -> file.imports.filter { forbidden(file, it) }.map { "${file.path} imports $it" } }
}
