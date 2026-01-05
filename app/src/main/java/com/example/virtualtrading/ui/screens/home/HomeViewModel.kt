package com.example.virtualtrading.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.virtualtrading.data.model.Stock
import com.example.virtualtrading.data.model.Transaction
import com.example.virtualtrading.data.repository.PortfolioRepository
import com.example.virtualtrading.data.repository.StockRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val totalValue: Double = 0.0,
    val topMovers: List<Stock> = emptyList(),
    val recentTransactions: List<Transaction> = emptyList()
)

class HomeViewModel : ViewModel() {
    val uiState: StateFlow<HomeUiState> = combine(
        PortfolioRepository.balance,
        PortfolioRepository.holdings,
        PortfolioRepository.transactions,
        StockRepository.getStocksFlow()
    ) { balance, holdings, transactions, stocks ->
        
        val totalHoldingsValue = holdings.map { (symbol, qty) ->
            val price = stocks.find { it.symbol == symbol }?.currentPrice ?: 0.0
            price * qty
        }.sum()
        
        val totalValue = balance + totalHoldingsValue
        
        val sortedStocks = stocks.sortedByDescending { kotlin.math.abs(it.changePercent) }.take(3)
        
        val sortedTransactions = transactions.sortedByDescending { it.date }.take(3)

        HomeUiState(
            totalValue = totalValue,
            topMovers = sortedStocks,
            recentTransactions = sortedTransactions
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
