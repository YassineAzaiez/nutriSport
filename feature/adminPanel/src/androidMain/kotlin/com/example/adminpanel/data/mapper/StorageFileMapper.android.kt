package com.example.adminpanel.data.mapper

import android.net.Uri
import com.example.adminpanel.domain.model.ImageFile
import dev.gitlive.firebase.storage.File

internal actual fun ImageFile.toStorageFile(): File = File(Uri.parse(uri))
