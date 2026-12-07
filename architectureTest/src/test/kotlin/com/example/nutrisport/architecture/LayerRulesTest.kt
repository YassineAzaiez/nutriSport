package com.example.nutrisport.architecture

import org.junit.Ignore
import kotlin.test.Test

/**
 * Clean Architecture dependency rule (data and ui depend on domain, never the reverse),
 * plus Google's recommendations for repositories, ViewModels and module visibility.
 *
 * A rule the code does not meet yet is ignored with the reason. Fix the code and remove
 * the annotation; do not loosen the rule.
 */
class LayerRulesTest {

    private val domainFiles get() = productionFiles { "domain" in it.folders }
    private val uiFiles get() = productionFiles { "ui" in it.folders }

    private val domainForbiddenLibraries = listOf(
        "android.", "androidx.", "org.jetbrains.compose.", "dev.gitlive.",
        "com.mmk.", "io.ktor.", "org.koin.",
    )

    @Test
    fun `domain does not import the ui layer`() {
        domainFiles.assertNoImports("domain must not depend on ui:") { it.isAppLayer("ui") }
    }

    @Ignore("Step 5: ShippingAddressModel is used by cart")
    @Test
    fun `domain does not import the data layer`() {
        domainFiles.assertNoImports("domain must not depend on data:") { it.isAppLayer("data") }
    }

    @Ignore("Firebase File (adminPanel), KMPAuthUser (auth), Compose resources (home)")
    @Test
    fun `domain does not import frameworks`() {
        domainFiles.assertNoImports("domain must be plain Kotlin:") { import ->
            domainForbiddenLibraries.any { import.startsWith(it) }
        }
    }

    @Ignore("Step 5: ShippingAddressModel is used by checkout")
    @Test
    fun `ui does not import the data layer`() {
        uiFiles.assertNoImports("ui must use domain types, not data types:") { it.isAppLayer("data") }
    }

    @Ignore("Step 6: Firebase File is used to upload product images")
    @Test
    fun `ui does not import Firebase`() {
        uiFiles.assertNoImports("ui must not depend on Firebase:") { it.startsWith("dev.gitlive.") }
    }

    @Test
    fun `only the data layer and DI use data sources`() {
        productionFiles { "data" !in it.folders && "di" !in it.folders }
            .assertNoImports("Data is reached through repositories:") { it.endsWith("DataSource") }
    }

    @Test
    fun `ViewModels do not depend on Context or Application`() {
        productionFiles { it.relativePath.endsWith("ViewModel.kt") }
            .assertNoImports("ViewModels must not hold Android objects:") {
                it == "android.content.Context" ||
                    it == "android.app.Application" ||
                    it == "androidx.lifecycle.AndroidViewModel"
            }
    }

    @Ignore("Waiting for the cart badge rework: CartStateHolder")
    @Test
    fun `domain holds no mutable state`() {
        val violations = domainFiles
            .filter { file ->
                file.importNames.any { it.startsWith("kotlinx.coroutines.flow.Mutable") } ||
                    file.classes().any { declared -> declared.properties().any { it.isVar } }
            }
            .map { it.relativePath }
        assertNoViolations("State belongs in the data or ui layer:", violations)
    }

    @Ignore("Step 8: implementations are still public")
    @Test
    fun `data source and repository implementations are internal`() {
        val implementationName = Regex("(DataSource|Repository)(Imp|Impl)?$")
        val violations = productionFiles { "data" in it.folders }.flatMap { file ->
            file.classes()
                .filter { implementationName.containsMatchIn(it.name) && !it.hasInternalModifier }
                .map { "${file.relativePath}: ${it.name}" }
        }
        assertNoViolations("Modules expose interfaces, not implementations:", violations)
    }
}
