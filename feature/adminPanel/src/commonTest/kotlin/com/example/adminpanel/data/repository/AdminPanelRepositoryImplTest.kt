package com.example.adminpanel.data.repository

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.example.adminpanel.domain.ProductRequest
import com.example.adminpanel.domain.model.ImageFile
import com.example.adminpanel.fakes.FakeAdminPanelDataSource
import com.example.data.helpers.ApiResult
import com.example.data.helpers.fireBaseService.FirestoreApiException
import com.example.data.helpers.fireBaseService.FirestoreExceptionCode
import com.example.data.models.ProductModel
import com.example.domain.Result
import com.example.domain.entities.Product
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class AdminPanelRepositoryImplTest {

    private val dataSource = FakeAdminPanelDataSource()
    private val repository = AdminPanelRepositoryImpl(dataSource)

    private val model = ProductModel(
        id = "p1",
        createdAt = 1_000L,
        modifiedAt = 2_000L,
        title = "Whey Protein",
        description = "A protein powder for recovery",
        thumbnail = null,
        category = "Protein",
        flavors = listOf("Chocolate"),
        weight = 900,
        price = 29.99,
        isPopular = true,
        isDiscounted = false,
        isNew = true
    )

    private val entity = Product(
        id = "p1",
        createdAt = 1_000L,
        modifiedAt = 2_000L,
        title = "Whey Protein",
        description = "A protein powder for recovery",
        thumbnail = null,
        category = "Protein",
        flavors = listOf("Chocolate"),
        weight = 900,
        price = 29.99,
        isPopular = true,
        isDiscounted = false,
        isNew = true
    )

    private val request = ProductRequest(
        createdAt = 1_000L,
        title = "Whey Protein",
        description = "A protein powder for recovery",
        thumbnail = null,
        category = "Protein",
        weight = 900,
        price = 29.99,
        isPopular = false,
        isDiscounted = false,
        isNew = false
    )

    /** Every data-source error and the domain error it must become. */
    private val errors: Map<ApiResult.Error, Result.Error> = mapOf(
        ApiResult.Error.Timeout to Result.Error.Timeout,
        ApiResult.Error.Unknown to Result.Error.Unknown(),
        firestore(FirestoreExceptionCode.NOT_FOUND) to Result.Error.NotFound,
        firestore(FirestoreExceptionCode.PERMISSION_DENIED) to Result.Error.PermissionDenied,
        firestore(FirestoreExceptionCode.UNAVAILABLE) to Result.Error.Network,
        firestore(FirestoreExceptionCode.UNKNOWN) to Result.Error.Unknown("boom")
    )

    private fun firestore(code: FirestoreExceptionCode) =
        ApiResult.Error.FirestoreError(FirestoreApiException("boom", code = code))

    @Test
    fun `products become domain products with every field kept`() = runTest {
        dataSource.productsResult = ApiResult.Success(listOf(model, model.copy(id = "p2")))

        val result = repository.getProducts("whey")

        assertThat(result).isEqualTo(Result.Success(listOf(entity, entity.copy(id = "p2"))))
        assertThat(dataSource.calls).containsExactly("getProducts:whey")
    }

    @Test
    fun `no query is passed on as no query`() = runTest {
        repository.getProducts()

        assertThat(dataSource.calls).containsExactly("getProducts:null")
    }

    @Test
    fun `a single product becomes a domain product`() = runTest {
        dataSource.productByIdResult = ApiResult.Success(model)

        assertThat(repository.getProductById("p1")).isEqualTo(Result.Success(entity))
    }

    @Test
    fun `reading products maps every data-source error`() = runTest {
        errors.forEach { (error, expected) ->
            dataSource.productsResult = error
            dataSource.productByIdResult = error

            assertThat(repository.getProducts(), name = "products, $error").isEqualTo(expected)
            assertThat(repository.getProductById("p1"), name = "product, $error").isEqualTo(expected)
        }
    }

    @Test
    fun `an image upload returns the download URL`() = runTest {
        val result = repository.uploadImageToStorage(ImageFile("content://picked.jpg"), "product_1.jpg")

        assertThat(result).isEqualTo(Result.Success("https://storage/product.jpg"))
        assertThat(dataSource.calls).containsExactly("uploadImage:content://picked.jpg:product_1.jpg")
    }

    @Test
    fun `image upload and delete map every data-source error`() = runTest {
        errors.forEach { (error, expected) ->
            dataSource.uploadResult = error
            dataSource.deleteImageResult = error

            assertThat(repository.uploadImageToStorage(ImageFile("x"), "x.jpg"), name = "upload, $error")
                .isEqualTo(expected)
            assertThat(repository.deleteImageFromStorage("url"), name = "delete image, $error")
                .isEqualTo(expected)
        }
    }

    @Test
    fun `an image delete succeeds with no value`() = runTest {
        assertThat(repository.deleteImageFromStorage("https://storage/p1.jpg")).isEqualTo(Result.Success(Unit))
        assertThat(dataSource.calls).containsExactly("deleteImage:https://storage/p1.jpg")
    }

    @Test
    fun `add, update and delete pass on the product and its id`() = runTest {
        assertThat(repository.addProduct(request)).isEqualTo(Result.Success(Unit))
        assertThat(repository.updateProduct("p1", request)).isEqualTo(Result.Success(Unit))
        assertThat(repository.deleteProduct("p1")).isEqualTo(Result.Success(Unit))

        assertThat(dataSource.calls).containsExactly("addProduct:Whey Protein", "updateProduct:p1", "deleteProduct:p1")
    }

    @Test
    fun `add, update and delete map every data-source error`() = runTest {
        errors.forEach { (error, expected) ->
            dataSource.writeResult = error

            assertThat(repository.addProduct(request), name = "add, $error").isEqualTo(expected)
            assertThat(repository.updateProduct("p1", request), name = "update, $error").isEqualTo(expected)
            assertThat(repository.deleteProduct("p1"), name = "delete, $error").isEqualTo(expected)
        }
    }
}
