package eu.kanade.tachiyomi.ui.reader.setting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.reader.ContinuousVertical
import com.ehviewer.core.ui.icons.reader.Default
import com.ehviewer.core.ui.icons.reader.LeftToRight
import com.ehviewer.core.ui.icons.reader.RightToLeft
import com.ehviewer.core.ui.icons.reader.Vertical
import com.ehviewer.core.ui.icons.reader.Webtoon
import com.hippo.ehviewer.ui.icons.TablerIcons

@Stable
enum class ReadingModeType(
    override val prefValue: Int,
    override val stringRes: Int,
    private val rawIcon: ImageVector?,
) : PreferenceType {
    DEFAULT(0, R.string.label_default, EhIcons.Reader.Default),
    LEFT_TO_RIGHT(1, R.string.left_to_right_viewer, EhIcons.Reader.LeftToRight),
    RIGHT_TO_LEFT(2, R.string.right_to_left_viewer, EhIcons.Reader.RightToLeft),
    VERTICAL(3, R.string.vertical_viewer, EhIcons.Reader.Vertical),
    WEBTOON(4, R.string.webtoon_viewer, EhIcons.Reader.Webtoon),
    CONTINUOUS_VERTICAL(5, R.string.vertical_plus_viewer, EhIcons.Reader.ContinuousVertical),
    HORIZONTAL_STRIP(7, R.string.horizontal_strip_viewer, null),
    SLIDESHOW(6, R.string.slideshow_viewer, null),
    ;

    @Composable
    override fun icon(): ImageVector = rawIcon ?: when (this) {
        HORIZONTAL_STRIP -> TablerIcons.ViewCarousel
        SLIDESHOW -> TablerIcons.Slideshow
        else -> EhIcons.Reader.Default
    }

    companion object {
        @Stable
        fun isWebtoon(type: ReadingModeType) = when (type) {
            DEFAULT, LEFT_TO_RIGHT, RIGHT_TO_LEFT, VERTICAL, SLIDESHOW -> false
            WEBTOON, CONTINUOUS_VERTICAL, HORIZONTAL_STRIP -> true
        }

        fun isVertical(type: ReadingModeType) = when (type) {
            DEFAULT, LEFT_TO_RIGHT, RIGHT_TO_LEFT, HORIZONTAL_STRIP, SLIDESHOW -> false
            VERTICAL, WEBTOON, CONTINUOUS_VERTICAL -> true
        }

        val supportedModes = listOf(LEFT_TO_RIGHT, WEBTOON)

        /**
         * Only [LEFT_TO_RIGHT] and [WEBTOON] are exposed; legacy preferences map to them.
         */
        fun fromPdfPreference(preference: Int): ReadingModeType = fromPreference(preference)

        fun fromPreference(preference: Int): ReadingModeType = when (preference) {
            WEBTOON.prefValue, CONTINUOUS_VERTICAL.prefValue -> WEBTOON
            else -> LEFT_TO_RIGHT
        }
    }
}

@Stable
enum class ReadingModeQuickSwitch(
    val prefValue: Int,
    val stringRes: Int,
    val targetMode: ReadingModeType? = null,
) {
    MENU(0, R.string.quick_switch_menu),
    LAST_USE(1, R.string.quick_switch_last_use),
    DEFAULT(2, R.string.label_default, ReadingModeType.DEFAULT),
    LEFT_TO_RIGHT(3, R.string.left_to_right_viewer, ReadingModeType.LEFT_TO_RIGHT),
    RIGHT_TO_LEFT(4, R.string.right_to_left_viewer, ReadingModeType.RIGHT_TO_LEFT),
    VERTICAL(5, R.string.vertical_viewer, ReadingModeType.VERTICAL),
    WEBTOON(6, R.string.webtoon_viewer, ReadingModeType.WEBTOON),
    CONTINUOUS_VERTICAL(7, R.string.vertical_plus_viewer, ReadingModeType.CONTINUOUS_VERTICAL),
    HORIZONTAL_STRIP(8, R.string.horizontal_strip_viewer, ReadingModeType.HORIZONTAL_STRIP),
    SLIDESHOW(9, R.string.slideshow_viewer, ReadingModeType.SLIDESHOW),
    ;

    /**
     * Target reading mode when tapping the reader chrome reading-mode icon, or null when
     * the tap should open the reading-mode menu (always for [MENU], or for [LAST_USE]
     * when no previous mode has been recorded yet).
     */
    fun resolveTapTarget(
        current: ReadingModeType,
        previous: ReadingModeType?,
    ): ReadingModeType? {
        val validPrevious = previous?.takeIf { it != current }
        if (this == MENU) return null
        if (this == LAST_USE) return validPrevious
        val target = targetMode ?: return null
        return if (current == target) {
            validPrevious ?: if (target == ReadingModeType.WEBTOON) {
                ReadingModeType.LEFT_TO_RIGHT
            } else {
                ReadingModeType.WEBTOON
            }
        } else {
            target
        }
    }

    companion object {
        val supportedOptions = listOf(MENU, LEFT_TO_RIGHT, WEBTOON)

        fun fromPreference(preference: Int): ReadingModeQuickSwitch =
            supportedOptions.find { it.prefValue == preference } ?: MENU
    }
}
