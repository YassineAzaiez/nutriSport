package com.example.nutrisport.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import java.io.File
import kotlin.test.assertTrue

private val productionPath = Regex("^/(core|feature|shared)/.*src/[A-Za-z]*[Mm]ain/kotlin/")

private val allProductionFiles: List<KoFileDeclaration> by lazy {
    Konsist.scopeFromProject().files.filter { productionPath.containsMatchIn(it.relativePath) }
}

val KoFileDeclaration.relativePath: String
    get() = projectPath.replace('\\', '/')

/** Folders below the source root, e.g. [com, example, cart, domain, usecase]. */
val KoFileDeclaration.folders: List<String>
    get() = relativePath.substringAfter("/kotlin/").split('/').dropLast(1)

val KoFileDeclaration.importNames: List<String>
    get() = imports.map { it.name }

/** True for this app's own packages in the given layer, e.g. `com.example.cart.data.…`. */
fun String.isAppLayer(layer: String): Boolean =
    startsWith("com.example.") && layer in split('.')

/** Fails instead of passing silently when a filter matches nothing. */
fun productionFiles(filter: (KoFileDeclaration) -> Boolean = { true }): List<KoFileDeclaration> {
    val files = allProductionFiles.filter(filter)
    assertTrue(files.isNotEmpty(), "No files matched, so the rule checked nothing")
    return files
}

fun List<KoFileDeclaration>.assertNoImports(rule: String, forbidden: (String) -> Boolean) {
    assertNoViolations(
        rule,
        flatMap { file -> file.importNames.filter(forbidden).map { "${file.relativePath} imports $it" } },
    )
}

fun assertNoViolations(rule: String, violations: List<String>) {
    assertTrue(violations.isEmpty(), "$rule\n" + violations.joinToString("\n"))
}

val projectRoot = File(checkNotNull(System.getProperty("project.root")))

/** Build files of the modules directly inside `<group>/`. */
fun buildFiles(group: String): List<File> {
    val files = File(projectRoot, group).listFiles().orEmpty()
        .map { File(it, "build.gradle.kts") }
        .filter { it.isFile }
    assertTrue(files.isNotEmpty(), "No build files found in $group/")
    return files
}
