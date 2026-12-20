package com.example.data.local

import com.example.domain.CheckStatus
import com.example.domain.PlatformCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class MirrorCheckRepository(
  private val dao: AppDao,
  private val filesDir: File,
  private val cacheDir: File,
) {
  val scans: Flow<List<ScanRecordEntity>> = dao.observeScans()
  val platformChecks: Flow<List<PlatformCheckEntity>> = dao.observePlatformChecks()
  val identityProfile: Flow<IdentityProfileEntity?> = dao.observeIdentityProfile()
  val hygieneStates: Flow<List<HygieneStateEntity>> = dao.observeHygieneStates()

  suspend fun ensurePlatformsSeeded() {
    val defaults = PlatformCatalog.platforms.map { meta ->
      PlatformCheckEntity(
        platformId = meta.id,
        statusKey = CheckStatus.READY.key,
        lastCheckedAt = null,
        foundUrl = "",
        notes = "",
      )
    }
    dao.seedPlatformChecks(defaults)
  }

  suspend fun saveScan(record: ScanRecordEntity): Long = dao.insertScan(record)

  suspend fun deleteScan(record: ScanRecordEntity) {
    dao.deleteScanById(record.id)
    withContext(Dispatchers.IO) {
      runCatching { File(record.previewPath).delete() }
      record.cropPath?.let { path -> runCatching { File(path).delete() } }
    }
  }

  suspend fun updatePlatformCheck(
    platformId: String,
    status: CheckStatus,
    foundUrl: String,
    notes: String,
  ) {
    dao.upsertPlatformCheck(
      PlatformCheckEntity(
        platformId = platformId,
        statusKey = status.key,
        lastCheckedAt = if (status == CheckStatus.READY) null else System.currentTimeMillis(),
        foundUrl = foundUrl.trim(),
        notes = notes.trim(),
      ),
    )
  }

  suspend fun saveIdentityProfile(
    fullName: String,
    primaryHandle: String,
    emailOrDomain: String,
    cityKeyword: String,
    birthDate: String = "",
    country: String = "",
  ) {
    dao.upsertIdentityProfile(
      IdentityProfileEntity(
        id = 1,
        fullName = fullName.trim(),
        primaryHandle = primaryHandle.trim(),
        emailOrDomain = emailOrDomain.trim(),
        cityKeyword = cityKeyword.trim(),
        birthDate = birthDate.trim(),
        country = country.trim(),
        updatedAt = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun setHygieneCompleted(itemId: String, completed: Boolean) {
    dao.upsertHygieneState(
      HygieneStateEntity(
        itemId = itemId,
        completed = completed,
        updatedAt = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun wipeAllLocalData() {
    dao.clearAllScans()
    dao.clearAllPlatformChecks()
    dao.clearIdentityProfile()
    dao.clearHygieneStates()
    withContext(Dispatchers.IO) {
      File(filesDir, "scans").deleteRecursively()
      File(cacheDir, "shared").deleteRecursively()
    }
    ensurePlatformsSeeded()
  }
}
