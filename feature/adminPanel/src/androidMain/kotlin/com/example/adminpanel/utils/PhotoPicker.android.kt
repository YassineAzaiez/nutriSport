package com.example.adminpanel.utils

import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import com.example.adminpanel.domain.model.ImageFile

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class PhotoPicker actual constructor() {

    private var launcher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>? = null

    actual fun open() {
        launcher?.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    @Composable
    actual fun InitializePhotoPicker(onImageSelect: (ImageFile?) -> Unit) {
        launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri -> onImageSelect(uri?.let { ImageFile(it.toString()) }) }
    }
}
