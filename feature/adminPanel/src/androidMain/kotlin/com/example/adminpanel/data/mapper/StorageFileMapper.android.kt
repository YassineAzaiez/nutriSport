package com.example.adminpanel.data.mapper

import androidx.core.net.toUri
import com.example.adminpanel.domain.model.ImageFile
import dev.gitlive.firebase.storage.File

internal actual fun ImageFile.toStorageFile(): File = File(uri.toUri())
