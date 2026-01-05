package com.example.virtualtrading.data.repository

import com.example.virtualtrading.data.model.Stock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

object StockRepository {
    private val stocks = listOf(
        Stock("AAPL", "Apple Inc.", 150.00, 1.50, 1.0),
        Stock("GOOGL", "Alphabet Inc.", 2800.00, -15.00, -0.5),
        Stock("TSLA", "Tesla, Inc.", 700.00, 20.00, 2.9),
        Stock("AMZN", "Amazon.com, Inc.", 3400.00, 10.00, 0.3),
        Stock("MSFT", "Microsoft Corporation", 290.00, 2.00, 0.7),
        Stock("BTC", "Bitcoin", 45000.00, -500.00, -1.1),
        Stock("ETH", "Ethereum", 3200.00, 100.00, 3.2),
        Stock("NVDA", "NVIDIA Corporation", 220.00, 5.00, 2.3),
        Stock("NFLX", "Netflix, Inc.", 500.00, -5.00, -1.0),
        Stock("META", "Meta Platforms, Inc.", 330.00, 3.00, 0.9)
    )

    fun getStocks(): List<Stock> {
        return stocks
    }

    // Simulate real-time updates
    fun getStocksFlow(): Flow<List<Stock>> = flow {
        while (true) {
            val updatedStocks = stocks.map { stock ->
                val change = (Random.nextDouble() - 0.5) * 2 // Random fluctuation
                val price = stock.currentPrice + change
                stock.copy(
                    currentPrice = String.format("%.2f", price).toDouble(),
                    changeAmount = String.format("%.2f", stock.changeAmount + change).toDouble(),
                    changePercent = String.format("%.2f", ((stock.changeAmount + change) / stock.currentPrice) * 100).toDouble()
                )
            }
            emit(updatedStocks)
            delay(2000) // Update every 2 seconds
        }
    }
}
