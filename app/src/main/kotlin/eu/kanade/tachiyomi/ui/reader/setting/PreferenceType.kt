package eu.kanade.tachiyomi.ui.reader.setting

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

interface PreferenceType {
    val prefValue: Int

    @get:StringRes
    val stringRes: Int

    @Composable
    fun icon(): ImageVector
}
