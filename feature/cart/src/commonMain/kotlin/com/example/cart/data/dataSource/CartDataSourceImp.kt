package com.example.cart.data.dataSource

import com.example.data.helpers.ApiResult
import com.example.data.helpers.COLLECTION_CUSTOMERS
import com.example.data.helpers.COLLECTION_ORDERS
import com.example.data.helpers.COLLECTION_PRODUCTS
import com.example.data.helpers.fireBaseService.FireBaseServiceApi
import com.example.data.helpers.fireBaseService.FirestoreApiException
import com.example.data.models.CartItemModel
import com.example.data.models.OrderModel
import com.example.data.models.ProductModel
import com.example.data.models.ShippingAddressModel
import kotlin.time.Clock

internal class CartDataSourceImp(
    private val fireBaseService: FireBaseServiceApi,
) : CartDataSource {

    private fun cartPath(uid: String) = "$COLLECTION_CUSTOMERS/$uid/cart"

    private fun getCartItemId(productId: String, flavor: String): String {
        val trimmedFlavor = flavor.trim()
        return if (trimmedFlavor.isBlank()) productId else "${productId}_${trimmedFlavor.replace("/", "_").lowercase()}"
    }

    override suspend fun getCartItems(uid: String): ApiResult<List<CartItemModel>> {
        return try {
            val items = fireBaseService.getAllInCollection(
                path = cartPath(uid),
                strategy = CartItemModel.serializer(),
            )
            ApiResult.Success(items)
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

    override suspend fun removeFromCart(uid: String, cartItemId: String): ApiResult<Unit> {
        return try {
            fireBaseService.remove(
                id = cartItemId,
                kFireStoreKey = cartPath(uid),
            )
            ApiResult.Success(Unit)
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }

    override suspend fun updateQuantity(uid: String, cartItemId: String, newQuantity: Int): ApiResult<Unit> {

        return try {
            val path = cartPath(uid)
            val existingItem = fireBaseService.get(
                id = cartItemId,
                kFireStoreKey = path,
                strategy = CartItemModel.serializer(),
            )
            if (existingItem != null) {
                val updatedItem = existingItem.copy(quantity = newQuantity)
                fireBaseService.update(
                    id = cartItemId,
                    kFireStoreKey = path,
                    data = updatedItem,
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

    override suspend fun clearCart(uid: String): ApiResult<Unit> {
        return try {
            val path = cartPath(uid)
            val items = fireBaseService.getAllInCollection(
                path = path,
                strategy = CartItemModel.serializer(),
            )
            fireBaseService.genericBatch { batch, db ->
                val collectionRef = db.collection(path)
                for (item in items) {
                    batch.delete(collectionRef.document(item.id))
                }
                batch
            }
            ApiResult.Success(Unit)
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }

    override suspend fun calculateTotalPrice(uid: String): ApiResult<Double> {
        return try {
            val cartItems = fireBaseService.getAllInCollection(
                path = cartPath(uid),
                strategy = CartItemModel.serializer(),
            )
            var total = 0.0
            for (cartItem in cartItems) {
                val product = fireBaseService.get(
                    id = cartItem.productId,
                    kFireStoreKey = COLLECTION_PRODUCTS,
                    strategy = ProductModel.serializer(),
                )
                val currentPrice = product?.price ?: cartItem.priceAtAdd
                total += currentPrice * cartItem.quantity
            }
            ApiResult.Success(total)
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }

    override suspend fun placeOrder(
        uid: String,
        paymentMethod: String,
        totalPrice: Double,
        shippingAddress: ShippingAddressModel,
    ): ApiResult<Unit> {
        return try {
            val path = cartPath(uid)
            val cartItems = fireBaseService.getAllInCollection(
                path = path,
                strategy = CartItemModel.serializer(),
            )

            val order = OrderModel(
                userId = uid,
                items = cartItems,
                totalPrice = totalPrice,
                paymentMethod = paymentMethod,
                shippingAddress = shippingAddress,
                status = "Pending",
                createdAt = Clock.System.now().toEpochMilliseconds(),
            )


            fireBaseService.genericBatch { batch, db ->
                fireBaseService.add(
                    kFireStoreKey = COLLECTION_ORDERS,
                    data = order,
                    strategy = OrderModel.serializer(),
                )

                val collectionRef = db.collection(path)
                for (item in cartItems) {
                    batch.delete(collectionRef.document(item.id))
                }
                batch
            }

            ApiResult.Success(Unit)
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }
}
