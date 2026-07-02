package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.toBangla
import com.example.ui.components.toBanglaCurrency
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.viewmodel.BusinessViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(viewModel: BusinessViewModel) {
    val stockSearchQuery by viewModel.stockSearchQuery.collectAsState()
    val filteredStockItems by viewModel.filteredStockItems.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Title Header
        Text(
            text = "কাঁচামাল বর্তমান স্টক",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 1. Live Search Bar
        OutlinedTextField(
            value = stockSearchQuery,
            onValueChange = { viewModel.stockSearchQuery.value = it },
            placeholder = { Text("পণ্যের নাম দিয়ে খুঁজুন (যেমন: আলু...)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = ForestGreenPrimary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestGreenPrimary,
                unfocusedBorderColor = ForestGreenPrimary.copy(alpha = 0.5f)
            )
        )

        // 2. Stock Items List
        if (filteredStockItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warehouse,
                        contentDescription = null,
                        tint = ForestGreenPrimary.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (stockSearchQuery.isBlank()) "স্টকে কোনো পণ্য নেই! ক্রয় তালিকা থেকে পণ্য যোগ করুন।" else "এই নামে কোনো পণ্য পাওয়া যায়নি!",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 32.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredStockItems) { stock ->
                    val isOutOfStock = stock.remainingQuantity <= 0.0

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Card Top Header: Product Name and Stock Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stock.productName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreenPrimary
                                )

                                // Responsive Badge
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isOutOfStock) ErrorRed.copy(alpha = 0.1f) else ForestGreenPrimary.copy(alpha = 0.1f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isOutOfStock) "স্টক শেষ!" else "${stock.remainingQuantity.toBangla()} কেজি অবশিষ্ট",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOutOfStock) ErrorRed else ForestGreenPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Divider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = ForestGreenPrimary.copy(alpha = 0.1f)
                            )

                            // Statistics Table representation
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatLabel("মোট ক্রয়")
                                    StatValue("${stock.purchasedQuantity.toBangla()} কেজি")
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    StatLabel("মোট বিক্রয়")
                                    StatValue("${stock.soldQuantity.toBangla()} কেজি")
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatLabel("গড় ক্রয় দর")
                                    StatValue(stock.averagePurchasePrice.toBanglaCurrency())
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    StatLabel("স্টকের মূল্য")
                                    StatValue(stock.currentStockValue.toBanglaCurrency())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        fontWeight = FontWeight.Medium
    )
}

@Composable
fun StatValue(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        color = ForestGreenPrimary,
        fontWeight = FontWeight.Bold
    )
}
