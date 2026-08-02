package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream

object MediaStoreExporter {

    /**
     * Exports a [Bitmap] image to the device's public Pictures gallery using [MediaStore].
     */
    suspend fun exportBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        title: String = "HarshitEditor_${System.currentTimeMillis()}"
    ): Uri? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$title.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/HarshitEditor")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return@withContext null

        try {
            resolver.openOutputStream(imageUri)?.use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(imageUri, contentValues, null, null)
            }

            return@withContext imageUri
        } catch (e: Exception) {
            e.printStackTrace()
            // Clean up incomplete entry if failed
            resolver.delete(imageUri, null, null)
            return@withContext null
        }
    }

    /**
     * Exports an edited video or media file [sourceUri] to the device's public Movies/Pictures gallery using [MediaStore].
     */
    suspend fun exportMediaFileToGallery(
        context: Context,
        sourceUri: Uri,
        title: String = "HarshitEditor_Video_${System.currentTimeMillis()}",
        isVideo: Boolean = true
    ): Uri? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val collectionUri = if (isVideo) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            }
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
        }

        val extension = if (isVideo) "mp4" else "jpg"
        val mimeType = if (isVideo) "video/mp4" else "image/jpeg"
        val folder = if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "$title.$extension")
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "$folder/HarshitEditor")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val destinationUri = resolver.insert(collectionUri, contentValues) ?: return@withContext null

        try {
            val inputStream: InputStream? = resolver.openInputStream(sourceUri)
            val outputStream: OutputStream? = resolver.openOutputStream(destinationUri)

            if (inputStream != null && outputStream != null) {
                inputStream.use { input ->
                    outputStream.use { output ->
                        input.copyTo(output)
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(destinationUri, contentValues, null, null)
            }

            return@withContext destinationUri
        } catch (e: Exception) {
            e.printStackTrace()
            resolver.delete(destinationUri, null, null)
            return@withContext null
        }
    }
}
