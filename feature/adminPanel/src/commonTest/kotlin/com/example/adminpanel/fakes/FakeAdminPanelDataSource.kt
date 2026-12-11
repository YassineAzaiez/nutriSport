package com.example.adminpanel.fakes

import com.example.adminpanel.data.dataSource.AdminPanelDataSource
import com.example.adminpanel.domain.ProductRequest
import com.example.adminpanel.domain.model.ImageFile
import com.example.data.helpers.ApiResult
import com.example.data.models.ProductModel

/** In-memory [AdminPanelDataSource]. Each operation returns the result set on it and records its call. */
class FakeAdminPanelDataSource : AdminPanelDataSource {

    var productsResult: ApiResult<List<ProductModel>> = ApiResult.Success(emptyList())
    var productByIdResult: ApiResult<ProductModel> = ApiResult.Error.Unknown
    var writeResult: ApiResult<Unit> = ApiResult.Success(Unit)
    var uploadResult: ApiResult<String> = ApiResult.Success("https://storage/product.jpg")
    var deleteImageResult: ApiResult<Unit> = ApiResult.Success(Unit)

    val calls = mutableListOf<String>()

    override suspend fun addProduct(product: ProductRequest): ApiResult<Unit> {
        calls += "addProduct:${product.title}"
        return writeResult
    }

    override suspend fun updateProduct(id: String, product: ProductRequest): ApiResult<Unit> {
        calls += "updateProduct:$id"
        return writeResult
    }

    override suspend fun deleteProduct(id: String): ApiResult<Unit> {
        calls += "deleteProduct:$id"
        return writeResult
    }

    override suspend fun uploadImageToStorage(file: ImageFile, fileName: String): ApiResult<String> {
        calls += "uploadImage:${file.uri}:$fileName"
        return uploadResult
    }

    override suspend fun deleteImageFromStorage(imageUrl: String): ApiResult<Unit> {
        calls += "deleteImage:$imageUrl"
        return deleteImageResult
    }

    override suspend fun getProducts(query: String?): ApiResult<List<ProductModel>> {
        calls += "getProducts:$query"
        return productsResult
    }

    override suspend fun getProductById(id: String): ApiResult<ProductModel> {
        calls += "getProductById:$id"
        return productByIdResult
    }
}
