package com.compose.coinroutine.di

import androidx.room.RoomDatabase
import com.compose.coinroutine.coins.data.repository.CoinRemoteDataRepository
import com.compose.coinroutine.coins.domain.repository.CoinRepository
import com.compose.coinroutine.coins.domain.usecase.GetCoinDetailUseCase
import com.compose.coinroutine.coins.domain.usecase.GetCoinPriceHistoryUseCase
import com.compose.coinroutine.coins.domain.usecase.GetCoinsListUseCase
import com.compose.coinroutine.coins.presentation.CoinsListViewModel
import com.compose.coinroutine.core.data.network.HttpClientFactory
import com.compose.coinroutine.portfolio.data.local.PortfolioDatabase
import com.compose.coinroutine.portfolio.data.local.getPortfolioDatabase
import com.compose.coinroutine.portfolio.data.repository.PortfolioRepositoryImpl
import com.compose.coinroutine.portfolio.domain.repository.PortfolioRepository
import com.compose.coinroutine.portfolio.presentation.PortfolioViewModel
import com.compose.coinroutine.trade.domain.BuyCoinUseCase
import com.compose.coinroutine.trade.domain.SellCoinUseCase
import com.compose.coinroutine.trade.presentation.buy.BuyViewModel
import com.compose.coinroutine.trade.presentation.sell.SellViewModel
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel

import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.module

fun initKoin(config: KoinAppDeclaration? = null) = startKoin {
    config?.invoke(this)
    modules(sharedModule, platformModule)
}

expect val platformModule: Module

val sharedModule = module {

    single<HttpClient> { HttpClientFactory.create(get()) }

    single {
        getPortfolioDatabase(get<RoomDatabase.Builder<PortfolioDatabase>>())
    }

    viewModel { CoinsListViewModel(get(), get()) }
    singleOf(::GetCoinsListUseCase)
    singleOf(::GetCoinDetailUseCase)
    singleOf(::GetCoinPriceHistoryUseCase)
    singleOf(::CoinRemoteDataRepository).bind<CoinRepository>()

    single { get<PortfolioDatabase>().portfolioDao() }
    single { get<PortfolioDatabase>().userBalanceDao() }
    viewModel { PortfolioViewModel(get()) }
    singleOf(::PortfolioRepositoryImpl).bind<PortfolioRepository>()

    singleOf(::BuyCoinUseCase)
    singleOf(::SellCoinUseCase)
    viewModel { (coinId: String) -> BuyViewModel(get(), get(), get(), coinId) }
    viewModel { (coinId: String) -> SellViewModel(get(), get(), get(), coinId) }

}