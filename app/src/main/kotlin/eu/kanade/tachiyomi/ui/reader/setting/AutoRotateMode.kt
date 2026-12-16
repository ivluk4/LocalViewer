package eu.kanade.tachiyomi.ui.reader.setting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import com.ehviewer.core.i18n.R
import com.hippo.ehviewer.ui.icons.TablerIcons

/**
 * Fit-rotate when image orientation ≠ screen: off / 90° CW / 90° CCW.
 */
@Stable
enum class AutoRotateMode(
    override val prefValue: Int,
    override val stringRes: Int,
) : PreferenceType {
    OFF(0, R.string.pref_auto_rotate_off),
    CW(1, R.string.pref_auto_rotate_cw),
    CCW(2, R.string.pref_auto_rotate_ccw),
    ;

    @Composable
    override fun icon(): ImageVector = when (this) {
        OFF -> TablerIcons.ScreenRotation
        CW -> TablerIcons.RotateRight
        CCW -> TablerIcons.RotateLeft
    }

    val enabled: Boolean get() = this != OFF
    val clockwise: Boolean get() = this == CW

    companion object {
        fun fromPreference(preference: Int): AutoRotateMode = entries.find { it.prefValue == preference } ?: CW
    }
}
