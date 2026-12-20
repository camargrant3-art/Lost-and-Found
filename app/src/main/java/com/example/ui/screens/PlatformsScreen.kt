package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CameraFront
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.IdentityProfileEntity
import com.example.data.local.PlatformCheckEntity
import com.example.domain.CheckStatus
import com.example.domain.PlatformCatalog
import com.example.domain.PlatformCategory
import com.example.domain.PlatformMeta
import com.example.domain.PublicSearchParams
import com.example.ui.DashboardStats
import com.example.ui.PlatformFilter
import com.example.ui.components.StatusPill
import com.example.ui.theme.StatusCheckingAmber
import com.example.ui.theme.StatusCleanEmerald
import com.example.ui.theme.StatusFoundCoral
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlatformsScreen(
  stats: DashboardStats,
  checksMap: Map<String, PlatformCheckEntity>,
  identity: IdentityProfileEntity,
  activeFilter: PlatformFilter,
  onSelectFilter: (PlatformFilter) -> Unit,
  onSaveIdentity: (
    fullName: String,
    handle: String,
    email: String,
    city: String,
    birthDate: String,
    country: String,
  ) -> Unit,
  onOpenPlatform: (platformId: String) -> Unit,
  onQuickLaunch: (platform: PlatformMeta, url: String) -> Unit,
  onLaunchNextCheck: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var identityExpanded by remember { mutableStateOf(false) }
  var nameInput by remember(identity) { mutableStateOf(identity.fullName) }
  var handleInput by remember(identity) { mutableStateOf(identity.primaryHandle) }
  var emailInput by remember(identity) { mutableStateOf(identity.emailOrDomain) }
  var cityInput by remember(identity) { mutableStateOf(identity.cityKeyword) }
  var birthDateInput by remember(identity) { mutableStateOf(identity.birthDate) }
  var countryInput by remember(identity) { mutableStateOf(identity.country) }

  val filteredPlatforms = remember(activeFilter, checksMap) {
    PlatformCatalog.platforms.filter { meta ->
      val st = CheckStatus.fromKey(checksMap[meta.id]?.statusKey ?: CheckStatus.READY.key)
      when (activeFilter) {
        PlatformFilter.ALL -> true
        PlatformFilter.PUBLIC_RECORDS -> meta.category == PlatformCategory.PUBLIC_RECORDS
        PlatformFilter.CHECKING -> st == CheckStatus.CHECKING
        PlatformFilter.FOUND -> st == CheckStatus.FOUND || st == CheckStatus.REMOVAL_REQUESTED
        PlatformFilter.CLEAN -> st == CheckStatus.CLEAN
        PlatformFilter.PENDING -> st == CheckStatus.READY
      }
    }
  }

  val socialList = filteredPlatforms.filter { it.category == PlatformCategory.SOCIAL }
  val visualList = filteredPlatforms.filter { it.category == PlatformCategory.REVERSE_IMAGE }
  val publicRecordsList = filteredPlatforms.filter { it.category == PlatformCategory.PUBLIC_RECORDS }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header + live KPI tiles
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = stringResource(R.string.platforms_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MiniStatTile(
              label = "Checking",
              count = stats.checkingCount,
              accent = StatusCheckingAmber,
              modifier = Modifier.weight(1f),
            )
            MiniStatTile(
              label = "Found",
              count = stats.foundCount + stats.removalCount,
              accent = StatusFoundCoral,
              modifier = Modifier.weight(1f),
            )
            MiniStatTile(
              label = "Clean",
              count = stats.cleanCount,
              accent = StatusCleanEmerald,
              modifier = Modifier.weight(1f),
            )
            MiniStatTile(
              label = "Pending",
              count = stats.pendingCount,
              accent = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
          }

          Button(
            onClick = onLaunchNextCheck,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("launch_next_check_button"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.btn_launch_next))
          }
        }
      }

      // Honest API transparency banner
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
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
              text = stringResource(R.string.platforms_transparency),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Expandable Identity Search Info Card
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          onClick = { identityExpanded = !identityExpanded },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("identity_card_toggle"),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AlternateEmail,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.platforms_identity_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                val summary = listOf(
                  identity.fullName,
                  identity.primaryHandle,
                  identity.birthDate,
                  identity.cityKeyword,
                  identity.country,
                )
                  .filter { it.isNotBlank() }
                  .joinToString(" · ")
                  .ifBlank { "Tap to personalize queries for all ${PlatformCatalog.platforms.size} sources" }
                Text(
                  text = summary,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Icon(
                imageVector = if (identityExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            AnimatedVisibility(visible = identityExpanded) {
              Column(
                modifier = Modifier.padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = stringResource(R.string.platforms_identity_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                  value = nameInput,
                  onValueChange = { nameInput = it },
                  label = { Text(stringResource(R.string.label_full_name)) },
                  singleLine = true,
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("identity_name_input"),
                )
                OutlinedTextField(
                  value = handleInput,
                  onValueChange = { handleInput = it },
                  label = { Text(stringResource(R.string.label_primary_handle)) },
                  placeholder = { Text("@yourhandle") },
                  singleLine = true,
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("identity_handle_input"),
                )
                OutlinedTextField(
                  value = emailInput,
                  onValueChange = { emailInput = it },
                  label = { Text(stringResource(R.string.label_email_domain)) },
                  singleLine = true,
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("identity_email_input"),
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    label = { Text(stringResource(R.string.label_city_keyword)) },
                    singleLine = true,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("identity_city_input"),
                  )
                  OutlinedTextField(
                    value = countryInput,
                    onValueChange = { countryInput = it },
                    label = { Text(stringResource(R.string.label_country)) },
                    placeholder = { Text("US, UK, CA…") },
                    singleLine = true,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("identity_country_input"),
                  )
                }
                OutlinedTextField(
                  value = birthDateInput,
                  onValueChange = { birthDateInput = it },
                  label = { Text(stringResource(R.string.label_birth_date)) },
                  placeholder = { Text("YYYY or MM/DD/YYYY") },
                  singleLine = true,
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("identity_birth_date_input"),
                )
                Button(
                  onClick = {
                    onSaveIdentity(
                      nameInput,
                      handleInput,
                      emailInput,
                      cityInput,
                      birthDateInput,
                      countryInput,
                    )
                    identityExpanded = false
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_identity_button"),
                ) {
                  Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text(stringResource(R.string.btn_save_identity))
                }
              }
            }
          }
        }
      }

      // Filter chips
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PlatformFilter.entries.forEach { filter ->
            FilterChip(
              selected = activeFilter == filter,
              onClick = { onSelectFilter(filter) },
              label = { Text(filter.label) },
              modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
            )
          }
        }
      }

      // Visual & Face Search Engines section
      if (visualList.isNotEmpty()) {
        item {
          SectionHeader(
            title = stringResource(R.string.section_reverse_image),
            icon = Icons.Rounded.ImageSearch,
          )
        }
        items(visualList, key = { it.id }) { meta ->
          PlatformRowCard(
            meta = meta,
            entity = checksMap[meta.id],
            identity = identity,
            onOpenDetails = { onOpenPlatform(meta.id) },
            onQuickLaunch = { url -> onQuickLaunch(meta, url) },
          )
        }
      }

      // Social Media Platforms section
      if (socialList.isNotEmpty()) {
        item {
          SectionHeader(
            title = stringResource(R.string.section_social_platforms),
            icon = Icons.Rounded.Public,
          )
        }
        items(socialList, key = { it.id }) { meta ->
          PlatformRowCard(
            meta = meta,
            entity = checksMap[meta.id],
            identity = identity,
            onOpenDetails = { onOpenPlatform(meta.id) },
            onQuickLaunch = { url -> onQuickLaunch(meta, url) },
          )
        }
      }

      // Public & Government Info section (independent links only)
      if (publicRecordsList.isNotEmpty()) {
        item {
          SectionHeader(
            title = stringResource(R.string.section_public_records),
            icon = Icons.Rounded.AccountBalance,
          )
        }
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("public_records_disclaimer_banner"),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.Policy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.public_records_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
        items(publicRecordsList, key = { it.id }) { meta ->
          PlatformRowCard(
            meta = meta,
            entity = checksMap[meta.id],
            identity = identity,
            onOpenDetails = { onOpenPlatform(meta.id) },
            onQuickLaunch = { url -> onQuickLaunch(meta, url) },
          )
        }
      }

      if (socialList.isEmpty() && visualList.isEmpty() && publicRecordsList.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "No platforms match this filter",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Switch back to All to inspect every social network and visual search engine.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun MiniStatTile(
  label: String,
  count: Int,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = "$count",
        style = MaterialTheme.typography.headlineSmall,
        color = accent,
      )
      Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SectionHeader(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun PlatformRowCard(
  meta: PlatformMeta,
  entity: PlatformCheckEntity?,
  identity: IdentityProfileEntity,
  onOpenDetails: () -> Unit,
  onQuickLaunch: (String) -> Unit,
) {
  val status = CheckStatus.fromKey(entity?.statusKey ?: CheckStatus.READY.key)
  val queryUrl = remember(meta, identity) {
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
  val timeText = entity?.lastCheckedAt?.let { ts ->
    remember(ts) {
      SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(ts))
    }
  }

  Surface(
    onClick = onOpenDetails,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("platform_card_${meta.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      val containerColor = when (meta.category) {
        PlatformCategory.REVERSE_IMAGE -> MaterialTheme.colorScheme.secondaryContainer
        PlatformCategory.PUBLIC_RECORDS -> MaterialTheme.colorScheme.tertiaryContainer
        PlatformCategory.SOCIAL -> MaterialTheme.colorScheme.primaryContainer
      }
      val iconTint = when (meta.category) {
        PlatformCategory.REVERSE_IMAGE -> MaterialTheme.colorScheme.onSecondaryContainer
        PlatformCategory.PUBLIC_RECORDS -> MaterialTheme.colorScheme.onTertiaryContainer
        PlatformCategory.SOCIAL -> MaterialTheme.colorScheme.onPrimaryContainer
      }
      val iconVector = when (meta.category) {
        PlatformCategory.REVERSE_IMAGE -> Icons.Rounded.CameraFront
        PlatformCategory.PUBLIC_RECORDS -> Icons.Rounded.AccountBalance
        PlatformCategory.SOCIAL -> Icons.Rounded.Public
      }
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = iconVector,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = meta.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          StatusPill(status = status)
        }
        Text(
          text = meta.tagline,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
        if (timeText != null || !entity?.foundUrl.isNullOrBlank()) {
          Text(
            text = buildString {
              if (timeText != null) append("Checked $timeText")
              if (!entity?.foundUrl.isNullOrBlank()) {
                if (isNotEmpty()) append(" · ")
                append("Link saved")
              }
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      IconButton(
        onClick = { onQuickLaunch(queryUrl) },
        modifier = Modifier.testTag("platform_quick_launch_${meta.id}"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
          contentDescription = "Open ${meta.name} check",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
