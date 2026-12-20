package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.IdentityProfileEntity
import com.example.data.local.MirrorCheckDatabase
import com.example.data.local.MirrorCheckRepository
import com.example.data.local.PlatformCheckEntity
import com.example.data.local.ScanRecordEntity
import com.example.domain.ActiveScanResult
import com.example.domain.CheckStatus
import com.example.domain.PlatformCatalog
import com.example.engine.ExifInspectorEngine
import com.example.engine.FaceAnalyzerEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
  SCAN,
  PLATFORMS,
  PROTECT,
  VAULT,
}

sealed interface ScanUiState {
  data object Idle : ScanUiState
  data class Analyzing(val sourceUri: Uri) : ScanUiState
  data class Ready(val result: ActiveScanResult) : ScanUiState
  data class Error(val message: String) : ScanUiState
}

enum class PlatformFilter(val label: String) {
  ALL("All"),
  PUBLIC_RECORDS("Gov & Public"),
  CHECKING("Checking"),
  FOUND("Found"),
  CLEAN("Clean"),
  PENDING("Pending"),
}

data class DashboardStats(
  val totalPlatforms: Int = PlatformCatalog.platforms.size,
  val checkingCount: Int = 0,
  val cleanCount: Int = 0,
  val foundCount: Int = 0,
  val removalCount: Int = 0,
  val pendingCount: Int = PlatformCatalog.platforms.size,
  val auditedPercent: Int = 0,
)

class MirrorCheckViewModel(application: Application) : AndroidViewModel(application) {

  private val db = MirrorCheckDatabase.getInstance(application)
  private val repository = MirrorCheckRepository(
    dao = db.appDao(),
    filesDir = application.filesDir,
    cacheDir = application.cacheDir,
  )
  private val faceEngine = FaceAnalyzerEngine(application)
  private val exifEngine = ExifInspectorEngine(application)

  private val _currentTab = MutableStateFlow(AppTab.SCAN)
  val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

  private val _darkTheme = MutableStateFlow(true)
  val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

  private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
  val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

  private val _platformFilter = MutableStateFlow(PlatformFilter.ALL)
  val platformFilter: StateFlow<PlatformFilter> = _platformFilter.asStateFlow()

  private val _selectedPlatformId = MutableStateFlow<String?>(null)
  val selectedPlatformId: StateFlow<String?> = _selectedPlatformId.asStateFlow()

