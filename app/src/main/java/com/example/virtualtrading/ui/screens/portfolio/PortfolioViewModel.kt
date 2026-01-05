package com.example.virtualtrading.ui.screens.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.virtualtrading.data.model.Stock
import com.example.virtualtrading.data.repository.PortfolioRepository
import com.example.virtualtrading.data.repository.StockRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class PortfolioUiState(
    val balance: Double = 0.0,
    val holdings: List<HoldingItem> = emptyList(),
    val totalValue: Double = 0.0,
    val totalGainLoss: Double = 0.0
)

data class HoldingItem(
    val symbol: String,
    val name: String,
    val quantity: Int,
    val currentPrice: Double,
    val value: Double,
    val gainLoss: Double // Simplified for now (since we don't track avg cost in this simple repo, maybe add later if requested)
)

class PortfolioViewModel : ViewModel() {
    
    val uiState: StateFlow<PortfolioUiState> = combine(
        PortfolioRepository.balance,
        PortfolioRepository.holdings,
        StockRepository.getStocksFlow()
    ) { balance, holdings, stocks ->
        val holdingItems = holdings.map { (symbol, quantity) ->
            val stock = stocks.find { it.symbol == symbol }
            val currentPrice = stock?.currentPrice ?: 0.0
            val value = currentPrice * quantity
            // To calculate true Gain/Loss, we'd need Average Buy Price.
            // For now, let's assume valid data exists or just show current value.
            // Improve: Fetch avg cost from transactions? Too complex for right now.
            // Let's just return what we have.
            HoldingItem(
                symbol = symbol,
                name = stock?.name ?: symbol,
                quantity = quantity,
                currentPrice = currentPrice,
                value = value,
                gainLoss = 0.0 // Placeholder
            )
        }
        
        val totalHoldingsValue = holdingItems.sumOf { it.value }
        val totalValue = balance + totalHoldingsValue

        PortfolioUiState(
            balance = balance,
            holdings = holdingItems,
            totalValue = totalValue,
            totalGainLoss = 0.0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PortfolioUiState())
}
