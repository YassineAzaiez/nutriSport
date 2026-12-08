package com.example.adminpanel.data.mapper

import com.example.adminpanel.domain.model.ImageFile
import dev.gitlive.firebase.storage.File
import platform.Foundation.NSURL

internal actual fun ImageFile.toStorageFile(): File =
    File(requireNotNull(NSURL.URLWithString(uri)) { "Invalid image URL" })
