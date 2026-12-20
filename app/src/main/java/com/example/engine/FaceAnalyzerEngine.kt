package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.RectF
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.example.domain.DetectedFaceInfo
import com.example.domain.DetectedLandmarkPoint
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class FaceAnalysisBundle(
  val previewPath: String,
  val cropPath: String?,
  val faces: List<DetectedFaceInfo>,
  val readinessScore: Int,
  val readinessLabel: String,
  val readinessAdvice: String,
  val originalWidth: Int,
  val originalHeight: Int,
)

class FaceAnalyzerEngine(private val context: Context) {

  private val detectorOptions = FaceDetectorOptions.Builder()
    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
    .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
    .setMinFaceSize(0.10f)
    .build()

  suspend fun analyze(sourceUri: Uri): FaceAnalysisBundle = withContext(Dispatchers.Default) {
    val oriented = loadOrientedBitmap(sourceUri, maxDimension = 1440)
      ?: throw IllegalStateException("Could not decode the selected image.")

    val scansDir = File(context.filesDir, "scans").apply { mkdirs() }
    val stamp = System.currentTimeMillis()
    val previewFile = File(scansDir, "preview_$stamp.jpg")
    FileOutputStream(previewFile).use { out ->
      oriented.compress(Bitmap.CompressFormat.JPEG, 88, out)
    }

    val detectedFaces = runMlKit(oriented)
    val widthF = oriented.width.toFloat().coerceAtLeast(1f)
    val heightF = oriented.height.toFloat().coerceAtLeast(1f)

    val faceInfos = detectedFaces
      .sortedByDescending { it.boundingBox.width() * it.boundingBox.height() }
      .mapIndexed { idx, face ->
        val box = face.boundingBox
        val normBox = RectF(
          (box.left / widthF).coerceIn(0f, 1f),
          (box.top / heightF).coerceIn(0f, 1f),
          (box.right / widthF).coerceIn(0f, 1f),
          (box.bottom / heightF).coerceIn(0f, 1f),
        )
        val landmarks = extractLandmarks(face, widthF, heightF)
        DetectedFaceInfo(
          index = idx + 1,
          boundsNorm = normBox,
          headYaw = face.headEulerAngleY,
          headPitch = face.headEulerAngleX,
          headRoll = face.headEulerAngleZ,
          smilingProb = face.smilingProbability,
          leftEyeOpenProb = face.leftEyeOpenProbability,
          rightEyeOpenProb = face.rightEyeOpenProbability,
          landmarks = landmarks,
        )
      }

    val primary = faceInfos.firstOrNull()
    val cropFilePath = if (primary != null) {
      saveFaceCrop(oriented, primary.boundsNorm, File(scansDir, "crop_$stamp.jpg"))
    } else {
      null
    }

    val (score, label, advice) = computeReadiness(faceInfos, oriented.width, oriented.height)

    FaceAnalysisBundle(
      previewPath = previewFile.absolutePath,
      cropPath = cropFilePath,
      faces = faceInfos,
      readinessScore = score,
      readinessLabel = label,
      readinessAdvice = advice,
      originalWidth = oriented.width,
      originalHeight = oriented.height,
    )
  }

  private suspend fun runMlKit(bitmap: Bitmap): List<Face> =
    suspendCancellableCoroutine { cont ->
      val detector = FaceDetection.getClient(detectorOptions)
      val inputImage = InputImage.fromBitmap(bitmap, 0)
      detector.process(inputImage)
        .addOnSuccessListener { faces ->
          detector.close()
          if (cont.isActive) cont.resume(faces)
        }
        .addOnFailureListener { error ->
          detector.close()
          if (cont.isActive) cont.resumeWithException(error)
        }
      cont.invokeOnCancellation {
        detector.close()
      }
    }

  private fun extractLandmarks(face: Face, w: Float, h: Float): List<DetectedLandmarkPoint> {
    val types = listOf(
      FaceLandmark.LEFT_EYE to "eye",
      FaceLandmark.RIGHT_EYE to "eye",
      FaceLandmark.NOSE_BASE to "nose",
      FaceLandmark.MOUTH_LEFT to "mouth",
      FaceLandmark.MOUTH_RIGHT to "mouth",
      FaceLandmark.MOUTH_BOTTOM to "mouth",
    )
    return types.mapNotNull { (type, kind) ->
      face.getLandmark(type)?.position?.let { pt ->
        DetectedLandmarkPoint(
          xNorm = (pt.x / w).coerceIn(0f, 1f),
          yNorm = (pt.y / h).coerceIn(0f, 1f),
          kind = kind,
        )
      }
    }
  }

