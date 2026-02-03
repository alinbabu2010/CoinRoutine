package com.compose.coinroutine.core.data.network

import io.ktor.client.plugins.logging.Logger

actual val platformLogger: Logger = object : Logger {
    override fun log(message: String) {
        println("KtorHttpClient: $message")
    }
}