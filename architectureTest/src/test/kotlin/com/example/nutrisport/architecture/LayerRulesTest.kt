package com.example.nutrisport.architecture

import org.junit.Ignore
import kotlin.test.Test

/**
 * The project against the Clean Architecture dependency rule (data and ui depend on domain,
 * never the reverse), plus Google's recommendations for repositories, ViewModels and
 * module visibility.
 *
 * A rule the code does not meet yet is ignored with the reason. Fix the code and remove
 * the annotation; do not loosen the rule.
 */
class LayerRulesTest {

    @Test
    fun `domain does not import ui or data`() = assertNoViolations(
        "domain must not depend on outer layers:",
        Rules.domainImportingOuterLayers(projectSources),
    )

    @Test
    fun `domain does not import frameworks`() = assertNoViolations(
        "domain must be plain Kotlin:",
        Rules.domainImportingFrameworks(projectSources),
    )

    @Test
    fun `only data and di use the data layer`() = assertNoViolations(
        "Use domain types and repository interfaces instead:",
        Rules.dataUsedOutsideDataAndDi(projectSources),
    )

    @Test
    fun `ui and utils do not import Firebase`() = assertNoViolations(
        "ui and utils must not depend on Firebase:",
        Rules.firebaseInUiOrUtils(projectSources),
    )

    @Test
    fun `ViewModels do not depend on Context or Application`() = assertNoViolations(
        "ViewModels must not hold Android objects:",
        Rules.viewModelsUsingAndroidObjects(projectSources),
    )

    @Test
    fun `implementations in data are internal`() = assertNoViolations(
        "Modules expose interfaces, not implementations:",
        Rules.publicImplementationsInData(projectSources),
    )

    @Ignore("Waiting for the cart badge rework: CartStateHolder")
    @Test
    fun `domain holds no mutable state`() = assertNoViolations(
        "State belongs in the data or ui layer:",
        Rules.mutableStateInDomain(projectSources),
    )
}
