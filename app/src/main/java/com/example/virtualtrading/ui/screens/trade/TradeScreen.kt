package com.example.virtualtrading.ui.screens.trade

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TradeScreen(
    viewModel: TradeViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val stock by viewModel.stock.collectAsState()
    val orderType by viewModel.orderType.collectAsState()
    val quantity by viewModel.quantity.collectAsState()
    
    val currentStock = stock

    if (currentStock == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Trade ${currentStock.symbol}", style = MaterialTheme.typography.headlineMedium)
        Text(text = currentStock.name, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "$${currentStock.currentPrice}", 
            style = MaterialTheme.typography.displaySmall
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        TabRow(selectedTabIndex = orderType) {
            Tab(selected = orderType == 0, onClick = { viewModel.setOrderType(0) }, text = { Text("Buy") })
            Tab(selected = orderType == 1, onClick = { viewModel.setOrderType(1) }, text = { Text("Sell") })
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = quantity,
            onValueChange = { viewModel.setQuantity(it) },
            label = { Text("Quantity") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        val qtyInt = quantity.toIntOrNull() ?: 0
        val totalCost = qtyInt * currentStock.currentPrice
        
        Text(text = "Estimated Total: $${String.format("%.2f", totalCost)}")
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { 
                viewModel.executeOrder()
                onNavigateBack()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (orderType == 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
        ) {
            Text(text = if (orderType == 0) "BUY" else "SELL")
        }
    }
}
