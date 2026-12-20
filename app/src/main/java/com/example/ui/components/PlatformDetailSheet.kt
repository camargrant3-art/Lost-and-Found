package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.IdentityProfileEntity
import com.example.data.local.PlatformCheckEntity
import com.example.domain.CheckStatus
import com.example.domain.PlatformCategory
import com.example.domain.PlatformMeta
import com.example.domain.PublicSearchParams

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlatformDetailSheet(
  meta: PlatformMeta,
  checkEntity: PlatformCheckEntity?,
  identity: IdentityProfileEntity,
  shareableFacePath: String?,
  onDismiss: () -> Unit,
  onOpenSearch: (url: String) -> Unit,
  onShareFacePhoto: (path: String) -> Unit,
  onOpenRemoval: (url: String) -> Unit,
  onSaveStatus: (status: CheckStatus, foundUrl: String, notes: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedStatus by remember(checkEntity) {
    mutableStateOf(CheckStatus.fromKey(checkEntity?.statusKey ?: CheckStatus.READY.key))
  }
  var foundUrl by remember(checkEntity) { mutableStateOf(checkEntity?.foundUrl.orEmpty()) }
  var notes by remember(checkEntity) { mutableStateOf(checkEntity?.notes.orEmpty()) }

  val computedSearchUrl = remember(meta, identity) {
    meta.queryBuilder(
      PublicSearchParams(
        fullName = identity.fullName,
        handle = identity.primaryHandle,
        email = identity.emailOrDomain,
        city = identity.cityKeyword,
        birthDate = identity.birthDate,
        country = identity.country,
      ),
    )
  }
  val isPublicRecord = meta.category == PlatformCategory.PUBLIC_RECORDS

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = meta.name,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = meta.tagline,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StatusPill(status = selectedStatus)
      }

      // Honest API notice
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = meta.apiNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Action buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = { onOpenSearch(computedSearchUrl) },
          modifier = Modifier
            .weight(1f)
            .testTag("platform_open_search_btn"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.size(8.dp))
          Text(
            if (isPublicRecord) "Open Official Portal" else stringResource(R.string.btn_open_search),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (meta.supportsPhotoHandoff && shareableFacePath != null) {
          OutlinedButton(
            onClick = { onShareFacePhoto(shareableFacePath) },
            modifier = Modifier
              .weight(1f)
              .testTag("platform_share_face_btn"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.btn_share_to_engine))
          }
        }
        OutlinedButton(
          onClick = { onOpenRemoval(meta.removalUrl) },
          modifier = Modifier
            .weight(1f)
            .testTag("platform_open_removal_btn"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.size(6.dp))
          Text(
            if (isPublicRecord) "Official Guidance" else stringResource(R.string.btn_open_removal),
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Text(
        text = "Update Check Status",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CheckStatus.entries.forEach { st ->
          val (fg, bg) = statusColors(st)
          FilterChip(
            selected = selectedStatus == st,
            onClick = { selectedStatus = st },
            label = { Text(st.label, style = MaterialTheme.typography.labelLarge) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = bg,
              selectedLabelColor = fg,
            ),
            modifier = Modifier.testTag("status_chip_${st.key.lowercase()}"),
          )
        }
      }

      OutlinedTextField(
        value = foundUrl,
        onValueChange = { foundUrl = it },
        label = { Text(stringResource(R.string.label_found_url)) },
        placeholder = { Text("https://…") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("platform_found_url_input"),
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text(stringResource(R.string.label_notes)) },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("platform_notes_input"),
      )

      // Removal steps preview
      if (meta.removalSteps.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "Removal & Protection Steps",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            meta.removalSteps.forEachIndexed { idx, step ->
              Text(
                text = "${idx + 1}. $step",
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
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("platform_close_btn"),
        ) {
          Text(stringResource(R.string.btn_close))
        }
        Spacer(Modifier.weight(1f))
        Button(
          onClick = {
            onSaveStatus(selectedStatus, foundUrl, notes)
            onDismiss()
          },
          modifier = Modifier.testTag("platform_save_status_btn"),
        ) {
          Text(stringResource(R.string.btn_save_status))
        }
      }
      Spacer(Modifier.height(4.dp))
    }
  }
}