  private val _lastSourceUri = MutableStateFlow<Uri?>(null)

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  val scans: StateFlow<List<ScanRecordEntity>> = repository.scans
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val platformChecksMap: StateFlow<Map<String, PlatformCheckEntity>> =
    repository.platformChecks
      .combine(MutableStateFlow(Unit)) { list, _ ->
        list.associateBy { it.platformId }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  val identityProfile: StateFlow<IdentityProfileEntity> =
    repository.identityProfile
      .combine(MutableStateFlow(Unit)) { profile, _ -> profile ?: IdentityProfileEntity() }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), IdentityProfileEntity())

  val hygieneCompletedIds: StateFlow<Set<String>> =
    repository.hygieneStates
      .combine(MutableStateFlow(Unit)) { list, _ ->
        list.filter { it.completed }.map { it.itemId }.toSet()
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val dashboardStats: StateFlow<DashboardStats> =
    repository.platformChecks
      .combine(MutableStateFlow(Unit)) { list, _ ->
        val total = PlatformCatalog.platforms.size
        val map = list.associateBy { it.platformId }
        var checking = 0
        var clean = 0
        var found = 0
        var removal = 0
        var pending = 0
        for (meta in PlatformCatalog.platforms) {
          when (CheckStatus.fromKey(map[meta.id]?.statusKey ?: CheckStatus.READY.key)) {
            CheckStatus.CHECKING -> checking++
            CheckStatus.CLEAN -> clean++
            CheckStatus.FOUND -> found++
            CheckStatus.REMOVAL_REQUESTED -> removal++
            CheckStatus.READY -> pending++
          }
        }
        val completed = clean + found + removal
        val pct = if (total > 0) ((completed * 100f) / total).toInt() else 0
        DashboardStats(
          totalPlatforms = total,
          checkingCount = checking,
          cleanCount = clean,
          foundCount = found,
          removalCount = removal,
          pendingCount = pending,
          auditedPercent = pct,
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

  init {
    viewModelScope.launch {
      repository.ensurePlatformsSeeded()
    }
  }

  fun selectTab(tab: AppTab) {
    _currentTab.value = tab
  }

  fun toggleTheme() {
    _darkTheme.value = !_darkTheme.value
  }

  fun setPlatformFilter(filter: PlatformFilter) {
    _platformFilter.value = filter
  }

  fun openPlatformDetail(platformId: String) {
    _selectedPlatformId.value = platformId
  }

  fun closePlatformDetail() {
    _selectedPlatformId.value = null
  }

  fun consumeToast() {
    _toastMessage.value = null
  }

  fun analyzePhoto(uri: Uri) {
    _lastSourceUri.value = uri
    _scanState.value = ScanUiState.Analyzing(uri)
    viewModelScope.launch {
      try {
        val faceBundle = faceEngine.analyze(uri)
        val exifReport = exifEngine.inspect(
          uri = uri,
          fallbackW = faceBundle.originalWidth,
          fallbackH = faceBundle.originalHeight,
        )
        val cameraSummary = listOfNotNull(exifReport.cameraMake, exifReport.cameraModel)
          .joinToString(" ")
          .takeIf { it.isNotBlank() }

        val label = if (faceBundle.faces.isEmpty()) {
          "Metadata Check"
        } else if (faceBundle.faces.size == 1) {
          "Portrait Scan"
        } else {
          "Group Scan (${faceBundle.faces.size})"
        }

        val savedId = repository.saveScan(
          ScanRecordEntity(
            label = label,
            previewPath = faceBundle.previewPath,
            cropPath = faceBundle.cropPath,
            faceCount = faceBundle.faces.size,
            readinessScore = faceBundle.readinessScore,
            hasGpsExif = exifReport.hasGps,
            exposedTagCount = exifReport.exposedTagCount,
            cameraSummary = cameraSummary,
            imageWidth = exifReport.width,
            imageHeight = exifReport.height,
          ),
        )

        _scanState.value = ScanUiState.Ready(
          ActiveScanResult(
            scanId = savedId,
            previewPath = faceBundle.previewPath,
            cropPath = faceBundle.cropPath,
            faces = faceBundle.faces,
            lookupReadinessScore = faceBundle.readinessScore,
            readinessLabel = faceBundle.readinessLabel,
            readinessAdvice = faceBundle.readinessAdvice,
            exif = exifReport,
            analyzedAt = System.currentTimeMillis(),
          ),
        )
      } catch (e: Exception) {
        _scanState.value = ScanUiState.Error(
          e.message ?: "Unable to analyze this image. Try another photo.",
        )
      }
    }
  }

  fun rescanLastPhoto() {
    val uri = _lastSourceUri.value ?: return
    analyzePhoto(uri)
  }

  fun saveSafeStrippedCopy(previewPath: String) {
    viewModelScope.launch {
      val ok = exifEngine.saveMetadataStrippedCopy(previewPath)
      _toastMessage.value = if (ok) {
        "Metadata-stripped safe copy saved to Photos."
      } else {
        "Could not save safe copy. Please try again."
      }
    }
  }

  fun markPlatformChecking(platformId: String) {
    val existing = platformChecksMap.value[platformId]
    viewModelScope.launch {
      repository.updatePlatformCheck(
        platformId = platformId,
        status = CheckStatus.CHECKING,
        foundUrl = existing?.foundUrl.orEmpty(),
        notes = existing?.notes.orEmpty(),
      )
    }
  }

  fun updatePlatformStatus(
    platformId: String,
    status: CheckStatus,
    foundUrl: String,
    notes: String,
  ) {
    viewModelScope.launch {
      repository.updatePlatformCheck(platformId, status, foundUrl, notes)
      _toastMessage.value = "Updated ${PlatformCatalog.findById(platformId)?.name ?: "platform"} → ${status.label}"
    }
  }

  fun saveIdentity(
    fullName: String,
    primaryHandle: String,
    emailOrDomain: String,
    cityKeyword: String,
    birthDate: String = "",
    country: String = "",
  ) {
    viewModelScope.launch {
      repository.saveIdentityProfile(fullName, primaryHandle, emailOrDomain, cityKeyword, birthDate, country)
      _toastMessage.value = "Search queries updated across all platforms."
    }
  }

  fun toggleHygieneItem(itemId: String, currentlyCompleted: Boolean) {
    viewModelScope.launch {
      repository.setHygieneCompleted(itemId, !currentlyCompleted)
    }
  }

  fun deleteScan(record: ScanRecordEntity) {
    viewModelScope.launch {
      repository.deleteScan(record)
      val current = _scanState.value
      if (current is ScanUiState.Ready && current.result.scanId == record.id) {
        _scanState.value = ScanUiState.Idle
      }
      _toastMessage.value = "Scan deleted from local vault."
    }
  }

  fun wipeAllData() {
    viewModelScope.launch {
      repository.wipeAllLocalData()
      _scanState.value = ScanUiState.Idle
      _lastSourceUri.value = null
      _selectedPlatformId.value = null
      _toastMessage.value = "All local scans, queries, and statuses wiped."
    }
  }

  fun activeShareableFacePath(): String? {
    val active = _scanState.value
    if (active is ScanUiState.Ready) {
      return active.result.cropPath ?: active.result.previewPath
    }
    return scans.value.firstOrNull()?.let { it.cropPath ?: it.previewPath }
  }

  fun nextPendingPlatformId(): String? {
    val checks = platformChecksMap.value
    val pending = PlatformCatalog.platforms.firstOrNull {
      CheckStatus.fromKey(checks[it.id]?.statusKey ?: CheckStatus.READY.key) == CheckStatus.READY
    }
    return pending?.id ?: PlatformCatalog.platforms.firstOrNull {
      CheckStatus.fromKey(checks[it.id]?.statusKey ?: CheckStatus.READY.key) == CheckStatus.CHECKING
    }?.id
  }
}
