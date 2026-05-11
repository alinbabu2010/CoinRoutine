package com.compose.coinroutine.biometric

import kotlinx.coroutines.suspendCancellableCoroutine
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class IosBiometricAuthenticator : BiometricAuthenticator {

    override suspend fun authenticate(): Boolean {
        return suspendCancellableCoroutine { continuation ->
            val context = LAContext()
            context.evaluatePolicy(
                LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                "Authenticate using biometrics"
            ) { success, error ->
                if (success) {
                    continuation.resume(true)
                } else {
                    val errorMessage = error?.localizedDescription ?: "Unknown error"
                    continuation.resumeWithException(
                        Exception("Authentication failed: $errorMessage")
                    )
                }
            }
        }
    }

}