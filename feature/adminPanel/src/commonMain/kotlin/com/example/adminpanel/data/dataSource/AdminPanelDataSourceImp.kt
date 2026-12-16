package com.example.adminpanel.data.dataSource

import com.example.adminpanel.data.mapper.toStorageFile
import com.example.adminpanel.domain.ProductRequest
import com.example.adminpanel.domain.model.ImageFile
import com.example.data.helpers.ApiResult
import com.example.data.helpers.COLLECTION_PRODUCTS
import com.example.data.helpers.fireBaseService.FireBaseServiceApi
import com.example.data.helpers.fireBaseService.FirestoreApiException
import com.example.data.models.ProductModel
import dev.gitlive.firebase.firestore.Direction
import dev.gitlive.firebase.storage.FirebaseStorage
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

private const val UPLOAD_TIMEOUT_MS = 30_000L

internal class AdminPanelDataSourceImp(
    private val fireBaseService: FireBaseServiceApi,
    private val fireBaseStorage: Lazy<FirebaseStorage>
) : AdminPanelDataSource {
    override suspend fun addProduct(product: ProductRequest): ApiResult<Unit> = try {
        fireBaseService.add(
            kFireStoreKey = COLLECTION_PRODUCTS,
            data = product,
            strategy = ProductRequest.serializer()
        )
        ApiResult.Success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (exception: FirestoreApiException) {
        ApiResult.Error.FirestoreError(exception)
    } catch (_: Exception) {
        ApiResult.Error.Unknown
    }

    override suspend fun updateProduct(id: String, product: ProductRequest): ApiResult<Unit> = try {
        fireBaseService.update(
            id = id,
            kFireStoreKey = COLLECTION_PRODUCTS,
            data = product,
            strategy = ProductRequest.serializer()
        )
        ApiResult.Success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (exception: FirestoreApiException) {
        ApiResult.Error.FirestoreError(exception)
    } catch (_: Exception) {
        ApiResult.Error.Unknown
    }

    override suspend fun deleteProduct(id: String): ApiResult<Unit> = try {
        fireBaseService.remove(
            id = id,
            kFireStoreKey = COLLECTION_PRODUCTS
        )
        ApiResult.Success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (exception: FirestoreApiException) {
        ApiResult.Error.FirestoreError(exception)
    } catch (_: Exception) {
        ApiResult.Error.Unknown
    }

    override suspend fun getProducts(query: String?): ApiResult<List<ProductModel>> = try {
        val list = fireBaseService.getAllInCollection(
            COLLECTION_PRODUCTS,
            strategy = ProductModel.serializer()
        ) { collection ->
            if (!query.isNullOrBlank()) {
                val trimmed = query.trim()
                collection.orderBy("title", Direction.ASCENDING)
                    .startAtFieldValues { add(trimmed) }
                    .endAtFieldValues { add("$trimmed\uf8ff") }
            } else {
                collection.orderBy("createdAt", Direction.DESCENDING)
            }
        }

        ApiResult.Success(list)
    } catch (e: CancellationException) {
        throw e
    } catch (exception: FirestoreApiException) {
        ApiResult.Error.FirestoreError(exception)
    } catch (_: Exception) {
        ApiResult.Error.Unknown
    }

    override suspend fun getProductById(id: String): ApiResult<ProductModel> = try {
        val product = fireBaseService.get(
            id = id,
            kFireStoreKey = COLLECTION_PRODUCTS,
            strategy = ProductModel.serializer()
        )
        if (product != null) {
            ApiResult.Success(product)
        } else {
            ApiResult.Error.Unknown
        }
    } catch (e: CancellationException) {
        throw e
    } catch (exception: FirestoreApiException) {
        ApiResult.Error.FirestoreError(exception)
    } catch (_: Exception) {
        ApiResult.Error.Unknown
    }

    // Storage failures have no common type. Cancellation is rethrown.
    @Suppress("TooGenericExceptionCaught")
    @OptIn(ExperimentalUuidApi::class)
    override suspend fun uploadImageToStorage(file: ImageFile, fileName: String): ApiResult<String> {
        val extractedPath = extractStoragePathFromUrl(fileName)
        val storagePath = when {
            extractedPath != null -> extractedPath

            fileName.startsWith("images/") -> fileName

            fileName.isNotBlank() && !fileName.startsWith(
                "http://"
            ) && !fileName.startsWith("https://") -> "images/$fileName"

            else -> "images/product_${Clock.System.now().toEpochMilliseconds()}.jpg"
        }

        val imageRef = fireBaseStorage.value.reference.child(path = storagePath)

        return try {
            withTimeout(timeMillis = UPLOAD_TIMEOUT_MS) {
                imageRef.putFile(file.toStorageFile())
                val downloadUrl = imageRef.getDownloadUrl()
                ApiResult.Success(downloadUrl)
            }
        } catch (_: TimeoutCancellationException) {
            ApiResult.Error.Timeout
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }

    override suspend fun deleteImageFromStorage(imageUrl: String): ApiResult<Unit> {
        return try {
            val path = extractStoragePathFromUrl(imageUrl) ?: return ApiResult.Success(Unit)
            val imageRef = fireBaseStorage.value.reference.child(path)
            imageRef.delete()
            ApiResult.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }

    private fun extractStoragePathFromUrl(url: String): String? {
        // Empty when the URL has no "/o/" part.
        val path = url.substringAfter("/o/", missingDelimiterValue = "").substringBefore("?")
        return path.takeIf { it.isNotBlank() }?.replace("%2F", "/", ignoreCase = true)
    }
}
