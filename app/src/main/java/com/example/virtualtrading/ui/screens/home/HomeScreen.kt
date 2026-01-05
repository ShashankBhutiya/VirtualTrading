package com.example.virtualtrading.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.virtualtrading.data.model.Stock
import com.example.virtualtrading.data.model.Transaction
import com.example.virtualtrading.data.model.TransactionType
import com.example.virtualtrading.ui.screens.market.StockItem

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel(), onNavigateToTrade: (String) -> Unit) {
    val uiState by viewModel.uiState.collectAsState()


    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Virtual Trading - Educational Use Only",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Portfolio Summary
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Total Portfolio Value", 
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
                Text(
                    text = "$${String.format("%.2f", uiState.totalValue)}",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        
        // Top Movers
        Text(
            text = "Top Movers",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        // Reusing StockItem might be tricky if we don't have click handler here.
        // We can just define a simplified view or pass no-op.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.topMovers.forEach { stock ->
               MinimalStockRow(stock, onClick = { onNavigateToTrade(stock.symbol) })
            }
        }

        
        Spacer(modifier = Modifier.height(24.dp))

        // Recent Transactions
         Text(
            text = "Recent Transactions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
         Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.recentTransactions.forEach { transaction ->
               TransactionRow(transaction)
            }
        }
    }
}

@Composable
fun MinimalStockRow(stock: Stock, onClick: () -> Unit) {
    val isPositive = stock.changePercent >= 0
    val changeColor = if (isPositive) Color(0xFF4CAF50) else Color(0xFFF44336)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(text = stock.symbol, fontWeight = FontWeight.Bold)
        Text(
            text = "${if (isPositive) "+" else ""}${stock.changePercent}%",
            color = changeColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TransactionRow(transaction: Transaction) {
    val isBuy = transaction.type == TransactionType.BUY
    val color = if (isBuy) Color(0xFF2196F3) else Color(0xFFFF9800)
    
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row {
            Text(
                text = if (isBuy) "BOUGHT" else "SOLD",
                color = color,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(60.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = transaction.symbol, fontWeight = FontWeight.Medium)
        }
        Text(text = "${transaction.quantity} @ $${transaction.price}")
    }
}
