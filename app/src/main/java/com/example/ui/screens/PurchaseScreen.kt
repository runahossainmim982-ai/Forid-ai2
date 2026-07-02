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
fun PurchaseScreen(viewModel: BusinessViewModel) {
    val context = LocalContext.current
    val purchases by viewModel.purchases.collectAsState()
    val stockItems by viewModel.stockItems.collectAsState()

    var productName by remember { mutableStateOf("") }
    var quantityStr by remember { mutableStateOf("") }
    var pricePerKgStr by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showSuggestions by remember { mutableStateOf(false) }

    // Auto-calculate Total
    val quantity = quantityStr.toDoubleOrNull() ?: 0.0
    val pricePerKg = pricePerKgStr.toDoubleOrNull() ?: 0.0
    val totalPurchase = quantity * pricePerKg

    // Autocomplete list
    val productSuggestions = remember(stockItems, productName) {
        if (productName.isBlank()) emptyList()
        else stockItems.map { it.productName }
            .filter { it.contains(productName, ignoreCase = true) && !it.equals(productName, ignoreCase = true) }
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
        // Title Header
        Text(
            text = "কাঁচামাল ক্রয় এন্ট্রি",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 1. Purchase Form Card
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
                        label = { Text("পণ্যের নাম (যেমন: আলু, পেঁয়াজ)") },
                        leadingIcon = { Icon(Icons.Default.Inventory, contentDescription = null, tint = ForestGreenPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenPrimary,
                            focusedLabelColor = ForestGreenPrimary
                        )
                    )

                    // Autocomplete Suggestions dropdown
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

                // Row for Quantity and Price per kg
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = quantityStr,
                        onValueChange = { quantityStr = it },
                        label = { Text("পরিমাণ (কেজি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenPrimary,
                            focusedLabelColor = ForestGreenPrimary
                        )
                    )

                    OutlinedTextField(
                        value = pricePerKgStr,
                        onValueChange = { pricePerKgStr = it },
                        label = { Text("দর (প্রতি কেজি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenPrimary,
                            focusedLabelColor = ForestGreenPrimary
                        )
                    )
                }

                // 2. Auto-Calculated Total Purchase
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ForestGreenPrimary.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("মোট ক্রয় মূল্য:", fontWeight = FontWeight.SemiBold, color = ForestGreenPrimary)
                    Text(
                        text = totalPurchase.toBanglaCurrency(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ForestGreenPrimary
                    )
                }

                // Row for Date Picker and Save Button
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Date Button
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
                            if (quantity <= 0.0) {
                                Toast.makeText(context, "সঠিক পরিমাণ লিখুন!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (pricePerKg <= 0.0) {
                                Toast.makeText(context, "সঠিক ক্রয়মূল্য লিখুন!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            viewModel.addPurchase(productName, quantity, pricePerKg, selectedDate)
                            Toast.makeText(context, "ক্রয় সফলভাবে সংরক্ষণ করা হয়েছে!", Toast.LENGTH_SHORT).show()

                            // Reset form fields
                            productName = ""
                            quantityStr = ""
                            pricePerKgStr = ""
                            showSuggestions = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary),
                        modifier = Modifier.weight(0.9f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title of the recent list
        Text(
            text = "সাম্প্রতিক ক্রয় তালিকা",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 3. Purchase History List
        if (purchases.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = ForestGreenPrimary.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "কোনো ক্রয় পাওয়া যায়নি!",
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
                items(purchases) { purchase ->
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
                                    text = purchase.productName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ForestGreenPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "পরিমাণ: ${purchase.quantity.toBangla()} কেজি",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = "দর: ${purchase.purchasePricePerKg.toBanglaCurrency()}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "তারিখ: ${purchase.date.toBanglaDate()}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = purchase.totalPurchase.toBanglaCurrency(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = ForestGreenPrimary
                                )
                                IconButton(
                                    onClick = {
                                        viewModel.deletePurchase(purchase)
                                        Toast.makeText(context, "ক্রয় বাতিল করা হয়েছে!", Toast.LENGTH_SHORT).show()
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
