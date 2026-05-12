package com.compose.coinroutine.biometric

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import coinroutine.composeapp.generated.resources.Res
import coinroutine.composeapp.generated.resources.ic_face_id
import coinroutine.composeapp.generated.resources.ic_fingerprint
import com.compose.coinroutine.core.util.Platform
import com.compose.coinroutine.core.util.platform
import org.jetbrains.compose.resources.vectorResource

val BiometricIcon: ImageVector
    @Composable
    get() = when (platform) {
        Platform.Android -> vectorResource(Res.drawable.ic_fingerprint)
        Platform.IOS -> vectorResource(Res.drawable.ic_face_id)
    }