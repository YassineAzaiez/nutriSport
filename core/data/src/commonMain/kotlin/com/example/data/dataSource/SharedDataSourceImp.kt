package com.example.data.dataSource

import com.example.data.helpers.ApiResult
import com.example.data.helpers.COLLECTION_CUSTOMERS
import com.example.data.helpers.COLLECTION_PRODUCTS
import com.example.data.helpers.fireBaseService.FireBaseServiceApi
import com.example.data.helpers.fireBaseService.FirestoreApiException
import com.example.data.models.CartItemModel
import com.example.data.models.ProductModel
import dev.gitlive.firebase.firestore.Direction
import dev.gitlive.firebase.firestore.Query

internal class SharedDataSourceImp(
    private val fireBaseService: FireBaseServiceApi,
) : SharedDataSource {

    private fun cartPath(uid: String) = "$COLLECTION_CUSTOMERS/$uid/cart"

    private fun getCartItemId(productId: String, flavor: String): String {
        val trimmedFlavor = flavor.trim()
        return if (trimmedFlavor.isBlank()) productId else "${productId}_${trimmedFlavor.replace("/", "_").lowercase()}"
    }

    override suspend fun getProductById(id: String): ApiResult<ProductModel> {
        return try {
            val product = fireBaseService.get(
                id = id,
                kFireStoreKey = COLLECTION_PRODUCTS,
                strategy = ProductModel.serializer(),
            )
            if (product != null) {
                ApiResult.Success(product)
            } else {
                ApiResult.Error.Unknown
            }
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }

    override suspend fun getProducts(query: String?, category: String?): ApiResult<List<ProductModel>> {
        return try {
            val list = fireBaseService.getAllInCollection(
                COLLECTION_PRODUCTS,
                strategy = ProductModel.serializer(),
            ) { collection ->
                var q: Query = collection
                if (!category.isNullOrBlank()) {
                    q = q.where { "category" equalTo category }
                }
                if (!query.isNullOrBlank()) {
                    val trimmed = query.trim()
                    q = q.orderBy("title", Direction.ASCENDING)
                        .startAtFieldValues { add(trimmed) }
                        .endAtFieldValues { add("$trimmed\uf8ff") }
                } else {
                    q = q.orderBy("createdAt", Direction.DESCENDING)
                }
                q
            }

            ApiResult.Success(list)
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }

    override suspend fun addToCart(uid: String, cartItem: CartItemModel): ApiResult<Unit> {
        return try {
            val path = cartPath(uid)
            val cartItemId = cartItem.id.ifBlank { getCartItemId(cartItem.productId, cartItem.flavor) }
            val existingItem = fireBaseService.get(
                id = cartItemId,
                kFireStoreKey = path,
                strategy = CartItemModel.serializer(),
            )

            if (existingItem != null && existingItem.flavor.trim().equals(cartItem.flavor.trim(), ignoreCase = true)) {
                val updatedItem = existingItem.copy(quantity = existingItem.quantity + cartItem.quantity)
                fireBaseService.update(
                    id = cartItemId,
                    kFireStoreKey = path,
                    data = updatedItem,
                    strategy = CartItemModel.serializer(),
                )
            } else {
                val newItem = cartItem.copy(id = cartItemId)
                fireBaseService.create(
                    kFireStoreKey = path,
                    data = newItem,
                    id = cartItemId,
                    strategy = CartItemModel.serializer(),
                )
            }
            ApiResult.Success(Unit)
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }
}
