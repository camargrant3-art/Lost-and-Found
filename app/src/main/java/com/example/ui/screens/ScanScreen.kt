package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.ActiveScanResult
import com.example.engine.ExternalLookupLauncher
import com.example.ui.DashboardStats
import com.example.ui.ScanUiState
import com.example.ui.components.FaceOverlayPreview
import com.example.ui.components.OnDeviceBadge
import com.example.ui.components.OpticalScoreGauge
import com.example.ui.theme.StatusCleanEmerald
import com.example.ui.theme.StatusFoundCoral
import java.io.File
import kotlin.math.roundToInt

@Composable
fun ScanScreen(
  scanState: ScanUiState,
  stats: DashboardStats,
  onPhotoSelected: (Uri) -> Unit,
  onRescan: () -> Unit,
  onSaveSafeCopy: (previewPath: String) -> Unit,
  onShareImage: (filePath: String) -> Unit,
  onGoToPlatforms: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
  var showCameraDeniedNote by remember { mutableStateOf(false) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      showCameraDeniedNote = false
      onPhotoSelected(uri)
    }
  }

  val cameraLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicture(),
  ) { success ->
    val uri = pendingCameraUri
    if (success && uri != null) {
      showCameraDeniedNote = false
      onPhotoSelected(uri)
    }
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      showCameraDeniedNote = false
      val tempUri = ExternalLookupLauncher.createTempCameraUri(context)
      pendingCameraUri = tempUri
      cameraLauncher.launch(tempUri)
    } else {
      showCameraDeniedNote = true
    }
  }

  val launchCamera = {
    val hasPerm = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPerm) {
      val tempUri = ExternalLookupLauncher.createTempCameraUri(context)
      pendingCameraUri = tempUri
      cameraLauncher.launch(tempUri)
    } else {
      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero banner card
      item {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = Color(0xFF0B0F14),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(186.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_scan_hero_1797702565510),
              contentDescription = stringResource(R.string.cd_scan_hero),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(
                      Color(0xF00B0F14),
                      Color(0xCC0B0F14),
                      Color(0x330B0F14),
                    ),
                  ),
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              OnDeviceBadge()
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = stringResource(R.string.scan_hero_title),
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color(0xFFEBF2F7),
                  modifier = Modifier.fillMaxWidth(0.84f),
                )
                Text(
                  text = stringResource(R.string.scan_hero_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFB3C3D4),
                  modifier = Modifier.fillMaxWidth(0.82f),
                )
              }
            }
          }
        }
      }

      // Primary actions
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
              )
            },
            modifier = Modifier
              .weight(1.35f)
              .height(52.dp)
              .testTag("pick_photo_button"),
            shape = RoundedCornerShape(16.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.PhotoLibrary,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.btn_pick_photo))
          }
          OutlinedButton(
            onClick = launchCamera,
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .testTag("take_photo_button"),
            shape = RoundedCornerShape(16.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CameraAlt,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.btn_take_photo))
          }
        }
      }

      // Camera permission fallback message
      if (showCameraDeniedNote) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
              )
              Text(
                text = stringResource(R.string.scan_camera_denied),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
          }
        }
      }

      // Live Scan State
      when (scanState) {
        is ScanUiState.Idle -> {
          item {
            Surface(
              shape = RoundedCornerShape(22.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                  modifier = Modifier.size(62.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Rounded.FaceRetouchingNatural,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(30.dp),
                    )
                  }
                }
                Text(
                  text = stringResource(R.string.scan_face_empty_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.scan_face_empty_body),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        is ScanUiState.Analyzing -> {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              FaceOverlayPreview(
                imageModel = scanState.sourceUri,
                faces = emptyList(),
                isAnalyzing = true,
                aspectRatio = 0.85f,
                contentDescription = stringResource(R.string.cd_scanned_photo),
              )
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                  )
                  Text(
                    text = stringResource(R.string.scan_analyzing),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        is ScanUiState.Error -> {
          item {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Analysis failed",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                  text = scanState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                OutlinedButton(
                  onClick = onRescan,
                  modifier = Modifier.testTag("retry_scan_button"),
                ) {
                  Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text(stringResource(R.string.btn_rescan))
                }
              }
            }
          }
        }

        is ScanUiState.Ready -> {
          val result = scanState.result
          val aspect = if (result.exif.width > 0 && result.exif.height > 0) {
            result.exif.width.toFloat() / result.exif.height.toFloat()
          } else {
            0.85f
          }

          item {
            FaceOverlayPreview(
              imageModel = result.previewPath,
              faces = result.faces,
              isAnalyzing = false,
              aspectRatio = aspect,
              contentDescription = stringResource(R.string.cd_scanned_photo),
            )
          }

          // Readiness & face summary card
          item {
            FaceSummaryCard(
              result = result,
              onShareFace = {
                val path = result.cropPath ?: result.previewPath
                onShareImage(path)
              },
              onCheckPlatforms = onGoToPlatforms,
            )
          }

          // EXIF Metadata privacy inspector card
          item {
            ExifReportCard(
              result = result,
              onSaveSafeCopy = { onSaveSafeCopy(result.previewPath) },
            )
          }
        }
      }

      // Live platform audit snapshot strip
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          onClick = onGoToPlatforms,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("scan_platform_summary_card"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            OpticalScoreGauge(
              scorePercent = stats.auditedPercent,
              caption = "AUDITED",
              size = 66.dp,
              strokeWidth = 6.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = "Social & Web Presence Check",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${stats.checkingCount} still checking · ${stats.foundCount} found · ${stats.cleanCount} clean · ${stats.pendingCount} pending",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Icon(
              imageVector = Icons.Rounded.TravelExplore,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun FaceSummaryCard(
  result: ActiveScanResult,
  onShareFace: () -> Unit,
  onCheckPlatforms: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        OpticalScoreGauge(
          scorePercent = result.lookupReadinessScore,
          caption = "MATCH FIT",
          size = 78.dp,
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = result.readinessLabel,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = if (result.faces.isEmpty()) {
              stringResource(R.string.scan_no_faces)
            } else {
              "${result.faces.size} face${if (result.faces.size > 1) "s" else ""} detected locally · ${result.readinessAdvice}"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      AnimatedVisibility(visible = result.faces.isNotEmpty()) {
        val primary = result.faces.firstOrNull()
        if (primary != null) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            result.cropPath?.let { crop ->
              AsyncImage(
                model = File(crop),
                contentDescription = stringResource(R.string.cd_face_crop),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(64.dp)
                  .clip(RoundedCornerShape(14.dp)),
              )
            }
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "PRIMARY FACE READOUT",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Yaw ${primary.headYaw.roundToInt()}° · Pitch ${primary.headPitch.roundToInt()}° · Roll ${primary.headRoll.roundToInt()}°",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              val smilePct = primary.smilingProb?.let { "${(it * 100).roundToInt()}% smile" } ?: "Landmarks mapped"
              Text(
                text = "${primary.landmarks.size} landmarks · $smilePct",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onShareFace,
          modifier = Modifier
            .weight(1f)
            .testTag("share_face_crop_button"),
        ) {
          Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (result.cropPath != null) {
              stringResource(R.string.btn_share_face)
            } else {
              stringResource(R.string.btn_share_photo)
            },
          )
        }
        OutlinedButton(
          onClick = onCheckPlatforms,
          modifier = Modifier
            .weight(1f)
            .testTag("go_to_platforms_button"),
        ) {
          Icon(Icons.Rounded.TravelExplore, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.btn_check_platforms))
        }
      }
    }
  }
}

@Composable
private fun ExifReportCard(
  result: ActiveScanResult,
  onSaveSafeCopy: () -> Unit,
) {
  val exif = result.exif
  val gpsColor = if (exif.hasGps) StatusFoundCoral else StatusCleanEmerald

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.scan_exif_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${exif.exposedTagCount} TAG${if (exif.exposedTagCount == 1) "" else "S"}",
          style = MaterialTheme.typography.labelMedium,
          color = if (exif.exposedTagCount > 0) MaterialTheme.colorScheme.tertiary else StatusCleanEmerald,
        )
      }

      // GPS status row
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = gpsColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, gpsColor.copy(alpha = 0.35f)),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (exif.hasGps) Icons.Rounded.GpsFixed else Icons.Rounded.GpsOff,
            contentDescription = null,
            tint = gpsColor,
            modifier = Modifier.size(20.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(
                if (exif.hasGps) R.string.scan_exif_gps_alert else R.string.scan_exif_clean,
              ),
              style = MaterialTheme.typography.titleSmall,
              color = gpsColor,
            )
            Text(
              text = exif.gpsSummary ?: "Safe from embedded location coordinates.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      ExifLine("Resolution", "${exif.width} × ${exif.height} px · ${exif.orientationLabel}")
      if (exif.fileSizeKb > 0) ExifLine("File Size", "${exif.fileSizeKb} KB")
      exif.cameraModel?.let {
        ExifLine("Camera", listOfNotNull(exif.cameraMake, it).joinToString(" "))
      }
      exif.dateTime?.let { ExifLine("Captured", it) }
      exif.software?.let { ExifLine("Software", it) }
      exif.focalLength?.let { ExifLine("Focal Length", it) }

      Button(
        onClick = onSaveSafeCopy,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.secondary,
          contentColor = MaterialTheme.colorScheme.onSecondary,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("save_safe_copy_button"),
      ) {
        Icon(
          imageVector = if (exif.exposedTagCount > 0) Icons.Rounded.CleaningServices else Icons.Rounded.CheckCircle,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.btn_save_safe_copy))
      }
    }
  }
}

@Composable
private fun ExifLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
