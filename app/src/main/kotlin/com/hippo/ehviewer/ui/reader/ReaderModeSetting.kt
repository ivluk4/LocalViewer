package com.hippo.ehviewer.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.integerArrayResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState
import eu.kanade.tachiyomi.ui.reader.setting.AutoRotateMode
import eu.kanade.tachiyomi.ui.reader.setting.DecodeSizeType
import eu.kanade.tachiyomi.ui.reader.setting.OrientationType
import eu.kanade.tachiyomi.ui.reader.setting.PageTransitionType
import eu.kanade.tachiyomi.ui.reader.setting.ReadingModeQuickSwitch
import eu.kanade.tachiyomi.ui.reader.setting.ReadingModeType
import eu.kanade.tachiyomi.ui.reader.setting.SlideshowPlaybackMode

@Composable
fun ReaderModeSetting(
    isWebtoon: Boolean,
    isDocument: Boolean = false,
    supportsSlideshow: Boolean = true,
    supportsPageTransitions: Boolean = true,
    supportsScreenWidget: Boolean = true,
) = Column(modifier = Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
    val readingMode = Settings.readingMode.asMutableState()
    SpinnerChoice(
        title = stringResource(id = R.string.pref_category_reading_mode),
        entries = ReadingModeType.supportedModes.map { stringResource(it.stringRes) }.toTypedArray(),
        values = ReadingModeType.supportedModes.map { it.prefValue },
        field = readingMode,
        onSelected = Settings::selectReadingMode,
    )
    SpinnerChoice(
        title = stringResource(id = R.string.pref_reading_mode_quick_switch),
        entries = ReadingModeQuickSwitch.supportedOptions.map { stringResource(it.stringRes) }.toTypedArray(),
        values = ReadingModeQuickSwitch.supportedOptions.map { it.prefValue },
        field = Settings.readingModeQuickSwitch.asMutableState(),
    )
    if (supportsPageTransitions) {
        SpinnerChoice(
            title = stringResource(R.string.pref_reader_page_transition),
            entries = PageTransitionType.entries.map { stringResource(it.stringRes) }.toTypedArray(),
            values = PageTransitionType.entries.map { it.prefValue },
            field = Settings.pageTransition.asMutableState(),
        )
    }
    if (isWebtoon) {
        if (isDocument && ReadingModeType.fromPdfPreference(readingMode.value) == ReadingModeType.WEBTOON) {
            SwitchChoice(
                title = stringResource(R.string.pref_ebook_seamless_scrolling),
                field = Settings.ebookSeamlessScrolling.asMutableState(),
            )
        }
    }
    SpinnerChoice(
        title = stringResource(id = R.string.rotation_type),
        entries = OrientationType.supportedModes.map { stringResource(it.stringRes) }.toTypedArray(),
        values = OrientationType.supportedModes.map { it.prefValue },
        field = Settings.orientationMode.asMutableState(),
    )
    SpinnerChoice(
        title = stringResource(id = R.string.pref_auto_rotate_mode),
        entries = arrayOf(
            stringResource(id = R.string.pref_auto_rotate_off),
            stringResource(id = R.string.pref_auto_rotate_cw),
            stringResource(id = R.string.pref_auto_rotate_ccw),
        ),
        values = listOf(0, 1, 2),
        field = Settings.autoRotateMode.asMutableState(),
    )
    Spacer(modifier = Modifier.size(16.dp))
    Crossfade(targetState = isWebtoon, label = "Setting") { webtoon ->
        if (webtoon) {
            WebtoonSetting()
        } else {
            PagerSetting(showScreenWidget = supportsScreenWidget && readingMode.value != ReadingModeType.SLIDESHOW.prefValue)
        }
    }
}

