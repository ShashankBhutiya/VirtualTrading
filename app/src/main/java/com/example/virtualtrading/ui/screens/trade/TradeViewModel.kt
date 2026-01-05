package com.example.virtualtrading.ui.screens.trade

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.virtualtrading.data.model.Stock
import com.example.virtualtrading.data.repository.PortfolioRepository
import com.example.virtualtrading.data.repository.StockRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TradeViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val symbol: String = checkNotNull(savedStateHandle["symbol"])
    
    private val _stock = MutableStateFlow<Stock?>(null)
    val stock: StateFlow<Stock?> = _stock.asStateFlow()
    
    // 0 = Buy, 1 = Sell
    private val _orderType = MutableStateFlow(0) 
    val orderType: StateFlow<Int> = _orderType.asStateFlow()

    private val _quantity = MutableStateFlow("1")
    val quantity: StateFlow<String> = _quantity.asStateFlow()

    init {
        // Find the stock from repository
        viewModelScope.launch {
            StockRepository.getStocksFlow().collect { stocks ->
                _stock.value = stocks.find { it.symbol == symbol }
            }
        }
    }
    
    fun setOrderType(type: Int) {
        _orderType.value = type
    }
    
    fun setQuantity(qty: String) {
        if (qty.all { it.isDigit() }) {
            _quantity.value = qty
        }
    }
    
    fun executeOrder() {
        val currentStock = _stock.value ?: return
        val qty = _quantity.value.toIntOrNull() ?: return
        
        if (qty > 0) {
            if (_orderType.value == 0) {
                PortfolioRepository.buyStock(currentStock.symbol, qty, currentStock.currentPrice)
            } else {
                PortfolioRepository.sellStock(currentStock.symbol, qty, currentStock.currentPrice)
            }
        }
    }
}
