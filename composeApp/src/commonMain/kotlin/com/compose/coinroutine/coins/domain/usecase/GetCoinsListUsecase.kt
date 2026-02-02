package com.compose.coinroutine.coins.domain.usecase

import com.compose.coinroutine.coins.data.mapper.toCoinModel
import com.compose.coinroutine.coins.domain.model.CoinModel
import com.compose.coinroutine.coins.domain.repository.CoinRepository
import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import com.compose.coinroutine.core.domain.Result.Companion.map

class GetCoinsListUseCase(
    private val coinRepository: CoinRepository
) {

    suspend operator fun invoke(): Result<List<CoinModel>, DataError.Remote> {
        return coinRepository.getListOfCoins().map { dto ->
            dto.data.coins.map { it.toCoinModel() }
        }
    }

}