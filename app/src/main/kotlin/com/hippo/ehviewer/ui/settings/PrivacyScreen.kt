package com.hippo.ehviewer.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import com.ehviewer.core.i18n.R
import com.ehviewer.core.util.launch
import com.ehviewer.core.util.withIOContext
import com.hippo.ehviewer.EhApplication.Companion.searchDatabase
import com.hippo.ehviewer.EhApplication.Companion.thumbCache
import com.hippo.ehviewer.EhApplication.Companion.thumbMemoryCache
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState
import com.hippo.ehviewer.library.BrowseModePersist
import com.hippo.ehviewer.library.NetworkFolderIndexCache
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.isAuthenticationSupported
import com.hippo.ehviewer.ui.main.HttpShare
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.hippo.ehviewer.ui.screen.adaptiveTopAppBarColors
import com.hippo.ehviewer.util.AppConfig
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import moe.tarsin.snackbar

@Destination<RootGraph>
@Composable
fun AnimatedVisibilityScope.PrivacyScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    fun launchSnackbar(message: String) = launch { snackbar(message) }
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.settings_privacy)) },
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
                colors = adaptiveTopAppBarColors(),
                navigationIcon = { NavigationIcon() },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
        ) {
            val security = Settings.security.asMutableState()
            SwitchPreference(
                title = stringResource(id = R.string.settings_privacy_require_unlock),
                state = security,
                enabled = isAuthenticationSupported(),
            )
            AnimatedVisibility(visible = security.value) {
                val securityDelay = Settings.securityDelay.asMutableState()
                val summary = if (securityDelay.value == 0) {
                    stringResource(id = R.string.settings_privacy_require_unlock_delay_summary_immediately)
                } else {
                    stringResource(id = R.string.settings_privacy_require_unlock_delay_summary, securityDelay.value)
                }
                IntSliderPreference(
                    maxValue = 30,
                    title = stringResource(id = R.string.settings_privacy_require_unlock_delay),
                    summary = summary,
                    state = securityDelay,
                    enabled = isAuthenticationSupported(),
                )
            }
            SwitchPreference(
                title = stringResource(id = R.string.settings_privacy_secure),
                state = Settings.enabledSecurity.asMutableState(),
            )
            SimpleMenuPreferenceInt(
                title = stringResource(R.string.settings_privacy_hidden_indicator),
                entry = com.hippo.ehviewer.R.array.hidden_indicator_entries,
                entryValueRes = com.hippo.ehviewer.R.array.hidden_indicator_values,
                state = Settings.hiddenIndicator.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.settings_privacy_scan_hidden_files),
                state = Settings.scanHiddenFiles.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.settings_privacy_save_file_markers),
                state = Settings.saveFileMarkers.asMutableState(),
            )
            val folderBrowseModeCleared = stringResource(id = R.string.folder_browse_mode_cleared)
            Preference(
                title = stringResource(id = R.string.settings_privacy_clear_folder_browse_mode),
            ) {
                launch {
                    withIOContext { BrowseModePersist.clearAll() }
                    launchSnackbar(folderBrowseModeCleared)
                }
            }
            val folderIndexCacheCleared = stringResource(id = R.string.folder_index_cache_cleared)
            Preference(
                title = stringResource(id = R.string.settings_privacy_clear_folder_index_cache),
            ) {
                launch {
                    withIOContext { NetworkFolderIndexCache.clearAll() }
                    launchSnackbar(folderIndexCacheCleared)
                }
            }
            val appCacheCleared = stringResource(id = R.string.app_cache_cleared)
            WorkPreference(
                title = stringResource(id = R.string.settings_privacy_clear_cache),
            ) {
                thumbMemoryCache.clear()
                runCatching { thumbCache.clear() }
                AppConfig.clearAppCacheFolders()
                launchSnackbar(appCacheCleared)
            }
        }
    }
}
