package com.example.adminpanel.utils

import androidx.compose.runtime.Composable
import com.example.adminpanel.domain.model.ImageFile

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class PhotoPicker() {
    fun open()

    @Composable
    fun InitializePhotoPicker(onImageSelect: (ImageFile?) -> Unit)
}
