package com.mochyy.mochymusic.ui.screens.setup

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SetupWizardContainer(
    isVisible: Boolean,
    onSetupCompleted: (String, Uri?) -> Unit,
    content: @Composable () -> Unit,
) {
    if (!isVisible) {
        content()
        return
    }
    Surface(Modifier.fillMaxSize().systemBarsPadding()) {
        SetupWizardScreen(onSetupCompleted)
    }
}
