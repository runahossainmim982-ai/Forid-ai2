package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.toBangla
import com.example.ui.components.toBanglaCurrency
import com.example.ui.components.toBanglaDate
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.viewmodel.BusinessViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(viewModel: BusinessViewModel) {
    val context = LocalContext.current
    val sales by viewModel.sales.collectAsState()
    val stockItems by viewModel.stockItems.collectAsState()

    var productName by remember { mutableStateOf("") }
    var quantitySoldStr by remember { mutableStateOf("") }
    var sellingPricePerKgStr by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showSuggestions by remember { mutableStateOf(false) }

    // Find stock details for selected product
    val matchedStock = remember(stockItems, productName) {
        stockItems.firstOrNull { it.productName.trim().equals(productName.trim(), ignoreCase = true) }
    }
    val remainingStock = matchedStock?.remainingQuantity ?: 0.0
    val avgPurchasePrice = matchedStock?.averagePurchasePrice ?: 0.0

    // Calculations
    val quantitySold = quantitySoldStr.toDoubleOrNull() ?: 0.0
    val sellingPricePerKg = sellingPricePerKgStr.toDoubleOrNull() ?: 0.0
    val totalSale = quantitySold * sellingPricePerKg
    
    // Profit calculation: Total Sale - Cost of goods sold (Qty Sold * Avg Purchase Price)
    val estimatedCost = quantitySold * avgPurchasePrice
    val estimatedProfit = totalSale - estimatedCost

    // Suggestions list (only suggest products with remaining stock)
    val productSuggestions = remember(stockItems, productName) {
        if (productName.isBlank()) emptyList()
        else stockItems
            .filter { it.remainingQuantity > 0 && it.productName.contains(productName, ignoreCase = true) && !it.productName.equals(productName, ignoreCase = true) }
            .map { it.productName }
            .take(3)
    }

    // Date Dialog
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth)
            selectedDate = cal.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "কাঁচামাল বিক্রয় এন্ট্রি",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 1. Sales Form Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Product Name Field
                Column {
                    OutlinedTextField(
                        value = productName,
                        onValueChange = {
                            productName = it
                            showSuggestions = true
                        },
                        label = { Text("পণ্যের নাম") },
                        leadingIcon = { Icon(Icons.Default.Sell, contentDescription = null, tint = ForestGreenPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenPrimary,
                            focusedLabelColor = ForestGreenPrimary
                        )
                    )

                    // Autocomplete suggestion dropdown
                    AnimatedVisibility(visible = showSuggestions && productSuggestions.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                productSuggestions.forEach { suggestion ->
                                    DropdownMenuItem(
                                        text = { Text(suggestion, fontWeight = FontWeight.Medium) },
                                        onClick = {
                                            productName = suggestion
                                            showSuggestions = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Real-time Remaining Stock & Cost Price indicator
                if (productName.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (remainingStock > 0) ForestGreenPrimary.copy(alpha = 0.05f) else ErrorRed.copy(alpha = 0.05f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "অবশিষ্ট স্টক: ${remainingStock.toBangla()} কেজি",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (remainingStock > 0) ForestGreenPrimary else ErrorRed
                        )
                        Text(
                            text = "গড় ক্রয় মূল্য: ${avgPurchasePrice.toBanglaCurrency()}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenPrimary
                        )
                    }
                }

                // Row for Quantity Sold and Selling Price
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = quantitySoldStr,
                        onValueChange = { quantitySoldStr = it },
                        label = { Text("বিক্রয়ের পরিমাণ (কেজি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenPrimary,
                            focusedLabelColor = ForestGreenPrimary
                        )
                    )

                    OutlinedTextField(
                        value = sellingPricePerKgStr,
                        onValueChange = { sellingPricePerKgStr = it },
                        label = { Text("বিক্রয় মূল্য (কেজি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenPrimary,
                            focusedLabelColor = ForestGreenPrimary
                        )
                    )
                }

                // Stock constraint warning
                if (quantitySold > remainingStock && productName.isNotBlank()) {
                    Text(
                        text = "⚠️ স্টকে পর্যাপ্ত পণ্য নেই! স্টক মাত্র ${remainingStock.toBangla()} কেজি।",
                        color = ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Real-time Total Sale and Profit Display
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Total Sales card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ForestGreenPrimary.copy(alpha = 0.08f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("মোট বিক্রয় মূল্য", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = ForestGreenPrimary)
                            Text(totalSale.toBanglaCurrency(), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
                        }
                    }

                    // Profit Card
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (estimatedProfit >= 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("লাভ (আনুমানিক)", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = if (estimatedProfit >= 0) ForestGreenPrimary else ErrorRed)
                            Text(estimatedProfit.toBanglaCurrency(), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (estimatedProfit >= 0) ForestGreenPrimary else ErrorRed)
                        }
                    }
                }

                // Row for Date Picker and Save Button
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Date button
                    OutlinedButton(
                        onClick = { datePickerDialog.show() },
                        modifier = Modifier.weight(1.1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreenPrimary)
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = selectedDate.toBanglaDate(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Save Button
                    Button(
                        onClick = {
                            if (productName.isBlank()) {
                                Toast.makeText(context, "পণ্যের নাম লিখুন!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (quantitySold <= 0.0) {
                                Toast.makeText(context, "বিক্রয়ের সঠিক পরিমাণ লিখুন!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (sellingPricePerKg <= 0.0) {
                                Toast.makeText(context, "সঠিক বিক্রয় মূল্য লিখুন!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (quantitySold > remainingStock) {
                                Toast.makeText(context, "স্টকের চেয়ে বেশি পরিমাণ বিক্রয় করা সম্ভব নয়!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            viewModel.addSale(productName, quantitySold, sellingPricePerKg, selectedDate)
                            Toast.makeText(context, "বিক্রয় সফলভাবে সংরক্ষণ করা হয়েছে!", Toast.LENGTH_SHORT).show()

                            // Reset form fields
                            productName = ""
                            quantitySoldStr = ""
                            sellingPricePerKgStr = ""
                            showSuggestions = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary),
                        modifier = Modifier.weight(0.9f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("বিক্রয় সম্পন্ন", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // History section
        Text(
            text = "সাম্প্রতিক বিক্রয় তালিকা",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // List of sales
        if (sales.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = ForestGreenPrimary.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "কোনো বিক্রয় পাওয়া যায়নি!",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(sales) { sale ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sale.productName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ForestGreenPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "পরিমাণ: ${sale.quantitySold.toBangla()} কেজি",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = "দর: ${sale.sellingPricePerKg.toBanglaCurrency()}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "তারিখ: ${sale.date.toBanglaDate()}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = "লাভ: ${sale.profit.toBanglaCurrency()}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (sale.profit >= 0) ForestGreenPrimary else ErrorRed
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sale.totalSale.toBanglaCurrency(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = ForestGreenPrimary
                                )
                                IconButton(
                                    onClick = {
                                        viewModel.deleteSale(sale)
                                        Toast.makeText(context, "বিক্রয় বাতিল করা হয়েছে!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
