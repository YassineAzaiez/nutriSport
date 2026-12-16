package com.example.adminpanel.data.dataSource

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.example.adminpanel.fakes.FakeFireBaseService
import com.example.adminpanel.fakes.validForm
import com.example.adminpanel.ui.manageProduct.uiState.NewProductState
import com.example.adminpanel.ui.manageProduct.uiState.toProductRequest
import com.example.data.helpers.ApiResult
import com.example.data.helpers.fireBaseService.FirestoreApiException
import kotlin.test.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class AdminPanelDataSourceImpTest {

    private val service = FakeFireBaseService()
    private val dataSource = AdminPanelDataSourceImp(service, lazy { error("Product calls do not use storage") })
    private val request = NewProductState(form = validForm).toProductRequest()

    private val productCalls = mapOf<String, suspend () -> ApiResult<*>>(
        "addProduct" to { dataSource.addProduct(request) },
        "updateProduct" to { dataSource.updateProduct("p1", request) },
        "deleteProduct" to { dataSource.deleteProduct("p1") },
        "getProducts" to { dataSource.getProducts("whey") },
        "getProductById" to { dataSource.getProductById("p1") }
    )

    @Test
    fun `a cancelled call stops instead of returning an error`() = runTest {
        service.hangs = true
        productCalls.forEach { (name, call) ->
            var result: ApiResult<*>? = null
            val job = launch(UnconfinedTestDispatcher(testScheduler)) { result = call() }

            job.cancelAndJoin()

            assertThat(result, name = name).isNull()
        }
    }

    @Test
    fun `a Firestore failure is returned with its exception`() = runTest {
        val exception = FirestoreApiException("denied")
        service.failure = exception
        productCalls.forEach { (name, call) ->
            assertThat(call(), name = name).isEqualTo(ApiResult.Error.FirestoreError(exception))
        }
    }

    @Test
    fun `any other failure is returned as unknown`() = runTest {
        service.failure = IllegalStateException("bad data")
        productCalls.forEach { (name, call) ->
            assertThat(call(), name = name).isEqualTo(ApiResult.Error.Unknown)
        }
    }

    @Test
    fun `a product that does not exist is an error`() = runTest {
        assertThat(dataSource.getProductById("gone")).isEqualTo(ApiResult.Error.Unknown)
    }
}
