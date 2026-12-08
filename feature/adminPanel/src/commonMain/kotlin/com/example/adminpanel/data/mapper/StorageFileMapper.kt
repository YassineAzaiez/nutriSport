package com.example.adminpanel.data.mapper

import com.example.adminpanel.domain.model.ImageFile
import dev.gitlive.firebase.storage.File

internal expect fun ImageFile.toStorageFile(): File
