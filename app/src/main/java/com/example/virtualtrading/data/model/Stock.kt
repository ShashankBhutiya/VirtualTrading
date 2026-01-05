package com.example.virtualtrading.data.model

data class Stock(
    val symbol: String,
    val name: String,
    val currentPrice: Double,
    val changeAmount: Double,
    val changePercent: Double
)
