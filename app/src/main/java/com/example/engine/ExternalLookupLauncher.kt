package com.example.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.FileProvider
import java.io.File

object ExternalLookupLauncher {

  fun openUrl(context: Context, url: String) {
    val parsed = Uri.parse(url)
    try {
      val customTabs = CustomTabsIntent.Builder()
        .setShowTitle(true)
        .build()
      customTabs.launchUrl(context, parsed)
    } catch (_: Exception) {
      try {
        val fallback = Intent(Intent.ACTION_VIEW, parsed).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
      } catch (_: Exception) {
        Toast.makeText(context, "No browser found to open link.", Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun shareImageFile(context: Context, filePath: String, chooserTitle: String) {
    val file = File(filePath)
    if (!file.exists()) {
      Toast.makeText(context, "Image is no longer available.", Toast.LENGTH_SHORT).show()
      return
    }
    try {
      val authority = "${context.packageName}.fileprovider"
      val contentUri = FileProvider.getUriForFile(context, authority, file)
      val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/jpeg"
        putExtra(Intent.EXTRA_STREAM, contentUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(Intent.createChooser(intent, chooserTitle))
    } catch (_: Exception) {
      Toast.makeText(context, "Could not open share sheet.", Toast.LENGTH_SHORT).show()
    }
  }

  fun createTempCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
    val photo = File(dir, "capture_${System.currentTimeMillis()}.jpg")
    val authority = "${context.packageName}.fileprovider"
    return FileProvider.getUriForFile(context, authority, photo)
  }
}
