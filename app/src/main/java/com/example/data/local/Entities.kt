package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val label: String,
  val previewPath: String,
  val cropPath: String?,
  val faceCount: Int,
  val readinessScore: Int,
  val hasGpsExif: Boolean,
  val exposedTagCount: Int,
  val cameraSummary: String?,
  val imageWidth: Int,
  val imageHeight: Int,
  val scannedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "platform_checks")
data class PlatformCheckEntity(
  @PrimaryKey val platformId: String,
  val statusKey: String,
  val lastCheckedAt: Long?,
  val foundUrl: String,
  val notes: String,
)

@Entity(tableName = "identity_profile")
data class IdentityProfileEntity(
  @PrimaryKey val id: Int = 1,
  val fullName: String = "",
  val primaryHandle: String = "",
  val emailOrDomain: String = "",
  val cityKeyword: String = "",
  val birthDate: String = "",
  val country: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "hygiene_state")
data class HygieneStateEntity(
  @PrimaryKey val itemId: String,
  val completed: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
)
