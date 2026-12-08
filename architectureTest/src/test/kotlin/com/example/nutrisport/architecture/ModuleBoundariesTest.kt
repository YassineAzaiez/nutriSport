package com.example.nutrisport.architecture

import kotlin.test.Test

/** The project against the structure and module rules. */
class ModuleBoundariesTest {

    @Test
    fun `features only contain known folders`() = assertNoViolations(
        "Use data, domain, ui, di or utils under com/example/<feature>/:",
        Rules.unknownFeatureFolders(projectSources),
    )

    @Test
    fun `packages match folders`() = assertNoViolations(
        "A package must match its folder:",
        Rules.packagesNotMatchingFolders(projectSources),
    )

    @Test
    fun `features and core do not import other features`() = assertNoViolations(
        "A module must not use a feature other than itself:",
        Rules.featureImports(projectSources, featureModules),
    )

    @Test
    fun `features and core do not declare dependencies on features`() = assertNoViolations(
        "A feature or core build file must not declare a feature:",
        Rules.buildFilesDeclaringFeatures(buildFiles("feature") + buildFiles("core")),
    )
}
