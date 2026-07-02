package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.viewmodel.BusinessViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: BusinessViewModel = viewModel()
                val isUnlocked by viewModel.isUnlocked.collectAsState()

                if (!isUnlocked) {
                    PinLockScreen(viewModel = viewModel) {
                        // Success unlock callback triggers state updates reactively
                    }
                } else {
                    var currentTab by remember { mutableStateOf("dashboard") }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp
                            ) {
                                NavigationBarItem(
                                    selected = currentTab == "dashboard",
                                    onClick = { currentTab = "dashboard" },
                                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard", modifier = Modifier.size(22.dp)) },
                                    label = { Text("ড্যাশবোর্ড", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = ForestGreenPrimary,
                                        indicatorColor = ForestGreenPrimary,
                                        unselectedIconColor = ForestGreenPrimary.copy(alpha = 0.6f),
                                        unselectedTextColor = ForestGreenPrimary.copy(alpha = 0.6f)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentTab == "purchase",
                                    onClick = { currentTab = "purchase" },
                                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Purchase", modifier = Modifier.size(22.dp)) },
                                    label = { Text("ক্রয়", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = ForestGreenPrimary,
                                        indicatorColor = ForestGreenPrimary,
                                        unselectedIconColor = ForestGreenPrimary.copy(alpha = 0.6f),
                                        unselectedTextColor = ForestGreenPrimary.copy(alpha = 0.6f)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentTab == "sales",
                                    onClick = { currentTab = "sales" },
                                    icon = { Icon(Icons.Default.MonetizationOn, contentDescription = "Sales", modifier = Modifier.size(22.dp)) },
                                    label = { Text("বিক্রয়", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = ForestGreenPrimary,
                                        indicatorColor = ForestGreenPrimary,
                                        unselectedIconColor = ForestGreenPrimary.copy(alpha = 0.6f),
                                        unselectedTextColor = ForestGreenPrimary.copy(alpha = 0.6f)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentTab == "expense",
                                    onClick = { currentTab = "expense" },
                                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Expense", modifier = Modifier.size(22.dp)) },
                                    label = { Text("খরচ", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = ForestGreenPrimary,
                                        indicatorColor = ForestGreenPrimary,
                                        unselectedIconColor = ForestGreenPrimary.copy(alpha = 0.6f),
                                        unselectedTextColor = ForestGreenPrimary.copy(alpha = 0.6f)
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentTab == "stock_reports",
                                    onClick = { currentTab = "stock_reports" },
                                    icon = { Icon(Icons.Default.Warehouse, contentDescription = "Stock & Reports", modifier = Modifier.size(22.dp)) },
                                    label = { Text("স্টক ও রিপোর্ট", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = ForestGreenPrimary,
                                        indicatorColor = ForestGreenPrimary,
                                        unselectedIconColor = ForestGreenPrimary.copy(alpha = 0.6f),
                                        unselectedTextColor = ForestGreenPrimary.copy(alpha = 0.6f)
                                    )
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                                "dashboard" -> DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateTo = { currentTab = it },
                                    onLockApp = { viewModel.lockApp() }
                                )
                                "purchase" -> PurchaseScreen(viewModel = viewModel)
                                "sales" -> SalesScreen(viewModel = viewModel)
                                "expense" -> ExpenseScreen(viewModel = viewModel)
                                "stock_reports" -> StockReportsTabContainer(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
