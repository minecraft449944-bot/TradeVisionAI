package com.tradevision.ai.image

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.tradevision.ai.core.Storage
import java.io.File
import java.util.UUID

/** Owns the app-private screenshot files. No storage permission is required. */
class ImageStore(context: Context) {
    private val appContext = context.applicationContext
    private val imageDir = File(appContext.filesDir, Storage.IMAGE_DIR).apply { mkdirs() }
    private val cameraDir = File(appContext.filesDir, Storage.CAMERA_DIR).apply { mkdirs() }

    fun pathFor(imageId: String): String = File(imageDir, "$imageId.jpg").absolutePath

    fun exists(imageId: String): Boolean = File(pathFor(imageId)).exists()

    /** Persists a processed bitmap and returns its stable id. */
    fun save(bitmap: android.graphics.Bitmap): String {
        val id = UUID.randomUUID().toString()
        File(imageDir, "$id.jpg").outputStream().use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, out)
        }
        return id
    }

    fun delete(imageId: String) {
        File(pathFor(imageId)).delete()
    }

    /** Fresh content URI for the camera contract, backed by a FileProvider. */
    fun newCameraUri(): Uri {
        val file = File(cameraDir, "${UUID.randomUUID()}.jpg")
        return FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            file
        )
    }

    fun pathFromCameraUri(uri: Uri): String? = uri.lastPathSegment?.let { name ->
        File(cameraDir, name).takeIf { it.exists() }?.absolutePath
    }
}
