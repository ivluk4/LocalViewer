package eu.kanade.tachiyomi.ui.reader.setting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import com.ehviewer.core.i18n.R
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.ui.icons.TablerIcons

/**
 * Dual-page landscape cover, same values as [Settings.landscapeCover].
 * Extra bottom-bar button in landscape single-page dual mode. Tap cycles Auto → On → Off.
 */
@Stable
enum class LandscapeCoverCycle(
    override val prefValue: Int,
    override val stringRes: Int,
) : PreferenceType {
    AUTO(Settings.LANDSCAPE_COVER_AUTO, R.string.pref_landscape_cover_auto),
    ON(Settings.LANDSCAPE_COVER_ON, R.string.pref_landscape_cover_on),
    OFF(Settings.LANDSCAPE_COVER_OFF, R.string.pref_landscape_cover_off),
    ;

    @Composable
    override fun icon(): ImageVector = when (this) {
        AUTO -> TablerIcons.AutoAwesome
        ON -> TablerIcons.CropLandscape
        OFF -> TablerIcons.FilterNone
    }

    companion object {
        fun fromPreference(preference: Int): LandscapeCoverCycle = entries.find { it.prefValue == preference } ?: OFF

        fun next(preference: Int): LandscapeCoverCycle {
            val index = entries.indexOfFirst { it.prefValue == preference }
            return entries[(index + 1) % entries.size]
        }
    }
}
