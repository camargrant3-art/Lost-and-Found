package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.exifinterface.media.ExifInterface
import com.example.domain.ExifReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ExifInspectorEngine(private val context: Context) {

  suspend fun inspect(uri: Uri, fallbackW: Int = 0, fallbackH: Int = 0): ExifReport =
    withContext(Dispatchers.IO) {
      val fileSizeBytes = queryFileSize(uri)
      var hasGps = false
      var gpsSummary: String? = null
      var make: String? = null
      var model: String? = null
      var dateTime: String? = null
      var software: String? = null
      var focalLength: String? = null
      var width = fallbackW
      var height = fallbackH
      var orientationLabel = "Normal"

      try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
          val exif = ExifInterface(stream)
          val latLong = exif.latLong
          val rawLat = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE)
          val rawLon = exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE)
          hasGps = latLong != null || (!rawLat.isNullOrBlank() && !rawLon.isNullOrBlank())
          if (hasGps) {
            gpsSummary = "Coordinates present (hidden locally for safety)"
          }
          make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim()?.takeIf { it.isNotEmpty() }
          model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim()?.takeIf { it.isNotEmpty() }
          dateTime = (exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
            ?: exif.getAttribute(ExifInterface.TAG_DATETIME))?.trim()?.takeIf { it.isNotEmpty() }
          software = exif.getAttribute(ExifInterface.TAG_SOFTWARE)?.trim()?.takeIf { it.isNotEmpty() }
          focalLength = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH)?.trim()?.takeIf { it.isNotEmpty() }
          val exifW = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0)
          val exifH = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0)
          if (exifW > 0) width = exifW
          if (exifH > 0) height = exifH
          orientationLabel = when (
            exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
          ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> "Rotated 90°"
            ExifInterface.ORIENTATION_ROTATE_180 -> "Rotated 180°"
            ExifInterface.ORIENTATION_ROTATE_270 -> "Rotated 270°"
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> "Mirrored"
            else -> "Standard"
          }
        }
      } catch (_: Exception) {
        // Non-JPEG or stripped media formats safely yield empty EXIF fields
      }

      val exposedCount = listOfNotNull(
        gpsSummary,
        make ?: model,
        dateTime,
        software,
        focalLength,
      ).size

      ExifReport(
        width = width,
        height = height,
        fileSizeKb = (fileSizeBytes / 1024L).coerceAtLeast(0L),
        hasGps = hasGps,
        gpsSummary = gpsSummary,
        cameraMake = make,
        cameraModel = model,
        dateTime = dateTime,
        software = software,
        focalLength = focalLength,
        orientationLabel = orientationLabel,
        exposedTagCount = exposedCount,
      )
    }

  suspend fun saveMetadataStrippedCopy(previewPath: String): Boolean =
    withContext(Dispatchers.IO) {
      val source = File(previewPath)
      if (!source.exists()) return@withContext false
      val bitmap = BitmapFactory.decodeFile(source.absolutePath) ?: return@withContext false
      val filename = "MirrorCheck_Safe_${System.currentTimeMillis()}.jpg"

      return@withContext try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MirrorCheck")
            put(MediaStore.Images.Media.IS_PENDING, 1)
          }
          val resolver = context.contentResolver
          val itemUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext false
          resolver.openOutputStream(itemUri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
          }
          values.clear()
          values.put(MediaStore.Images.Media.IS_PENDING, 0)
          resolver.update(itemUri, values, null, null)
          true
        } else {
          val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
          val outFile = File(sharedDir, filename)
          FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
          }
          true
        }
      } catch (_: Exception) {
        false
      } finally {
        bitmap.recycle()
      }
    }

  private fun queryFileSize(uri: Uri): Long {
    return try {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
        ?.use { cursor ->
          if (cursor.moveToFirst()) cursor.getLong(0) else 0L
        } ?: 0L
    } catch (_: Exception) {
      0L
    }
  }
}
