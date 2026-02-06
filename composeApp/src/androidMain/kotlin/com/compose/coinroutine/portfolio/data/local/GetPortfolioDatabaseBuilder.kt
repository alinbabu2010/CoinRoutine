package com.compose.coinroutine.portfolio.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getPortfolioDatabaseBuilder(context: Context): RoomDatabase.Builder<PortfolioDatabase> {
    val databaseFile = context.getDatabasePath("portfolio_database")
    return Room.databaseBuilder<PortfolioDatabase>(
        context = context,
        name = databaseFile.absolutePath
    )
}