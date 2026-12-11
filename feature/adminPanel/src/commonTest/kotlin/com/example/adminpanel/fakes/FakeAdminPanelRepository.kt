package com.example.adminpanel.fakes

import com.example.adminpanel.domain.ProductRequest
import com.example.adminpanel.domain.model.ImageFile
import com.example.adminpanel.domain.repository.AdminPanelRepository
import com.example.domain.Result
import com.example.domain.entities.Product
import kotlinx.coroutines.CompletableDeferred

/** In-memory [AdminPanelRepository]. Each operation returns the result set on it and records its call. */
class FakeAdminPanelRepository : AdminPanelRepository {

    var productsResult: Result<List<Product>> = Result.Success(emptyList())
    var productByIdResult: Result<Product> = Result.Error.NotFound
    var addResult: Result<Unit> = Result.Success(Unit)
    var updateResult: Result<Unit> = Result.Success(Unit)
    var deleteResult: Result<Unit> = Result.Success(Unit)
    var uploadResult: Result<String> = Result.Success("https://storage/product.jpg")
    var deleteImageResult: Result<Unit> = Result.Success(Unit)

    /** A query listed here suspends `getProducts` until its deferred completes, then returns its own result. */
    val pendingProducts = mutableMapOf<String?, CompletableDeferred<Result<List<Product>>>>()

    /** When set, `addProduct` suspends until it completes, to observe a save in flight. */
    var pendingAdd: CompletableDeferred<Result<Unit>>? = null

    /** When set, `updateProduct` suspends until it completes, to observe a save in flight. */
    var pendingUpdate: CompletableDeferred<Result<Unit>>? = null

    /** When set, `getProductById` suspends until it completes, as a real network call does. */
    var pendingProductById: CompletableDeferred<Result<Product>>? = null

    /** When set, `uploadImageToStorage` suspends until it completes, to observe an upload in flight. */
    var pendingUpload: CompletableDeferred<Result<String>>? = null

    val productQueries = mutableListOf<String?>()
    val added = mutableListOf<ProductRequest>()
    val updated = mutableListOf<Pair<String, ProductRequest>>()
    val deleted = mutableListOf<String>()
    val uploaded = mutableListOf<Pair<ImageFile, String>>()

    /** Every call, in order, e.g. "deleteImage:url" then "deleteProduct:id". */
    val calls = mutableListOf<String>()

    override suspend fun getProducts(query: String?): Result<List<Product>> {
        productQueries += query
        calls += "getProducts:$query"
        return pendingProducts[query]?.await() ?: productsResult
    }

    override suspend fun getProductById(id: String): Result<Product> {
        calls += "getProductById:$id"
        return pendingProductById?.await() ?: productByIdResult
    }

    override suspend fun addProduct(product: ProductRequest): Result<Unit> {
        added += product
        calls += "addProduct"
        return pendingAdd?.await() ?: addResult
    }

    override suspend fun updateProduct(id: String, product: ProductRequest): Result<Unit> {
        updated += id to product
        calls += "updateProduct:$id"
        return pendingUpdate?.await() ?: updateResult
    }

    override suspend fun deleteProduct(id: String): Result<Unit> {
        deleted += id
        calls += "deleteProduct:$id"
        return deleteResult
    }

    override suspend fun uploadImageToStorage(file: ImageFile, fileName: String): Result<String> {
        uploaded += file to fileName
        calls += "uploadImage:$fileName"
        return pendingUpload?.await() ?: uploadResult
    }

    override suspend fun deleteImageFromStorage(imageUrl: String): Result<Unit> {
        calls += "deleteImage:$imageUrl"
        return deleteImageResult
    }
}
