package com.example.data.repository

import com.example.data.local.PurchaseDao
import com.example.data.local.SaleDao
import com.example.data.local.ExpenseDao
import com.example.data.model.Purchase
import com.example.data.model.Sale
import com.example.data.model.Expense
import com.example.data.model.StockItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class BusinessRepository(
    private val purchaseDao: PurchaseDao,
    private val saleDao: SaleDao,
    private val expenseDao: ExpenseDao
) {
    // Flows of raw tables
    val allPurchases: Flow<List<Purchase>> = purchaseDao.getAllPurchases()
    val allSales: Flow<List<Sale>> = saleDao.getAllSales()
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()

    // 1. Dynamic Stock Item calculation
    val stockItems: Flow<List<StockItem>> = combine(allPurchases, allSales) { purchases, sales ->
        val productNames = (purchases.map { it.productName.trim() } + sales.map { it.productName.trim() })
            .distinctBy { it.lowercase() }

        productNames.map { name ->
            val productPurchases = purchases.filter { it.productName.trim().equals(name, ignoreCase = true) }
            val productSales = sales.filter { it.productName.trim().equals(name, ignoreCase = true) }

            val totalPurchased = productPurchases.sumOf { it.quantity }
            val totalPurchaseCost = productPurchases.sumOf { it.totalPurchase }
            val avgPurchasePrice = if (totalPurchased > 0) totalPurchaseCost / totalPurchased else 0.0

            val totalSold = productSales.sumOf { it.quantitySold }
            val remaining = (totalPurchased - totalSold).coerceAtLeast(0.0)
            val stockValue = remaining * avgPurchasePrice

            StockItem(
                productName = name,
                purchasedQuantity = totalPurchased,
                soldQuantity = totalSold,
                remainingQuantity = remaining,
                averagePurchasePrice = avgPurchasePrice,
                currentStockValue = stockValue
            )
        }
    }

    // Helper to calculate average purchase price for a specific product
    suspend fun getAveragePurchasePrice(productName: String): Double {
        val purchases = allPurchases.first()
        val productPurchases = purchases.filter { it.productName.trim().equals(productName.trim(), ignoreCase = true) }
        val totalQty = productPurchases.sumOf { it.quantity }
        return if (totalQty > 0) {
            productPurchases.sumOf { it.totalPurchase } / totalQty
        } else {
            0.0
        }
    }

    // 2. Insert with Profit Auto-Calculation
    suspend fun insertPurchase(productName: String, quantity: Double, purchasePricePerKg: Double, date: Long) {
        val total = quantity * purchasePricePerKg
        val purchase = Purchase(
            productName = productName.trim(),
            quantity = quantity,
            purchasePricePerKg = purchasePricePerKg,
            totalPurchase = total,
            date = date
        )
        purchaseDao.insertPurchase(purchase)
    }

    suspend fun insertSale(productName: String, quantitySold: Double, sellingPricePerKg: Double, date: Long) {
        val avgPurchasePrice = getAveragePurchasePrice(productName)
        val totalSale = quantitySold * sellingPricePerKg
        val purchaseCost = quantitySold * avgPurchasePrice
        val profit = totalSale - purchaseCost

        val sale = Sale(
            productName = productName.trim(),
            quantitySold = quantitySold,
            sellingPricePerKg = sellingPricePerKg,
            totalSale = totalSale,
            profit = profit,
            date = date
        )
        saleDao.insertSale(sale)
    }

    suspend fun insertExpense(category: String, amount: Double, description: String, date: Long) {
        val expense = Expense(
            category = category,
            amount = amount,
            description = description.trim(),
            date = date
        )
        expenseDao.insertExpense(expense)
    }

    // 3. Deletions
    suspend fun deletePurchase(purchase: Purchase) = purchaseDao.deletePurchase(purchase)
    suspend fun deleteSale(sale: Sale) = saleDao.deleteSale(sale)
    suspend fun deleteExpense(expense: Expense) = expenseDao.deleteExpense(expense)

    // 4. Backup & Restore (JSON representation)
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    suspend fun exportDataToJson(): String {
        val purchases = allPurchases.first()
        val sales = allSales.first()
        val expenses = allExpenses.first()

        val map = mapOf(
            "purchases" to purchases,
            "sales" to sales,
            "expenses" to expenses
        )

        // Generate adapters for serializing
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            Any::class.java
        )
        // Since Any can be complex, we can serialize structured maps
        val purchaseAdapter = moshi.adapter<List<Purchase>>(Types.newParameterizedType(List::class.java, Purchase::class.java))
        val saleAdapter = moshi.adapter<List<Sale>>(Types.newParameterizedType(List::class.java, Sale::class.java))
        val expenseAdapter = moshi.adapter<List<Expense>>(Types.newParameterizedType(List::class.java, Expense::class.java))

        val exportMap = mapOf(
            "purchases" to purchaseAdapter.toJson(purchases),
            "sales" to saleAdapter.toJson(sales),
            "expenses" to expenseAdapter.toJson(expenses)
        )

        val mapAdapter = moshi.adapter<Map<String, String>>(Types.newParameterizedType(Map::class.java, String::class.java, String::class.java))
        return mapAdapter.toJson(exportMap)
    }

    suspend fun importDataFromJson(jsonString: String): Boolean {
        return try {
            val mapAdapter = moshi.adapter<Map<String, String>>(Types.newParameterizedType(Map::class.java, String::class.java, String::class.java))
            val importedMap = mapAdapter.fromJson(jsonString) ?: return false

            val purchaseJson = importedMap["purchases"]
            val saleJson = importedMap["sales"]
            val expenseJson = importedMap["expenses"]

            val purchaseAdapter = moshi.adapter<List<Purchase>>(Types.newParameterizedType(List::class.java, Purchase::class.java))
            val saleAdapter = moshi.adapter<List<Sale>>(Types.newParameterizedType(List::class.java, Sale::class.java))
            val expenseAdapter = moshi.adapter<List<Expense>>(Types.newParameterizedType(List::class.java, Expense::class.java))

            val importedPurchases = purchaseJson?.let { purchaseAdapter.fromJson(it) } ?: emptyList()
            val importedSales = saleJson?.let { saleAdapter.fromJson(it) } ?: emptyList()
            val importedExpenses = expenseJson?.let { expenseAdapter.fromJson(it) } ?: emptyList()

            // Destructive restore for perfect backup behavior
            purchaseDao.deleteAllPurchases()
            saleDao.deleteAllSales()
            expenseDao.deleteAllExpenses()

            importedPurchases.forEach { purchaseDao.insertPurchase(it.copy(id = 0)) }
            importedSales.forEach { saleDao.insertSale(it.copy(id = 0)) }
            importedExpenses.forEach { expenseDao.insertExpense(it.copy(id = 0)) }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
