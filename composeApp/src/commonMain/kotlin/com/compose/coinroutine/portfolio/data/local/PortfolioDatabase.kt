package com.compose.coinroutine.portfolio.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.compose.coinroutine.portfolio.data.local.dao.PortfolioDao
import com.compose.coinroutine.portfolio.data.local.dao.UserBalanceDao
import com.compose.coinroutine.portfolio.data.local.entites.PortfolioCoinEntity
import com.compose.coinroutine.portfolio.data.local.entites.UserBalanceEntity

@Database(entities = [PortfolioCoinEntity::class, UserBalanceEntity::class], version = 1)
abstract class PortfolioDatabase : RoomDatabase() {
    abstract fun portfolioDao(): PortfolioDao
    abstract fun userBalanceDao(): UserBalanceDao
}