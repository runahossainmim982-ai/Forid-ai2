package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Purchase
import com.example.data.model.Sale
import com.example.data.model.Expense
import com.example.data.model.StockItem
import com.example.data.repository.BusinessRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BusinessViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = BusinessRepository(db.purchaseDao(), db.saleDao(), db.expenseDao())

    private val sharedPrefs = application.getSharedPreferences("kachamal_prefs", Context.MODE_PRIVATE)

    // Raw database Flows
    val purchases: StateFlow<List<Purchase>> = repository.allPurchases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sales: StateFlow<List<Sale>> = repository.allSales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stockItems: StateFlow<List<StockItem>> = repository.stockItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Interactive Search
    val stockSearchQuery = MutableStateFlow("")

    val filteredStockItems: StateFlow<List<StockItem>> = combine(stockItems, stockSearchQuery) { items, query ->
        if (query.isBlank()) {
            items
        } else {
            items.filter { it.productName.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 4-Digit Security PIN
    private val _isPinSet = MutableStateFlow(sharedPrefs.contains("security_pin"))
    val isPinSet: StateFlow<Boolean> = _isPinSet.asStateFlow()

    private val _isUnlocked = MutableStateFlow(!sharedPrefs.contains("security_pin"))
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    fun setPin(pin: String) {
        if (pin.length == 4 && pin.all { it.isDigit() }) {
            sharedPrefs.edit().putString("security_pin", pin).apply()
            _isPinSet.value = true
            _isUnlocked.value = true
        }
    }

    fun verifyPin(pin: String): Boolean {
        val savedPin = sharedPrefs.getString("security_pin", "") ?: ""
        val success = savedPin == pin
        if (success) {
            _isUnlocked.value = true
        }
        return success
    }

    fun lockApp() {
        if (isPinSet.value) {
            _isUnlocked.value = false
        }
    }

    fun disablePin() {
        sharedPrefs.edit().remove("security_pin").apply()
        _isPinSet.value = false
        _isUnlocked.value = true
    }

    // Business actions
    fun addPurchase(productName: String, quantity: Double, purchasePricePerKg: Double, date: Long) {
        viewModelScope.launch {
            repository.insertPurchase(productName, quantity, purchasePricePerKg, date)
        }
    }

    fun addSale(productName: String, quantitySold: Double, sellingPricePerKg: Double, date: Long) {
        viewModelScope.launch {
            repository.insertSale(productName, quantitySold, sellingPricePerKg, date)
        }
    }

    fun addExpense(category: String, amount: Double, description: String, date: Long) {
        viewModelScope.launch {
            repository.insertExpense(category, amount, description, date)
        }
    }

    fun deletePurchase(purchase: Purchase) {
        viewModelScope.launch {
            repository.deletePurchase(purchase)
        }
    }

    fun deleteSale(sale: Sale) {
        viewModelScope.launch {
            repository.deleteSale(sale)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    // Backup JSON functionality
    fun exportBackup(onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportDataToJson()
            onComplete(json)
        }
    }

    fun importBackup(json: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.importDataFromJson(json)
            onResult(result)
        }
    }
}
