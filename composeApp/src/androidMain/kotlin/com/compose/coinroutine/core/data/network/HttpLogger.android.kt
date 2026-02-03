package com.compose.coinroutine.core.data.network

import android.util.Log
import io.ktor.client.plugins.logging.Logger

actual val platformLogger: Logger = object : Logger {
    override fun log(message: String) {
        Log.i("KtorHttpClient", message)
    }
}
