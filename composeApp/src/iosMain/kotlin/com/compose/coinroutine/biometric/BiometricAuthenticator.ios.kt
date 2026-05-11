package com.compose.coinroutine.biometric

import androidx.compose.runtime.Composable

object IosPlatformContext : PlatformContext

@Composable
actual fun getPlatformContext(): PlatformContext {
    return IosPlatformContext
}

actual fun getBiometricAuthenticator(context: PlatformContext): BiometricAuthenticator {
    return IosBiometricAuthenticator()
}