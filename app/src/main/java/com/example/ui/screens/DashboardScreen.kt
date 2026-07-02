package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.toBanglaCurrency
import com.example.ui.theme.*
import com.example.ui.viewmodel.BusinessViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: BusinessViewModel,
    onNavigateTo: (String) -> Unit,
    onLockApp: () -> Unit
) {
    val purchases by viewModel.purchases.collectAsState()
    val sales by viewModel.sales.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val stockItems by viewModel.stockItems.collectAsState()
    val isPinSet by viewModel.isPinSet.collectAsState()

    // 1. Time-based dynamic greeting
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "শুভ সকাল" // Good Morning
            in 12..15 -> "শুভ দুপুর" // Good Afternoon
            in 16..18 -> "শুভ বিকেল" // Good Afternoon/Evening
            else -> "শুভ সন্ধ্যা" // Good Evening
        }
    }

    // Today's boundaries
    val startOfToday = remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.timeInMillis
    }

    // Calculations
    val todayPurchases = remember(purchases) {
        purchases.filter { it.date >= startOfToday }.sumOf { it.totalPurchase }
    }
    val todaySales = remember(sales) {
        sales.filter { it.date >= startOfToday }.sumOf { it.totalSale }
    }
    val todayExpenses = remember(expenses) {
        expenses.filter { it.date >= startOfToday }.sumOf { it.amount }
    }
    val todayGrossProfit = remember(sales) {
        sales.filter { it.date >= startOfToday }.sumOf { it.profit }
    }
    val todayNetProfit = todayGrossProfit - todayExpenses

    val totalAllTimeSales = remember(sales) { sales.sumOf { it.totalSale } }
    val totalAllTimePurchases = remember(purchases) { purchases.sumOf { it.totalPurchase } }
    val totalAllTimeExpenses = remember(expenses) { expenses.sumOf { it.amount } }
    val remainingCash = totalAllTimeSales - totalAllTimePurchases - totalAllTimeExpenses

    val currentStockValue = remember(stockItems) {
        stockItems.sumOf { it.currentStockValue }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "কাঁচামাল হিসাব ড্যাশবোর্ড",
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenPrimary
                    )
                },
                actions = {
                    if (isPinSet) {
                        IconButton(onClick = onLockApp) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock App",
                                tint = ForestGreenPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp)
        ) {
            // 2. Hero Greeting Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ForestGreenPrimary, EmeraldGreenSecondary)
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "$greeting, সবজি ব্যবসায়ী ভাই!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "আপনার ব্যবসার আজকের লাভ-ক্ষতির হিসাব নিচে দেখুন।",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = "Business",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Grid of key business metrics (6 metrics)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    MetricCard(
                        title = "আজকের ক্রয়",
                        amount = todayPurchases,
                        icon = Icons.Default.ShoppingCart,
                        iconColor = ForestGreenPrimary,
                        backgroundColor = ForestGreenPrimary.copy(alpha = 0.08f)
                    )
                }
                item {
                    MetricCard(
                        title = "আজকের বিক্রয়",
                        amount = todaySales,
                        icon = Icons.Default.MonetizationOn,
                        iconColor = Color(0xFFE65100),
                        backgroundColor = Color(0xFFFFECE0)
                    )
                }
                item {
                    MetricCard(
                        title = "আজকের খরচ",
                        amount = todayExpenses,
                        icon = Icons.Default.ReceiptLong,
                        iconColor = ErrorRed,
                        backgroundColor = ErrorRed.copy(alpha = 0.08f)
                    )
                }
                item {
                    MetricCard(
                        title = "আজকের নিট লাভ",
                        amount = todayNetProfit,
                        icon = Icons.Default.TrendingUp,
                        iconColor = if (todayNetProfit >= 0) ForestGreenPrimary else ErrorRed,
                        backgroundColor = if (todayNetProfit >= 0) ForestGreenPrimary.copy(alpha = 0.08f) else ErrorRed.copy(alpha = 0.08f),
                        isProfit = true
                    )
                }
                item {
                    MetricCard(
                        title = "অবশিষ্ট ক্যাশ",
                        amount = remainingCash,
                        icon = Icons.Default.AccountBalanceWallet,
                        iconColor = Color(0xFF00796B),
                        backgroundColor = Color(0xFFE0F2F1)
                    )
                }
                item {
                    MetricCard(
                        title = "স্টক মূল্য",
                        amount = currentStockValue,
                        icon = Icons.Default.Layers,
                        iconColor = Color(0xFFF57F17),
                        backgroundColor = Color(0xFFFFFDE7)
                    )
                }
            }

            // Quick navigation shortcuts for the bottom of the dashboard
            Text(
                "দ্রুত কাজ",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = ForestGreenPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionBtn(
                    label = "ক্রয় করুন",
                    icon = Icons.Default.Add,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTo("purchase") }
                )
                QuickActionBtn(
                    label = "বিক্রয় করুন",
                    icon = Icons.Default.TrendingUp,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTo("sales") }
                )
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    amount: Double,
    icon: ImageVector,
    iconColor: Color,
    backgroundColor: Color,
    isProfit: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(backgroundColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            val displayColor = if (isProfit) {
                if (amount >= 0) ForestGreenPrimary else ErrorRed
            } else {
                MaterialTheme.colorScheme.onBackground
            }

            Text(
                text = amount.toBanglaCurrency(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = displayColor
            )
        }
    }
}

@Composable
fun QuickActionBtn(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
