package com.compose.coinroutine.biometric

import androidx.compose.runtime.Composable

interface PlatformContext

@Composable
expect fun getPlatformContext(): PlatformContext

interface BiometricAuthenticator {
    suspend fun authenticate(): Boolean
}

expect fun getBiometricAuthenticator(context: PlatformContext): BiometricAuthenticator


enum class BiometricNotAvailable {
    BIOMETRIC_AUTHENTICATOR_NOT_AVAILABLE,
}