  private fun saveFaceCrop(bitmap: Bitmap, normBox: RectF, target: File): String? {
    return try {
      val bw = normBox.width() * bitmap.width
      val bh = normBox.height() * bitmap.height
      val padX = bw * 0.28f
      val padYTop = bh * 0.36f
      val padYBottom = bh * 0.32f
      val left = max(0, (normBox.left * bitmap.width - padX).roundToInt())
      val top = max(0, (normBox.top * bitmap.height - padYTop).roundToInt())
      val right = min(bitmap.width, (normBox.right * bitmap.width + padX).roundToInt())
      val bottom = min(bitmap.height, (normBox.bottom * bitmap.height + padYBottom).roundToInt())
      val cropW = (right - left).coerceAtLeast(1)
      val cropH = (bottom - top).coerceAtLeast(1)
      val cropped = Bitmap.createBitmap(bitmap, left, top, cropW, cropH)
      FileOutputStream(target).use { out ->
        cropped.compress(Bitmap.CompressFormat.JPEG, 92, out)
      }
      cropped.recycle()
      target.absolutePath
    } catch (_: Exception) {
      null
    }
  }

  private fun computeReadiness(
    faces: List<DetectedFaceInfo>,
    width: Int,
    height: Int,
  ): Triple<Int, String, String> {
    if (faces.isEmpty()) {
      return Triple(
        0,
        "No Face Detected",
        "Try a well-lit, front-facing photo without sunglasses or heavy cropping. EXIF metadata was still inspected.",
      )
    }
    val primary = faces.first()
    var score = 52

    // Resolution quality
    val minSide = min(width, height)
    score += when {
      minSide >= 900 -> 16
      minSide >= 550 -> 11
      else -> 5
    }

    // Face framing area
    val area = primary.boundsNorm.width() * primary.boundsNorm.height()
    score += when {
      area in 0.08f..0.65f -> 14
      area >= 0.04f -> 9
      else -> 3
    }

    // Front-facing pose angle
    val maxTurn = max(abs(primary.headYaw), abs(primary.headPitch))
    score += when {
      maxTurn <= 12f -> 12
      maxTurn <= 24f -> 7
      else -> 1
    }

    // Eyes visibility
    val leftEye = primary.leftEyeOpenProb ?: 0.7f
    val rightEye = primary.rightEyeOpenProb ?: 0.7f
    if (leftEye > 0.45f && rightEye > 0.45f) score += 6

    // Slight penalty if multiple faces confuse reverse search
    if (faces.size > 1) score -= 6

    val finalScore = score.coerceIn(10, 100)
    val label = when {
      finalScore >= 85 -> "Optimal Match Framing"
      finalScore >= 65 -> "Good Lookup Quality"
      else -> "Partial Angle / Quality"
    }
    val advice = when {
      faces.size > 1 -> "${faces.size} faces detected. MirrorCheck cropped Face #1 (largest) for cleaner reverse-image searches."
      maxTurn > 22f -> "Head is angled (${primary.headYaw.roundToInt()}° yaw). A straight-on portrait yields stronger visual matches."
      finalScore >= 85 -> "Sharp resolution and centered pose. Share the face crop to Google Lens, Bing, or TinEye to check public matches."
      else -> "Usable crop created. Brighter lighting and a closer framing can improve visual search accuracy."
    }
    return Triple(finalScore, label, advice)
  }

  private fun loadOrientedBitmap(uri: Uri, maxDimension: Int): Bitmap? {
    val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
      try {
        ExifInterface(stream).getAttributeInt(
          ExifInterface.TAG_ORIENTATION,
          ExifInterface.ORIENTATION_NORMAL,
        )
      } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL
      }
    } ?: ExifInterface.ORIENTATION_NORMAL

    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, boundsOpts)
    }
    if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

    var inSampleSize = 1
    while (boundsOpts.outWidth / inSampleSize > maxDimension * 1.5f ||
      boundsOpts.outHeight / inSampleSize > maxDimension * 1.5f
    ) {
      inSampleSize *= 2
    }

    val decodeOpts = BitmapFactory.Options().apply {
      this.inSampleSize = inSampleSize
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, decodeOpts)
    } ?: return null

    val matrix = Matrix().apply {
      when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
        else -> Unit
      }
    }
    val rotated = if (!matrix.isIdentity) {
      Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also {
        if (it != raw) raw.recycle()
      }
    } else {
      raw
    }

    val longest = max(rotated.width, rotated.height)
    return if (longest > maxDimension) {
      val ratio = maxDimension.toFloat() / longest.toFloat()
      val targetW = (rotated.width * ratio).roundToInt().coerceAtLeast(1)
      val targetH = (rotated.height * ratio).roundToInt().coerceAtLeast(1)
      Bitmap.createScaledBitmap(rotated, targetW, targetH, true).also {
        if (it != rotated) rotated.recycle()
      }
    } else {
      rotated
    }
  }
}