@Composable
private fun PagerSetting(showScreenWidget: Boolean) = Column {
    Text(
        text = stringResource(id = R.string.pager_viewer),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val pagerNav = Settings.readerPagerNav.asMutableState()
    SpinnerChoice(
        title = stringResource(id = R.string.pref_viewer_nav),
        entries = arrayOf(
            stringResource(id = R.string.right_and_left_nav),
            stringResource(id = R.string.disabled_nav),
        ),
        values = listOf(4, 5),
        field = pagerNav,
    )
    if (showScreenWidget) ScreenWidgetSetting(slideshow = false)
    val scaleType = Settings.imageScaleType.asMutableState()
    SpinnerChoice(
        title = stringResource(id = R.string.pref_image_scale_type),
        entries = stringArrayResource(id = com.hippo.ehviewer.R.array.image_scale_type),
        values = listOf(1, 2, 3, 4, 5, 6, 7),
        field = scaleType,
    )
}

@Composable
private fun WebtoonSetting() = Column {
    Text(
        text = stringResource(id = R.string.webtoon_viewer),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    SpinnerChoice(
        title = stringResource(id = R.string.pref_webtoon_side_padding),
        entries = stringArrayResource(id = com.hippo.ehviewer.R.array.webtoon_side_padding),
        values = integerArrayResource(id = com.hippo.ehviewer.R.array.webtoon_side_padding_values).toList(),
        field = Settings.webtoonSidePadding.asMutableState(),
    )
}

@Composable
private fun SlideshowSetting() = Column {
    Spacer(modifier = Modifier.size(16.dp))
    Text(
        text = stringResource(R.string.slideshow_viewer),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val autoScroll = Settings.slideshowAutoScroll.asMutableState()
    val scrollSpeed = Settings.slideshowAutoScrollSpeed.asMutableState()
    val duration = Settings.slideshowDisplaySeconds.asMutableState()
    AnimatedVisibility(visible = !autoScroll.value || scrollSpeed.value <= 0) {
        Column {
            Text(
                text = stringResource(R.string.pref_slideshow_display_time),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            SliderChoice(
                startSlot = {},
                endSlot = { Text(stringResource(R.string.pref_slideshow_seconds, duration.value)) },
                range = 3..200,
                field = duration,
            )
        }
    }
    AnimatedVisibility(visible = autoScroll.value) {
        Column {
            Text(
                text = stringResource(R.string.pref_slideshow_scroll_speed),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            SliderChoice(
                startSlot = {},
                endSlot = {
                    Text(
                        if (scrollSpeed.value == 0) {
                            stringResource(R.string.pref_slideshow_scroll_speed_photo_time)
                        } else {
                            stringResource(R.string.pref_slideshow_pixels_per_second, scrollSpeed.value)
                        },
                    )
                },
                range = 0..1000,
                field = scrollSpeed,
                steps = 99,
            )
        }
    }
    SpinnerChoice(
        title = stringResource(R.string.pref_slideshow_playback_mode),
        entries = SlideshowPlaybackMode.entries.map { stringResource(it.stringRes) }.toTypedArray(),
        values = SlideshowPlaybackMode.entries.map { it.prefValue },
        field = Settings.slideshowPlaybackMode.asMutableState(),
    )
    SpinnerChoice(
        title = stringResource(R.string.pref_reader_page_transition),
        entries = (
            listOf(stringResource(R.string.pref_reader_transition_inherit)) +
                PageTransitionType.entries.map { stringResource(it.stringRes) }
            ).toTypedArray(),
        values = listOf(-1) + PageTransitionType.entries.map { it.prefValue },
        field = Settings.slideshowPageTransition.asMutableState(),
    )
    SpinnerChoice(
        title = stringResource(R.string.pref_decode_size),
        entries = (
            listOf(stringResource(R.string.pref_slideshow_use_general_setting)) +
                DecodeSizeType.entries.map { stringResource(it.stringRes) }
            ).toTypedArray(),
        values = listOf(-1) + DecodeSizeType.entries.map { it.prefValue },
        field = Settings.slideshowDecodeSizeOverride.asMutableState(),
    )
    SpinnerChoice(
        title = stringResource(R.string.pref_auto_rotate_mode),
        entries = (
            listOf(stringResource(R.string.pref_slideshow_use_general_setting)) +
                AutoRotateMode.entries.map { stringResource(it.stringRes) }
            ).toTypedArray(),
        values = listOf(-1) + AutoRotateMode.entries.map { it.prefValue },
        field = Settings.slideshowAutoRotateOverride.asMutableState(),
    )
    ScreenWidgetSetting(slideshow = true)
    SwitchChoice(
        title = stringResource(R.string.pref_slideshow_auto_scroll),
        field = autoScroll,
    )
    AnimatedVisibility(visible = autoScroll.value) {
        SwitchChoice(
            title = stringResource(R.string.pref_slideshow_relative_scroll_speed),
            field = Settings.slideshowRelativeScrollSpeed.asMutableState(),
        )
    }
    AnimatedVisibility(visible = !autoScroll.value) {
        SwitchChoice(
            title = stringResource(R.string.scale_type_fill_screen),
            field = Settings.slideshowFillScreen.asMutableState(),
        )
    }
    CustomBrightnessSetting(
        Settings.slideshowCustomBrightness.asMutableState(),
        Settings.slideshowCustomBrightnessValue.asMutableState(),
    )
    SwitchChoice(
        title = stringResource(R.string.pref_keep_screen_on),
        field = Settings.slideshowKeepScreenOn.asMutableState(),
    )
    SwitchChoice(
        title = stringResource(R.string.pref_show_page_number),
        field = Settings.slideshowShowPageNumber.asMutableState(),
    )
    SwitchChoice(
        title = stringResource(R.string.pref_dual_page_slideshow),
        field = Settings.slideshowDualPages.asMutableState(),
    )
}

@Composable
private fun ScreenWidgetSetting(slideshow: Boolean) = Column {
    val widgetPosition = (if (slideshow) Settings.slideshowScreenWidgetPosition else Settings.readerScreenWidgetPosition).asMutableState()
    SpinnerChoice(
        title = stringResource(R.string.pref_slideshow_screen_widget),
        entries = arrayOf(
            stringResource(R.string.pref_slideshow_off),
            stringResource(R.string.pref_slideshow_top_left),
            stringResource(R.string.pref_slideshow_top_right),
            stringResource(R.string.pref_slideshow_bottom_left),
            stringResource(R.string.pref_slideshow_bottom_right),
            stringResource(R.string.pref_slideshow_random),
        ),
        values = listOf(0, 1, 2, 3, 4, 5),
        field = widgetPosition,
        onSelected = {
            if (it in 1..5) {
                if (slideshow) {
                    Settings.lastSlideshowScreenWidgetPosition.value = it
                } else {
                    Settings.lastReaderScreenWidgetPosition.value = it
                }
            }
            widgetPosition.value = it
        },
    )
    AnimatedVisibility(visible = widgetPosition.value != 0) {
        val showClock = (if (slideshow) Settings.slideshowShowClock else Settings.readerShowClock).asMutableState()
        val useExifDate = (if (slideshow) Settings.slideshowUseExifDate else Settings.readerUseExifDate).asMutableState()
        val smallClock = (if (slideshow) Settings.slideshowSmallClock else Settings.readerSmallClock).asMutableState()
        val showImageInfo = (if (slideshow) Settings.slideshowShowImageInfo else Settings.readerShowImageInfo).asMutableState()
        val showColorSpace = (if (slideshow) Settings.slideshowShowColorSpace else Settings.readerShowColorSpace).asMutableState()
        val showExifInfo = (if (slideshow) Settings.slideshowShowExifInfo else Settings.readerShowExifInfo).asMutableState()
        val showLensModel = (if (slideshow) Settings.slideshowShowLensModel else Settings.readerShowLensModel).asMutableState()
        val useRawStrings = (if (slideshow) Settings.slideshowUseRawColorStrings else Settings.readerUseRawColorStrings).asMutableState()
        val showFileName = (if (slideshow) Settings.slideshowShowFileName else Settings.readerShowFileName).asMutableState()
        val autoAlign = (if (slideshow) Settings.slideshowWidgetAutoAlign else Settings.readerWidgetAutoAlign).asMutableState()
        ToggleMenuChoice(
            title = stringResource(R.string.pref_screen_widget_options),
            selectedValue = stringResource(
                when {
                    showClock.value && (showExifInfo.value || showImageInfo.value || showColorSpace.value || showFileName.value) -> R.string.pref_screen_widget_clock_and_exif
                    showClock.value -> R.string.pref_screen_widget_clock
                    showExifInfo.value || showImageInfo.value || showColorSpace.value || showFileName.value -> R.string.pref_screen_widget_exif
                    else -> R.string.pref_screen_widget_none
                },
            ),
            options = buildList {
                add(stringResource(R.string.pref_slideshow_show_clock) to showClock)
                if (showClock.value) {
                    add(stringResource(R.string.pref_slideshow_use_exif_date) to useExifDate)
                    add(stringResource(R.string.pref_screen_widget_small_clock) to smallClock)
                }
                add(stringResource(R.string.pref_slideshow_show_image_info) to showImageInfo)
                add(stringResource(R.string.pref_slideshow_show_color_space) to showColorSpace)
                if (showColorSpace.value) add(stringResource(R.string.pref_screen_widget_raw_strings) to useRawStrings)
                add(stringResource(R.string.pref_slideshow_show_exif_info) to showExifInfo)
                if (showExifInfo.value) add(stringResource(R.string.pref_slideshow_show_lens_model) to showLensModel)
                add(stringResource(R.string.pref_screen_widget_file_name) to showFileName)
                add(stringResource(R.string.pref_screen_widget_auto_align) to autoAlign)
            },
            onOptionChanged = { field, checked ->
                if (field !== autoAlign && field !== showClock && field !== useExifDate && field !== smallClock) {
                    // Preference-backed state may still contain the value before this click.
                    val infoFields = listOf(showImageInfo, showColorSpace, showExifInfo, showFileName)
                    autoAlign.value = checked || infoFields.any { option ->
                        if (option === field) checked else option.value
                    }
                }
            },
        )
    }
}
