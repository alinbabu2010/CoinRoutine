package com.compose.coinroutine.coins.domain.usecase

import com.compose.coinroutine.coins.data.mapper.toCoinPriceModel
import com.compose.coinroutine.coins.domain.model.CoinPriceModel
import com.compose.coinroutine.coins.domain.repository.CoinRepository
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.domain.Result.Companion.map

class GetCoinPriceHistoryUseCase(
    private val coinRepository: CoinRepository
) {

    suspend operator fun invoke(coinId: String): Result<List<CoinPriceModel>, DataError.Remote> {
        return coinRepository.getPriceHistory(coinId).map { dto ->
            dto.data.history.map { it.toCoinPriceModel() }
        }
    }

}