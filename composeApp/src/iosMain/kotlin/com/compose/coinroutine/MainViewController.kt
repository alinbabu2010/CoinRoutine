package com.compose.coinroutine

import androidx.compose.ui.window.ComposeUIViewController
import com.compose.coinroutine.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    },
    content = {
        App()
    }
)