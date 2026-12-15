package com.hippo.ehviewer.ui.settings

import android.content.Context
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.ehviewer.core.i18n.R
import com.ehviewer.core.util.launch
import com.ehviewer.core.util.launchIO
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState
import com.hippo.ehviewer.ui.DefaultVideoPlayer
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.main.NavigationIcon
import com.hippo.ehviewer.ui.screen.adaptiveTopAppBarColors
import com.hippo.ehviewer.ui.tools.awaitSelectItem
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import moe.tarsin.snackbar

/**
 * General app appearance / library list settings.
 * EH account, site, tags, and gallery-detail prefs were removed from the UI.
 */
@Destination<RootGraph>
@Composable
fun AnimatedVisibilityScope.EhScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    fun launchSnackbar(message: String) = launch { snackbar(message) }
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.settings_general)) },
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
            SimpleMenuPreferenceInt(
                title = stringResource(id = R.string.dark_theme),
                entry = com.hippo.ehviewer.R.array.night_mode_entries,
                entryValueRes = com.hippo.ehviewer.R.array.night_mode_values,
                state = Settings.theme.asMutableState(),
            )
            val listMode = Settings.listMode.asMutableState()
            SimpleMenuPreferenceInt(
                title = stringResource(id = R.string.settings_eh_list_mode),
                entry = com.hippo.ehviewer.R.array.list_mode_entries,
                entryValueRes = com.hippo.ehviewer.R.array.list_mode_entry_values,
                state = listMode,
            )
            AnimatedVisibility(visible = listMode.value == 0) {
                IntSliderPreference(
                    maxValue = 60,
                    minValue = 20,
                    step = 7,
                    title = stringResource(id = R.string.list_tile_thumb_size),
                    state = Settings.listThumbSize.asMutableState(),
                )
            }
            IntSliderPreference(
                maxValue = Settings.GRID_CELL_MAX_DP,
                minValue = Settings.GRID_CELL_MIN_DP,
                step = (Settings.GRID_CELL_MAX_DP - Settings.GRID_CELL_MIN_DP) / Settings.GRID_CELL_STEP_DP - 1,
                title = stringResource(id = R.string.settings_eh_thumb_columns),
                state = Settings.gridCellSize.asMutableState(),
            )
            SimpleMenuPreferenceInt(
                title = stringResource(id = R.string.settings_square_grid),
                entry = com.hippo.ehviewer.R.array.square_grid_entries,
                entryValueRes = com.hippo.ehviewer.R.array.square_grid_values,
                state = Settings.squareGrid.asMutableState(),
            )
            SimpleMenuPreferenceInt(
                title = stringResource(R.string.settings_grid_caption_mode),
                entry = com.hippo.ehviewer.R.array.caption_mode_entries,
                entryValueRes = com.hippo.ehviewer.R.array.caption_mode_values,
                state = Settings.gridCaptionMode.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(R.string.settings_folder_only_captions),
                state = Settings.folderOnlyCaptions.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.browse_folder_thumbs),
                state = Settings.browseFolderThumbs.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.settings_video_folder_cover),
                state = Settings.videoFolderCover.asMutableState(),
            )
            @Composable
            fun CaptionOverflowPreference(title: Int, state: androidx.compose.runtime.MutableState<Int>) {
                SimpleMenuPreferenceInt(
                    title = stringResource(title),
                    summary = if (state.value == 1) stringResource(R.string.settings_overflow_caption_summary) else null,
                    entry = com.hippo.ehviewer.R.array.caption_overflow_entries,
                    entryValueRes = com.hippo.ehviewer.R.array.caption_overflow_values,
                    state = state,
                )
            }
            CaptionOverflowPreference(R.string.settings_folder_overflow_menu, Settings.folderOverflowMenu.asMutableState())
            val alwaysExitToDir = Settings.alwaysExitToDir.asMutableState()
            val sidePanelDirBackToUpper = Settings.sidePanelDirBackToUpper.asMutableState()
            SwitchPreference(
                title = stringResource(id = R.string.settings_general_back_to_upper_dir),
                state = alwaysExitToDir,
            )
            AnimatedVisibility(visible = !alwaysExitToDir.value) {
                SwitchPreference(
                    title = stringResource(id = R.string.settings_general_side_panel_dir_back_to_upper),
                    state = sidePanelDirBackToUpper,
                )
            }
            LaunchedEffect(alwaysExitToDir.value) {
                if (alwaysExitToDir.value && !sidePanelDirBackToUpper.value) {
                    sidePanelDirBackToUpper.value = true
                }
            }
            SwitchPreference(
                title = stringResource(id = R.string.settings_network_folder_index_cache),
                state = Settings.networkFolderIndexCache.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.settings_network_folder_index_quick_scan),
                state = Settings.networkFolderIndexQuickScan.asMutableState(),
            )
            val context = LocalContext.current
            val useMedia3Player = Settings.useMedia3Player.asMutableState()
            SwitchPreference(
                title = stringResource(id = R.string.settings_use_media3_player),
                state = useMedia3Player,
            )
            Media3FrameGrabPreference()
            AnimatedVisibility(visible = useMedia3Player.value) {
                SwitchPreference(
                    title = stringResource(id = R.string.settings_media3_skip_unsupported_formats),
                    state = Settings.media3SkipUnsupportedFormats.asMutableState(),
                )
            }
            SimpleMenuPreferenceInt(
                title = stringResource(id = R.string.settings_video_scroll_to_next),
                entry = com.hippo.ehviewer.R.array.video_scroll_to_next_entries,
                entryValueRes = com.hippo.ehviewer.R.array.video_scroll_to_next_values,
                state = Settings.videoScrollToNext.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.settings_media3_swap_level_gestures),
                state = Settings.media3SwapLevelGestures.asMutableState(),
            )
            var defaultVideoPlayer by Settings.defaultVideoPlayerComponent.asMutableState()
            val alwaysAsk = stringResource(id = R.string.settings_default_video_player_always_ask)
            val noVideoApps = stringResource(id = R.string.settings_default_video_player_none)
            Preference(
                title = stringResource(id = R.string.settings_default_video_player),
                summary = DefaultVideoPlayer.summary(context, defaultVideoPlayer, alwaysAsk),
            ) {
                launchIO {
                    val candidates = DefaultVideoPlayer.listCandidates(context)
                    if (candidates.isEmpty() && defaultVideoPlayer.isBlank()) {
                        launchSnackbar(noVideoApps)
                        return@launchIO
                    }
                    val labels = buildList {
                        add(alwaysAsk)
                        candidates.forEach { c ->
                            add("${c.label}\n${c.flattened}")
                        }
                    }
                    val selected = when {
                        defaultVideoPlayer.isBlank() -> 0
                        else -> {
                            val i = candidates.indexOfFirst { it.flattened == defaultVideoPlayer }
                            if (i >= 0) i + 1 else 0
                        }
                    }
                    val index = awaitSelectItem(
                        items = labels,
                        title = R.string.settings_default_video_player,
                        selected = selected,
                    )
                    defaultVideoPlayer = if (index <= 0) {
                        ""
                    } else {
                        candidates[index - 1].flattened
                    }
                }
            }
            SwitchPreference(
                title = stringResource(id = R.string.settings_download_network_video_thumbs),
                state = Settings.downloadNetworkVideoThumbs.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.settings_photo_grid_mode),
                state = Settings.photoGridMode.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.settings_download_network_photo_grid_thumb),
                state = Settings.downloadNetworkPhotoGridThumb.asMutableState(),
            )
            SwitchPreference(
                title = stringResource(id = R.string.settings_save_photo_grid_original_cache),
                state = Settings.saveThumbOriginalCache.asMutableState(),
            )
        }
    }
}
