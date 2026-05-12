package com.compose.coinroutine.core.util

sealed class Platform {
    data object Android : Platform()
    data object IOS : Platform()
}

expect val platform: Platform