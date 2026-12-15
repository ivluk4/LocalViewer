package com.hippo.ehviewer.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.util.LocalSnackBarFabPadding

@Composable
internal fun FolderBackFab(visible: Boolean, content: @Composable () -> Unit) {
    val bottom by animateDpAsState(LocalSnackBarFabPadding.current.value)
    val clearance = with(LocalDensity.current) { (bottom + 16.dp).roundToPx() }
    AnimatedVisibility(
        modifier = Modifier.padding(bottom = bottom),
        visible = visible,
        enter = slideInVertically { it + clearance },
        exit = slideOutVertically { it + clearance },
    ) {
        content()
    }
}
