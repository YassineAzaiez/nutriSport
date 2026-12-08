package com.example.nutrisport.architecture

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests the rules themselves: each must reject a broken file and accept a correct one.
 * If someone weakens a rule, a test here fails.
 */
class RulesSelfTest {

    private fun file(
        location: String,
        vararg imports: String,
        packageName: String? = null,
        classes: List<SourceClass> = emptyList(),
        interfaces: List<String> = emptyList()
    ): SourceFile {
        // location: "feature/cart/com/example/cart/ui/CartScreen.kt"
        val (group, module, below) = location.split('/', limit = 3)
        return SourceFile(
            path = "/$group/$module/src/commonMain/kotlin/$below",
            packageName = packageName ?: below.substringBeforeLast('/').replace('/', '.'),
            imports = imports.toList(),
            classes = classes,
            interfaces = interfaces
        )
    }

    private fun cart(path: String, vararg imports: String) = file("feature/cart/com/example/cart/$path", *imports)

    private fun assertRejects(count: Int, violations: List<String>) =
        assertEquals(count, violations.size, violations.joinToString("\n"))

    @Test
    fun `a renamed, misspelled or missing layer folder is rejected`() {
        val bad = listOf(
            cart("presentation/CartScreen.kt"),
            cart("domian/Cart.kt"),
            cart("CartScreen.kt"),
            file("feature/cart/com/example/basket/ui/CartScreen.kt")
        )
        val good = listOf("data", "domain", "ui", "di", "utils").map { cart("$it/Some.kt") }

        assertRejects(bad.size, Rules.unknownFeatureFolders(bad + good))
    }

    @Test
    fun `a package that differs from its folder is rejected`() {
        val bad = file("feature/cart/com/example/cart/data/CartStore.kt", packageName = "com.example.cart.store")

        assertRejects(1, Rules.packagesNotMatchingFolders(listOf(bad, cart("ui/CartScreen.kt"))))
    }

    @Test
    fun `importing another feature is rejected from a feature and from core`() {
        val files = listOf(
            cart("ui/CartScreen.kt", "com.example.profile.ui.ProfileScreen"),
            file("core/data/com/example/data/Store.kt", "com.example.cart.domain.CartRepository"),
            cart("ui/CartViewModel.kt", "com.example.cart.domain.CartRepository")
        )

        assertRejects(2, Rules.featureImports(files, listOf("cart", "profile")))
    }

    @Test
    fun `declaring a feature dependency is rejected but a comment is not`() {
        val buildFiles = mapOf(
            "feature/a/build.gradle.kts" to "implementation(projects.feature.cart)",
            "feature/b/build.gradle.kts" to "implementation(project(\":feature:cart\"))",
            "feature/c/build.gradle.kts" to "// implementation(projects.feature.cart)"
        )

        assertRejects(2, Rules.buildFilesDeclaringFeatures(buildFiles))
    }

    @Test
    fun `domain importing ui, data or a framework is rejected`() {
        val outer = cart("domain/UseCase.kt", "com.example.cart.ui.CartScreen", "com.example.data.models.CartModel")
        val framework = cart("domain/Repository.kt", "dev.gitlive.firebase.storage.File")

        assertRejects(2, Rules.domainImportingOuterLayers(listOf(outer)))
        assertRejects(1, Rules.domainImportingFrameworks(listOf(framework)))
    }

    @Test
    fun `using a data class outside data and di is rejected whatever its name`() {
        val files = listOf(
            cart("ui/CartViewModel.kt", "com.example.cart.data.CartRemoteSourse"),
            cart("utils/Helpers.kt", "com.example.data.*"),
            cart("di/CartModule.kt", "com.example.cart.data.CartRemoteSourse")
        )

        assertRejects(2, Rules.dataUsedOutsideDataAndDi(files))
    }

    @Test
    fun `Firebase is rejected in ui but allowed in utils and data`() {
        val import = "dev.gitlive.firebase.storage.File"
        val files =
            listOf(cart("ui/Screen.kt", import), cart("utils/Picker.kt", import), cart("data/Source.kt", import))

        assertRejects(1, Rules.firebaseInUi(files))
    }

    @Test
    fun `a ViewModel using Context is rejected even with a misspelled file name`() {
        val bad = file(
            "feature/cart/com/example/cart/ui/CartViewModle.kt",
            "android.content.Context",
            classes = listOf(SourceClass("CartViewModle", parents = listOf("ViewModel")))
        )

        assertRejects(1, Rules.viewModelsUsingAndroidObjects(listOf(bad)))
    }

    @Test
    fun `a public implementation in data is rejected whatever its name`() {
        val contract = file("feature/cart/com/example/cart/domain/Cart.kt", interfaces = listOf("CartGateway"))
        val implementations = file(
            "feature/cart/com/example/cart/data/Store.kt",
            classes = listOf(
                SourceClass("FirebaseCartStuff", interfaceParents = listOf("CartGateway")),
                SourceClass("HiddenCart", interfaceParents = listOf("CartGateway"), isInternalOrPrivate = true),
                // a class with the same name, not the interface
                SourceClass("CartError", parents = listOf("CartGateway"))
            )
        )

        assertRejects(1, Rules.publicImplementationsInData(listOf(contract, implementations)))
    }

    @Test
    fun `mutable state in domain is rejected`() {
        val files = listOf(
            cart("domain/Holder.kt", "kotlinx.coroutines.flow.MutableStateFlow"),
            file(
                "feature/cart/com/example/cart/domain/Counter.kt",
                classes = listOf(SourceClass("Counter", hasMutableProperty = true))
            ),
            cart("domain/Cart.kt", "kotlinx.coroutines.flow.Flow")
        )

        assertRejects(2, Rules.mutableStateInDomain(files))
    }
}
