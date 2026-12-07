package com.example.nutrisport.architecture

import java.io.File
import kotlin.test.Test

/** Which modules may know about which. */
class ModuleBoundariesTest {

    private val featureNames = File(projectRoot, "feature").listFiles().orEmpty()
        .filter { File(it, "build.gradle.kts").isFile }
        .map { it.name }

    // Packages are the lower-cased module name, e.g. feature/adminPanel -> com.example.adminpanel
    private val featurePackages = featureNames.map { "com.example.${it.lowercase()}." }

    private val featureDependency = Regex("""projects\.feature\.|["']:feature:""")

    private fun File.declaresFeature(): Boolean =
        readLines().any { !it.trimStart().startsWith("//") && featureDependency.containsMatchIn(it) }

    @Test
    fun `features do not import other features`() {
        val violations = productionFiles { it.relativePath.startsWith("/feature/") }.flatMap { file ->
            val own = "com.example.${file.relativePath.split('/')[2].lowercase()}."
            file.importNames
                .filter { import -> featurePackages.any { it != own && import.startsWith(it) } }
                .map { "${file.relativePath} imports $it" }
        }
        assertNoViolations("A feature must not use another feature:", violations)
    }

    @Test
    fun `features do not declare dependencies on other features`() {
        assertNoViolations(
            "A feature build file must not declare another feature:",
            buildFiles("feature")
                .filter { it.declaresFeature() }
                .map { it.relativeTo(projectRoot).invariantSeparatorsPath },
        )
    }

    @Test
    fun `core does not import features`() {
        productionFiles { it.relativePath.startsWith("/core/") }
            .assertNoImports("core must not use a feature:") { import ->
                featurePackages.any { import.startsWith(it) }
            }
    }

    @Test
    fun `core does not declare dependencies on features`() {
        assertNoViolations(
            "A core build file must not declare a feature:",
            buildFiles("core")
                .filter { it.declaresFeature() }
                .map { it.relativeTo(projectRoot).invariantSeparatorsPath },
        )
    }

    @Test
    fun `design system does not import the data layer`() {
        productionFiles { it.relativePath.startsWith("/core/systemDesign/") }
            .assertNoImports("UI components must not know how data is stored:") { it.isAppLayer("data") }
    }
}
