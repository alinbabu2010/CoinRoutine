package com.compose.coinroutine.di

import androidx.room.RoomDatabase
import com.compose.coinroutine.portfolio.data.local.PortfolioDatabase
import com.compose.coinroutine.portfolio.data.local.getPortfolioDatabaseBuilder
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.android.Android
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule = module {

    single<HttpClientEngine> {
        Android.create()
    }

    singleOf(::getPortfolioDatabaseBuilder).bind<RoomDatabase.Builder<PortfolioDatabase>>()

}