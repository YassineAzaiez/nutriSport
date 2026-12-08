package com.example.nutrisport.architecture

import com.lemonappdev.konsist.api.Konsist
import java.io.File
import kotlin.test.assertTrue

/**
 * What the rules need to know about a source file. Rules work on this instead of on Konsist
 * types, so that RulesSelfTest can feed them deliberately broken files.
 */
data class SourceFile(
    /** From the project root, e.g. /feature/cart/src/commonMain/kotlin/com/example/cart/ui/CartViewModel.kt */
    val path: String,
    val packageName: String = "",
    val imports: List<String> = emptyList(),
    val classes: List<SourceClass> = emptyList(),
    val interfaces: List<String> = emptyList(),
) {
    /** Folders below the source root, e.g. [com, example, cart, ui]. */
    val folders: List<String> get() = path.substringAfter("/kotlin/").split('/').dropLast(1)

    /** `core`, `feature` or `shared`. */
    val group: String get() = path.split('/')[1]

    /** Module folder inside the group, e.g. `cart`. */
    val module: String get() = path.split('/')[2]
}

data class SourceClass(
    val name: String,
    val parents: List<String> = emptyList(),
    val interfaceParents: List<String> = emptyList(),
    val isInternalOrPrivate: Boolean = false,
    val hasMutableProperty: Boolean = false,
)

private val productionPath = Regex("^/(core|feature|shared)/.*src/[A-Za-z]*[Mm]ain/kotlin/")

val projectSources: List<SourceFile> by lazy {
    val files = Konsist.scopeFromProject().files
        .map { it to it.projectPath.replace('\\', '/') }
        .filter { (_, path) -> productionPath.containsMatchIn(path) }
        .map { (file, path) ->
            SourceFile(
                path = path,
                packageName = file.packagee?.name.orEmpty(),
                imports = file.imports.map { it.name },
                classes = file.classes().map { declared ->
                    SourceClass(
                        name = declared.name,
                        parents = declared.parents().map { it.name.substringBefore('<') },
                        interfaceParents = declared.parentInterfaces().map { it.name.substringBefore('<') },
                        isInternalOrPrivate = declared.hasInternalModifier || declared.hasPrivateModifier,
                        hasMutableProperty = declared.properties().any { it.isVar },
                    )
                },
                interfaces = file.interfaces().map { it.name },
            )
        }
    // Fails instead of letting every rule pass because nothing was scanned.
    assertTrue(files.isNotEmpty(), "No production sources found")
    files
}

val projectRoot = File(checkNotNull(System.getProperty("project.root")))

val featureModules: List<String> by lazy { buildFiles("feature").keys.map { it.split('/')[1] } }

/** Build files of the modules directly inside `<group>/`, as path to content. */
fun buildFiles(group: String): Map<String, String> {
    val files = File(projectRoot, group).listFiles().orEmpty()
        .map { File(it, "build.gradle.kts") }
        .filter { it.isFile }
        .associate { it.relativeTo(projectRoot).invariantSeparatorsPath to it.readText() }
    assertTrue(files.isNotEmpty(), "No build files found in $group/")
    return files
}

fun assertNoViolations(rule: String, violations: List<String>) {
    assertTrue(violations.isEmpty(), "$rule\n" + violations.joinToString("\n"))
}
