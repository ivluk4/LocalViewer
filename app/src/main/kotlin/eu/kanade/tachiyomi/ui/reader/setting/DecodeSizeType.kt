package eu.kanade.tachiyomi.ui.reader.setting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import com.ehviewer.core.i18n.R
import com.hippo.ehviewer.ui.icons.TablerIcons

/**
 * Coil decode target relative to the shorter screen edge.
 * [scale] null = full file resolution ([coil3.size.Size.ORIGINAL]).
 */
@Stable
enum class DecodeSizeType(
    override val prefValue: Int,
    override val stringRes: Int,
    /** Multiplier of min(widthPixels, heightPixels); null = original. */
    val scale: Float?,
) : PreferenceType {
    SCALE_1_5(0, R.string.pref_decode_size_1_5x, 1.5f),
    SCALE_2(1, R.string.pref_decode_size_2x, 2f),
    SCALE_2_5(2, R.string.pref_decode_size_2_5x, 2.5f),
    SCALE_3(3, R.string.pref_decode_size_3x, 3f),
    ORIGIN(4, R.string.pref_decode_size_origin, null),
    ;

    @Composable
    override fun icon(): ImageVector = when (this) {
        SCALE_1_5 -> TablerIcons.PhotoSizeSelectSmall
        SCALE_2, SCALE_2_5 -> TablerIcons.PhotoSizeSelectLarge
        SCALE_3, ORIGIN -> TablerIcons.HighQuality
    }

    val isOriginal: Boolean get() = scale == null

    companion object {
        fun fromPreference(preference: Int): DecodeSizeType = entries.find { it.prefValue == preference } ?: SCALE_1_5
    }
}
