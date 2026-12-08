package com.example.data

import com.example.domain.entities.AuthUser
import com.example.domain.entities.PhoneNumberEntity
import com.example.data.mappers.toCustomerModel
import com.example.data.mappers.toEntity
import com.example.data.mappers.toModel
import com.example.data.models.CartItemModel
import com.example.data.models.CustomerModel
import com.example.data.models.PhoneNumberModel
import com.example.data.models.ShippingAddressModel
import com.example.domain.entities.ShippingAddress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MappersTest {

    @Test
    fun testCartItemMapperWithAllValues() {
        val model = CartItemModel(
            id = "cart_1",
            productId = "prod_100",
            title = "Whey Protein",
            thumbnail = "https://example.com/whey.png",
            priceAtAdd = 29.99,
            flavor = "Chocolate",
            quantity = 2
        )
        val entity = model.toEntity()

        assertEquals("cart_1", entity.id)
        assertEquals("prod_100", entity.productId)
        assertEquals("Whey Protein", entity.title)
        assertEquals("https://example.com/whey.png", entity.thumbnail)
        assertEquals(29.99, entity.priceAtAdd)
        assertEquals("Chocolate", entity.flavor)
        assertEquals(2, entity.quantity)

        val restoredModel = entity.toModel()
        assertEquals(model, restoredModel)
    }

    @Test
    fun testCartItemMapperWithDefaultValues() {
        val model = CartItemModel(
            productId = "prod_200",
            title = "Creatine",
            thumbnail = "",
            priceAtAdd = 0.0
        )
        val entity = model.toEntity()

        assertEquals("", entity.id)
        assertEquals("", entity.flavor)
        assertEquals(1, entity.quantity)

        val restoredModel = entity.toModel()
        assertEquals(model, restoredModel)
    }

    @Test
    fun testPhoneNumberMapper() {
        val model = PhoneNumberModel(dialCode = 1, number = "5551234567")
        val entity = model.toEntity()

        assertEquals(1, entity.dialCode)
        assertEquals("5551234567", entity.number)

        val restoredModel = entity.toModel()
        assertEquals(model, restoredModel)
    }

    @Test
    fun testCustomerMapperWithFullDetails() {
        val phoneModel = PhoneNumberModel(dialCode = 33, number = "612345678")
        val customerModel = CustomerModel(
            id = "cust_1",
            fullName = "John Doe",
            email = "john@example.com",
            city = "Paris",
            postalCode = 75001,
            address = "123 Main St",
            phoneNumber = phoneModel,
            isAdmin = true
        )

        val entity = customerModel.toEntity()

        assertEquals("cust_1", entity.id)
        assertEquals("John Doe", entity.fullName)
        assertEquals("john@example.com", entity.email)
        assertEquals("Paris", entity.city)
        assertEquals(75001, entity.postalCode)
        assertEquals("123 Main St", entity.address)
        assertEquals(33, entity.phoneNumber.dialCode)
        assertEquals("612345678", entity.phoneNumber.number)
        assertEquals(true, entity.isAdmin)

        val restoredModel = entity.toModel()
        assertEquals(customerModel, restoredModel)
    }

    @Test
    fun testCustomerMapperWithNullFields() {
        val customerModel = CustomerModel(
            id = "cust_2",
            fullName = "Jane Doe",
            email = "jane@example.com",
            city = null,
            postalCode = null,
            address = null,
            phoneNumber = null,
            isAdmin = false
        )

        val entity = customerModel.toEntity()

        assertEquals("", entity.city)
        assertEquals(0, entity.postalCode)
        assertEquals("", entity.address)
        assertEquals(PhoneNumberEntity(), entity.phoneNumber)

        val restoredModel = entity.toModel()
        assertEquals(customerModel, restoredModel)
        assertNull(restoredModel.city)
        assertNull(restoredModel.postalCode)
        assertNull(restoredModel.address)
        assertNull(restoredModel.phoneNumber)
    }

    @Test
    fun testShippingAddressMapperKeepsEveryField() {
        val address = ShippingAddress(
            firstName = "John",
            lastName = "Doe",
            email = "john@example.com",
            city = "Paris",
            postalCode = 75001,
            address = "123 Main St",
            phoneNumber = "612345678"
        )

        val expected = ShippingAddressModel(
            firstName = "John",
            lastName = "Doe",
            email = "john@example.com",
            city = "Paris",
            postalCode = 75001,
            address = "123 Main St",
            phoneNumber = "612345678"
        )
        assertEquals(expected, address.toModel())
    }

    @Test
    fun testNewCustomerFromAuthUserWithoutNameOrEmail() {
        val customer = AuthUser(uid = "uid_1").toCustomerModel()

        assertEquals("uid_1", customer.id)
        assertEquals("", customer.fullName)
        assertEquals("", customer.email)
        assertEquals(false, customer.isAdmin)
    }
}
