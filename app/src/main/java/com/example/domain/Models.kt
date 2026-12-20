package com.example.domain

import android.graphics.RectF

enum class PlatformCategory(val label: String) {
  SOCIAL("Social Media"),
  REVERSE_IMAGE("Visual Search"),
  PUBLIC_RECORDS("Public & Gov. Info"),
}

data class PublicSearchParams(
  val fullName: String = "",
  val handle: String = "",
  val email: String = "",
  val city: String = "",
  val birthDate: String = "",
  val country: String = "",
)

enum class CheckStatus(val key: String, val label: String) {
  READY("READY", "Pending"),
  CHECKING("CHECKING", "Still Checking"),
  CLEAN("CLEAN", "Clean"),
  FOUND("FOUND", "Found"),
  REMOVAL_REQUESTED("REMOVAL_REQUESTED", "Removal Req.");

  companion object {
    fun fromKey(key: String): CheckStatus = entries.firstOrNull { it.key == key } ?: READY
  }
}

data class PlatformMeta(
  val id: String,
  val name: String,
  val category: PlatformCategory,
  val tagline: String,
  val supportsPhotoHandoff: Boolean,
  val apiNote: String,
  val homeUrl: String,
  val removalUrl: String,
  val queryBuilder: (params: PublicSearchParams) -> String,
  val removalSteps: List<String>,
)

data class RemovalGuide(
  val id: String,
  val title: String,
  val category: String,
  val summary: String,
  val officialUrl: String,
  val steps: List<String>,
)

data class HygieneItem(
  val id: String,
  val title: String,
  val subtitle: String,
)

data class DetectedLandmarkPoint(
  val xNorm: Float,
  val yNorm: Float,
  val kind: String,
)

data class DetectedFaceInfo(
  val index: Int,
  val boundsNorm: RectF,
  val headYaw: Float,
  val headPitch: Float,
  val headRoll: Float,
  val smilingProb: Float?,
  val leftEyeOpenProb: Float?,
  val rightEyeOpenProb: Float?,
  val landmarks: List<DetectedLandmarkPoint>,
)

data class ExifReport(
  val width: Int,
  val height: Int,
  val fileSizeKb: Long,
  val hasGps: Boolean,
  val gpsSummary: String?,
  val cameraMake: String?,
  val cameraModel: String?,
  val dateTime: String?,
  val software: String?,
  val focalLength: String?,
  val orientationLabel: String,
  val exposedTagCount: Int,
)

data class ActiveScanResult(
  val scanId: Long,
  val previewPath: String,
  val cropPath: String?,
  val faces: List<DetectedFaceInfo>,
  val lookupReadinessScore: Int,
  val readinessLabel: String,
  val readinessAdvice: String,
  val exif: ExifReport,
  val analyzedAt: Long,
)
