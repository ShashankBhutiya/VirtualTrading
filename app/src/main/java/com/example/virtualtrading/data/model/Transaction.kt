package com.example.virtualtrading.data.model

import java.util.Date

data class Transaction(
    val id: String,
    val symbol: String,
    val type: TransactionType, // BUY or SELL
    val quantity: Int,
    val price: Double,
    val date:  Long = System.currentTimeMillis()
)

enum class TransactionType {
    BUY, SELL
}
