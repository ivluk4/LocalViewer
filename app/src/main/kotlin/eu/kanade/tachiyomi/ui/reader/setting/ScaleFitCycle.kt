package eu.kanade.tachiyomi.ui.reader.setting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import com.ehviewer.core.i18n.R
import com.hippo.ehviewer.ui.icons.TablerIcons

/**
 * Bottom-chrome toggle between fit screen and fill screen.
 * Other scale types remain available in settings.
 */
@Stable
enum class ScaleFitCycle(
    override val prefValue: Int,
    override val stringRes: Int,
) : PreferenceType {
    FIT_SCREEN(1, R.string.scale_type_fit_screen),
    FILL_SCREEN(7, R.string.scale_type_fill_screen),
    ;

    @Composable
    override fun icon(): ImageVector = TablerIcons.FitScreen

    companion object {
        fun fromPreference(preference: Int): ScaleFitCycle = entries.find { it.prefValue == preference } ?: FIT_SCREEN

        fun next(preference: Int): ScaleFitCycle = if (preference == FIT_SCREEN.prefValue) FILL_SCREEN else FIT_SCREEN
    }
}
