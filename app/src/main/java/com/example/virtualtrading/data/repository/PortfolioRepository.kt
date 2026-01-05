package com.example.virtualtrading.data.repository

import com.example.virtualtrading.data.model.Transaction
import com.example.virtualtrading.data.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PortfolioRepository {
    private val _balance = MutableStateFlow(100000.00) // Initial Virtual Money
    val balance: StateFlow<Double> = _balance.asStateFlow()

    private val _holdings = MutableStateFlow<Map<String, Int>>(mapOf(
        "AAPL" to 10,
        "TSLA" to 5
    ))
    val holdings: StateFlow<Map<String, Int>> = _holdings.asStateFlow()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    fun buyStock(symbol: String, quantity: Int, price: Double) {
        val cost = quantity * price
        if (_balance.value >= cost) {
            _balance.value -= cost
            val currentQty = _holdings.value[symbol] ?: 0
            _holdings.value = _holdings.value.toMutableMap().apply {
                put(symbol, currentQty + quantity)
            }
            addTransaction(symbol, TransactionType.BUY, quantity, price)
        } else {
            // Insufficient funds
        }
    }

    fun sellStock(symbol: String, quantity: Int, price: Double) {
        val currentQty = _holdings.value[symbol] ?: 0
        if (currentQty >= quantity) {
            val revenue = quantity * price
            _balance.value += revenue
            val newQty = currentQty - quantity
            _holdings.value = _holdings.value.toMutableMap().apply {
                if (newQty > 0) put(symbol, newQty) else remove(symbol)
            }
            addTransaction(symbol, TransactionType.SELL, quantity, price)
        } else {
            // Insufficient holdings
        }
    }

    private fun addTransaction(symbol: String, type: TransactionType, quantity: Int, price: Double) {
        val transaction = Transaction(
            id = java.util.UUID.randomUUID().toString(),
            symbol = symbol,
            type = type,
            quantity = quantity,
            price = price
        )
        _transactions.value = _transactions.value + transaction
    }
}
