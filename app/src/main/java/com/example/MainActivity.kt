package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.PlatformCatalog
import com.example.engine.ExternalLookupLauncher
import com.example.ui.AppTab
import com.example.ui.MirrorCheckViewModel
import com.example.ui.components.PlatformDetailSheet
import com.example.ui.screens.PlatformsScreen
import com.example.ui.screens.ProtectScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.MirrorCheckTheme

private data class NavDestination(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val NAV_DESTINATIONS = listOf(
  NavDestination(AppTab.SCAN, R.string.nav_scan, Icons.Rounded.Radar, Icons.Outlined.Radar, "nav_scan"),
  NavDestination(AppTab.PLATFORMS, R.string.nav_check, Icons.Rounded.Public, Icons.Outlined.Public, "nav_platforms"),
  NavDestination(AppTab.PROTECT, R.string.nav_protect, Icons.Rounded.Shield, Icons.Outlined.Shield, "nav_protect"),
  NavDestination(AppTab.VAULT, R.string.nav_history, Icons.Rounded.History, Icons.Outlined.History, "nav_vault"),
)

class MainActivity : ComponentActivity() {
  private val viewModel: MirrorCheckViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
      MirrorCheckTheme(darkTheme = darkTheme) {
        MirrorCheckApp(viewModel = viewModel)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MirrorCheckApp(viewModel: MirrorCheckViewModel) {
  val context = LocalContext.current
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
  val scanState by viewModel.scanState.collectAsStateWithLifecycle()
  val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
  val checksMap by viewModel.platformChecksMap.collectAsStateWithLifecycle()
  val identity by viewModel.identityProfile.collectAsStateWithLifecycle()
  val platformFilter by viewModel.platformFilter.collectAsStateWithLifecycle()
  val selectedPlatformId by viewModel.selectedPlatformId.collectAsStateWithLifecycle()
  val hygieneIds by viewModel.hygieneCompletedIds.collectAsStateWithLifecycle()
  val scans by viewModel.scans.collectAsStateWithLifecycle()
  val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(toastMessage) {
    val msg = toastMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeToast()
    }
  }

  // Return to Scan tab on system back from secondary tabs
  BackHandler(enabled = currentTab != AppTab.SCAN && selectedPlatformId == null) {
    viewModel.selectTab(AppTab.SCAN)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 680.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.statusBars,
      snackbarHost = {
        SnackbarHost(
          hostState = snackbarHostState,
          modifier = if (useRail) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier,
        )
      },
      topBar = {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Radar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                  .padding(end = 10.dp)
                  .size(24.dp),
              )
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
          },
          actions = {
            IconButton(
              onClick = { viewModel.toggleTheme() },
              modifier = Modifier.testTag("theme_toggle_button"),
            ) {
              Icon(
                imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = stringResource(R.string.cd_toggle_theme),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
          ),
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            NAV_DESTINATIONS.forEach { dest ->
              val selected = currentTab == dest.tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  NavIconWithBadge(
                    dest = dest,
                    selected = selected,
                    checkingCount = stats.checkingCount,
                  )
                },
                label = {
                  Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                  )
                },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .let { mod ->
            if (useRail) mod.windowInsetsPadding(WindowInsets.navigationBars) else mod
          },
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            NAV_DESTINATIONS.forEach { dest ->
              val selected = currentTab == dest.tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  NavIconWithBadge(
                    dest = dest,
                    selected = selected,
                    checkingCount = stats.checkingCount,
                  )
                },
                label = {
                  Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                  )
                },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          Crossfade(
            targetState = currentTab,
            animationSpec = tween(durationMillis = 200),
            label = "tab_crossfade",
          ) { tab ->
            when (tab) {
              AppTab.SCAN -> ScanScreen(
                scanState = scanState,
                stats = stats,
                onPhotoSelected = { uri -> viewModel.analyzePhoto(uri) },
                onRescan = { viewModel.rescanLastPhoto() },
                onSaveSafeCopy = { previewPath -> viewModel.saveSafeStrippedCopy(previewPath) },
                onShareImage = { path ->
                  ExternalLookupLauncher.shareImageFile(
                    context = context,
                    filePath = path,
                    chooserTitle = "Share photo to visual search",
                  )
                },
                onGoToPlatforms = { viewModel.selectTab(AppTab.PLATFORMS) },
              )

              AppTab.PLATFORMS -> PlatformsScreen(
                stats = stats,
                checksMap = checksMap,
                identity = identity,
                activeFilter = platformFilter,
                onSelectFilter = { viewModel.setPlatformFilter(it) },
                onSaveIdentity = { n, h, e, c, dob, country ->
                  viewModel.saveIdentity(n, h, e, c, dob, country)
                },
                onOpenPlatform = { id -> viewModel.openPlatformDetail(id) },
                onQuickLaunch = { meta, url ->
                  viewModel.markPlatformChecking(meta.id)
                  ExternalLookupLauncher.openUrl(context, url)
                },
                onLaunchNextCheck = {
                  val nextId = viewModel.nextPendingPlatformId()
                  if (nextId != null) {
                    viewModel.openPlatformDetail(nextId)
                  }
                },
              )

              AppTab.PROTECT -> ProtectScreen(
                stats = stats,
                completedHygieneIds = hygieneIds,
                onToggleHygiene = { id, done -> viewModel.toggleHygieneItem(id, done) },
                onOpenOfficialUrl = { url -> ExternalLookupLauncher.openUrl(context, url) },
              )

              AppTab.VAULT -> VaultScreen(
                scans = scans,
                onShareScan = { path ->
                  ExternalLookupLauncher.shareImageFile(
                    context = context,
                    filePath = path,
                    chooserTitle = "Share saved photo crop",
                  )
                },
                onDeleteScan = { rec -> viewModel.deleteScan(rec) },
                onWipeAll = { viewModel.wipeAllData() },
              )
            }
          }
        }
      }
    }

    // Platform Detail Bottom Sheet
    val openMeta = selectedPlatformId?.let { PlatformCatalog.findById(it) }
    if (openMeta != null) {
      PlatformDetailSheet(
        meta = openMeta,
        checkEntity = checksMap[openMeta.id],
        identity = identity,
        shareableFacePath = viewModel.activeShareableFacePath(),
        onDismiss = { viewModel.closePlatformDetail() },
        onOpenSearch = { url ->
          viewModel.markPlatformChecking(openMeta.id)
          ExternalLookupLauncher.openUrl(context, url)
        },
        onShareFacePhoto = { path ->
          viewModel.markPlatformChecking(openMeta.id)
          ExternalLookupLauncher.shareImageFile(
            context = context,
            filePath = path,
            chooserTitle = "Send face crop to ${openMeta.name}",
          )
        },
        onOpenRemoval = { url -> ExternalLookupLauncher.openUrl(context, url) },
        onSaveStatus = { status, foundUrl, notes ->
          viewModel.updatePlatformStatus(openMeta.id, status, foundUrl, notes)
        },
      )
    }
  }
}

@Composable
private fun NavIconWithBadge(
  dest: NavDestination,
  selected: Boolean,
  checkingCount: Int,
) {
  val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
  if (dest.tab == AppTab.PLATFORMS && checkingCount > 0) {
    BadgedBox(
      badge = {
        Badge(
          containerColor = MaterialTheme.colorScheme.tertiary,
          contentColor = MaterialTheme.colorScheme.onTertiary,
        ) {
          Text("$checkingCount")
        }
      },
    ) {
      Icon(imageVector = icon, contentDescription = null)
    }
  } else {
    Icon(imageVector = icon, contentDescription = null)
  }
}
