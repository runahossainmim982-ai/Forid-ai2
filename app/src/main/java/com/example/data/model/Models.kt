package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "purchases")
data class Purchase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productName: String,
    val quantity: Double, // in kg
    val purchasePricePerKg: Double,
    val totalPurchase: Double, // quantity * purchasePricePerKg
    val date: Long // timestamp (millis)
)

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productName: String,
    val quantitySold: Double, // in kg
    val sellingPricePerKg: Double,
    val totalSale: Double, // quantitySold * sellingPricePerKg
    val profit: Double, // totalSale - (quantitySold * averagePurchasePrice)
    val date: Long // timestamp (millis)
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // Transport, Labor, Market Fee, Others
    val amount: Double,
    val description: String = "",
    val date: Long // timestamp (millis)
)

// UI-only model to represent stock status
data class StockItem(
    val productName: String,
    val purchasedQuantity: Double,
    val soldQuantity: Double,
    val remainingQuantity: Double,
    val averagePurchasePrice: Double,
    val currentStockValue: Double
)
