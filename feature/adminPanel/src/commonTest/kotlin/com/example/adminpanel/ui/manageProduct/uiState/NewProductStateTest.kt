package com.example.adminpanel.ui.manageProduct.uiState

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.example.domain.enums.ProductCategory
import kotlin.test.Test

class NewProductStateTest {

    private val valid = ProductForm(
        title = "Whey Protein",
        description = "A protein powder for recovery",
        category = ProductCategory.Protein,
        weight = "900",
        flavors = listOf("Chocolate"),
        price = "29.99"
    )

    @Test
    fun `a complete form is valid`() {
        assertThat(valid.isValid).isTrue()
    }

    @Test
    fun `title must be 3 to 100 characters after trimming`() {
        mapOf(
            "ab" to false,
            "abc" to true,
            "  ab  " to false,
            "a".repeat(100) to true,
            "a".repeat(101) to false,
            "   " to false,
            "😀😀😀" to true,
            "Протеин" to true
        ).forEach { (title, expected) ->
            assertThat(valid.copy(title = title).isTitleValid, name = "title=\"$title\"").isEqualTo(expected)
        }
    }

    @Test
    fun `description must be 10 to 1000 characters after trimming`() {
        mapOf(
            "a".repeat(9) to false,
            "a".repeat(10) to true,
            " ${"a".repeat(9)} " to false,
            "a".repeat(1000) to true,
            "a".repeat(1001) to false
        ).forEach { (description, expected) ->
            assertThat(valid.copy(description = description).isDescriptionValid, name = "length=${description.length}")
                .isEqualTo(expected)
        }
    }

    @Test
    fun `a missing category is invalid`() {
        assertThat(valid.copy(category = null).isCategoryValid).isFalse()
    }

    @Test
    fun `weight must be a positive whole number`() {
        mapOf(
            "1" to true,
            "007" to true,
            "0" to false,
            "" to false,
            "99999999999" to false
        ).forEach { (weight, expected) ->
            assertThat(valid.copy(weight = weight).isWeightValid, name = "weight=\"$weight\"").isEqualTo(expected)
        }
    }

    @Test
    fun `price must be a positive number`() {
        mapOf(
            "0.01" to true,
            "29" to true,
            "0" to false,
            "-1" to false,
            "" to false,
            "abc" to false,
            "1,5" to false,
            "NaN" to false
        ).forEach { (price, expected) ->
            assertThat(valid.copy(price = price).isPriceValid, name = "price=\"$price\"").isEqualTo(expected)
        }
    }

    @Test
    fun `an infinite price is invalid`() {
        listOf("Infinity", "1e400").forEach { price ->
            assertThat(valid.copy(price = price).isPriceValid, name = "price=\"$price\"").isFalse()
        }
    }

    @Test
    fun `a form without flavours is invalid`() {
        assertThat(valid.copy(flavors = emptyList()).isFlavorsValid).isFalse()
    }

    @Test
    fun `an emptied flavours field is invalid`() {
        // The form fills flavours with text.split(","): an empty field gives [""], a field of commas gives blanks.
        listOf(listOf(""), listOf(" ", "")).forEach { flavors ->
            assertThat(valid.copy(flavors = flavors).isFlavorsValid, name = "flavors=$flavors").isFalse()
        }
    }

    @Test
    fun `one real flavour among blanks is valid`() {
        assertThat(valid.copy(flavors = listOf(" ", "Chocolate", "")).isFlavorsValid).isTrue()
    }

    @Test
    fun `field errors are hidden until the form is submitted once`() {
        val empty = NewProductState(form = ProductForm(category = null))

        assertThat(empty.showTitleError).isFalse()
        assertThat(empty.showPriceError).isFalse()

        val submitted = empty.validate()

        assertThat(submitted.showTitleError).isTrue()
        assertThat(submitted.showDescriptionError).isTrue()
        assertThat(submitted.showCategoryError).isTrue()
        assertThat(submitted.showWeightError).isTrue()
        assertThat(submitted.showFlavorsError).isTrue()
        assertThat(submitted.showPriceError).isTrue()
    }

    @Test
    fun `after submitting, only the invalid fields show an error`() {
        val submitted = NewProductState(form = valid.copy(price = "0")).validate()

        assertThat(submitted.showPriceError).isTrue()
        assertThat(submitted.showTitleError).isFalse()
    }

    @Test
    fun `a new product always counts as changed`() {
        assertThat(NewProductState(form = valid).hasChanges).isTrue()
    }

    @Test
    fun `an edit with the same values does not count as a change`() {
        assertThat(edit(valid, valid).hasChanges).isFalse()
    }

    @Test
    fun `spaces and duplicate flavours do not count as a change`() {
        val typed = valid.copy(
            title = "  Whey Protein ",
            description = "A protein powder for recovery  ",
            flavors = listOf(" Chocolate", "Chocolate", " ")
        )

        assertThat(edit(initial = valid, current = typed).hasChanges).isFalse()
    }

    @Test
    fun `a real edit counts as a change`() {
        assertThat(edit(initial = valid, current = valid.copy(price = "30")).hasChanges).isTrue()
        assertThat(edit(initial = valid, current = valid.copy(isNew = true)).hasChanges).isTrue()
    }

    @Test
    fun `the request trims text and keeps each flavour once`() {
        val form = valid.copy(
            title = "  Whey Protein ",
            description = " A protein powder for recovery ",
            flavors = listOf(" Chocolate", "Vanilla ", "Chocolate", " ", "")
        )

        val request = NewProductState(form = form).toProductRequest()

        assertThat(request.title).isEqualTo("Whey Protein")
        assertThat(request.description).isEqualTo("A protein powder for recovery")
        assertThat(request.flavors).isNotNull().containsExactly("Chocolate", "Vanilla")
    }

    @Test
    fun `the request converts the numbers and keeps the flags`() {
        val form = valid.copy(weight = "007", price = "12.5", isNew = true, isPopular = true, isDiscounted = true)

        val request = NewProductState(form = form).toProductRequest()

        assertThat(request.weight).isEqualTo(7)
        assertThat(request.price).isEqualTo(12.5)
        assertThat(request.category).isEqualTo("Protein")
        assertThat(request.isNew).isTrue()
        assertThat(request.isPopular).isTrue()
        assertThat(request.isDiscounted).isTrue()
    }

    @Test
    fun `a product without an image gets the default image`() {
        val request = NewProductState(form = valid.copy(imageFile = " ")).toProductRequest()

        assertThat(request.thumbnail).isEqualTo(
            "https://m.media-amazon.com/images/I/71ufL7Ow-kL._AC_SL1500_.jpg"
        )
    }

    @Test
    fun `a new product has no modified date`() {
        val request = NewProductState(form = valid).toProductRequest()

        assertThat(request.modifiedAt).isNull()
    }

    @Test
    fun `an edited product keeps its creation date and gets a modified date`() {
        val state = NewProductState(isEditMode = true, createdAt = 1_000L, form = valid)

        val request = state.toProductRequest()

        assertThat(request.createdAt).isEqualTo(1_000L)
        assertThat(request.modifiedAt).isNotNull()
    }

    private fun edit(initial: ProductForm, current: ProductForm) =
        NewProductState(isEditMode = true, form = current, initialForm = initial)
}
