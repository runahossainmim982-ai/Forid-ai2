package com.example.ui.screens

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.ui.components.toBangla
import com.example.ui.components.toBanglaCurrency
import com.example.ui.components.toBanglaDate
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.viewmodel.BusinessViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(viewModel: BusinessViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val purchases by viewModel.purchases.collectAsState()
    val sales by viewModel.sales.collectAsState()
    val expenses by viewModel.expenses.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Daily, 1: Weekly, 2: Monthly
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }

    var showPinDialog by remember { mutableStateOf(false) }
    var pinInputValue by remember { mutableStateOf("") }
    var pinDialogMode by remember { mutableStateOf("enable") } // "enable" or "disable"

    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreJsonText by remember { mutableStateOf("") }

    val isPinSet by viewModel.isPinSet.collectAsState()

    // 1. Calculate boundaries based on selected tab and selected date
    val calendar = Calendar.getInstance()
    
    val (startDate, endDate, periodLabel) = remember(selectedTabIndex, selectedDate, purchases, sales, expenses) {
        calendar.timeInMillis = selectedDate
        
        when (selectedTabIndex) {
            0 -> { // Daily
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val start = calendar.timeInMillis
                
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.set(Calendar.MILLISECOND, 999)
                val end = calendar.timeInMillis
                
                Triple(start, end, selectedDate.toBanglaDate())
            }
            1 -> { // Weekly (Last 7 Days)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.set(Calendar.MILLISECOND, 999)
                val end = calendar.timeInMillis
                
                calendar.add(Calendar.DAY_OF_YEAR, -6)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val start = calendar.timeInMillis
                
                Triple(start, end, "${start.toBanglaDate()} থেকে ${end.toBanglaDate()}")
            }
            else -> { // Monthly (Last 30 Days)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.set(Calendar.MILLISECOND, 999)
                val end = calendar.timeInMillis
                
                calendar.add(Calendar.DAY_OF_YEAR, -29)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val start = calendar.timeInMillis
                
                Triple(start, end, "${start.toBanglaDate()} থেকে ${end.toBanglaDate()}")
            }
        }
    }

    // 2. Compute financial stats
    val periodPurchases = remember(purchases, startDate, endDate) {
        purchases.filter { it.date in startDate..endDate }.sumOf { it.totalPurchase }
    }
    val periodSales = remember(sales, startDate, endDate) {
        sales.filter { it.date in startDate..endDate }.sumOf { it.totalSale }
    }
    val periodExpenses = remember(expenses, startDate, endDate) {
        expenses.filter { it.date in startDate..endDate }.sumOf { it.amount }
    }
    val periodGrossProfit = remember(sales, startDate, endDate) {
        sales.filter { it.date in startDate..endDate }.sumOf { it.profit }
    }
    val periodNetProfit = periodGrossProfit - periodExpenses

    // Date Dialog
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

    // Export PDF Report Utility
    fun generateAndSharePdf() {
        try {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
            val page = pdfDoc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint()
            paint.isAntiAlias = true

            // Draw Header Banner
            paint.color = AndroidColor.parseColor("#2E7D32") // Forest Green
            canvas.drawRect(0f, 0f, 595f, 120f, paint)

            paint.color = AndroidColor.WHITE
            paint.textSize = 24f
            paint.isFakeBoldText = true
            canvas.drawText("KachaMal Hisab - Business Report", 40f, 50f, paint)

            paint.textSize = 14f
            paint.isFakeBoldText = false
            canvas.drawText("কাঁচামাল হিসাব - ব্যবসায়িক রিপোর্ট", 40f, 80f, paint)
            canvas.drawText("Generated: " + SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()), 400f, 80f, paint)

            // Content fields
            paint.color = AndroidColor.BLACK
            paint.textSize = 16f
            paint.isFakeBoldText = true
            canvas.drawText("Report Period: $periodLabel", 40f, 170f, paint)

            // Divider Line
            paint.color = AndroidColor.LTGRAY
            canvas.drawLine(40f, 190f, 555f, 190f, paint)

            // Financial Summary Tables
            paint.color = AndroidColor.DKGRAY
            paint.textSize = 14f
            paint.isFakeBoldText = false

            canvas.drawText("Category (বিবরণ)", 50f, 230f, paint)
            canvas.drawText("Amount (টাকা)", 420f, 230f, paint)
            canvas.drawLine(40f, 245f, 555f, 245f, paint)

            val rows = listOf(
                "Total Purchase (মোট ক্রয়)" to periodPurchases,
                "Total Sales (মোট বিক্রয়)" to periodSales,
                "Total Expenses (মোট খরচ)" to periodExpenses,
                "Net Profit (নিট লাভ)" to periodNetProfit
            )

            var currentY = 280f
            rows.forEachIndexed { index, pair ->
                if (index == 3) {
                    // Highlight net profit row
                    paint.color = if (pair.second >= 0) AndroidColor.parseColor("#2E7D32") else AndroidColor.RED
                    paint.isFakeBoldText = true
                    canvas.drawRect(40f, currentY - 20f, 555f, currentY + 10f, paint)
                    paint.color = AndroidColor.WHITE
                } else {
                    paint.color = AndroidColor.BLACK
                    paint.isFakeBoldText = false
                }

                canvas.drawText(pair.first, 50f, currentY, paint)
                canvas.drawText("TK " + String.format(Locale.US, "%.2f", pair.second), 420f, currentY, paint)
                currentY += 40f
            }

            // Footer
            paint.color = AndroidColor.GRAY
            paint.textSize = 11f
            paint.isFakeBoldText = false
            canvas.drawText("Offline Application - Local Ledger Security Data", 180f, 780f, paint)

            pdfDoc.finishPage(page)

            val file = File(context.cacheDir, "KachaMal_Hisab_Report.pdf")
            val outputStream = FileOutputStream(file)
            pdfDoc.writeTo(outputStream)
            outputStream.close()
            pdfDoc.close()

            // Trigger Share Sheet
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "পিডিএফ রিপোর্ট শেয়ার করুন"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "পিডিএফ তৈরি করতে সমস্যা হয়েছে!", Toast.LENGTH_SHORT).show()
        }
    }

    // Export CSV Excel Report Utility
    fun generateAndShareCsv() {
        try {
            val csvContent = buildString {
                append("KachaMal Hisab Business Report\n")
                append("Report Period,${periodLabel}\n")
                append("Export Timestamp,${Date()}\n\n")
                append("Summary,Amount (TK)\n")
                append("Total Purchases,${String.format(Locale.US, "%.2f", periodPurchases)}\n")
                append("Total Sales,${String.format(Locale.US, "%.2f", periodSales)}\n")
                append("Total Expenses,${String.format(Locale.US, "%.2f", periodExpenses)}\n")
                append("Net Profit,${String.format(Locale.US, "%.2f", periodNetProfit)}\n")
            }

            val file = File(context.cacheDir, "KachaMal_Hisab_Excel_Report.csv")
            val outputStream = FileOutputStream(file)
            outputStream.write(csvContent.toByteArray())
            outputStream.close()

            // Share File
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "এক্সেল (সিএসভি) রিপোর্ট শেয়ার করুন"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "এক্সেল ফাইল তৈরি করতে সমস্যা হয়েছে!", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Title
        Text(
            text = "রিপোর্ট ও ডাটা ব্যাকআপ",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 1. Report Period Tab Rows
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestGreenPrimary.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabs = listOf("দৈনিক হিসাব", "সাপ্তাহিক হিসাব", "মাসিক হিসাব")
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTabIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) ForestGreenPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedTabIndex = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else ForestGreenPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Date Selection Row for Reports
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("রিপোর্টের সময়সীমা:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Text(periodLabel, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
                }
                IconButton(onClick = { datePickerDialog.show() }) {
                    Icon(Icons.Default.DateRange, contentDescription = "Select Date", tint = ForestGreenPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Report Summary Display Cards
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
                Text("আর্থিক সারসংক্ষেপ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ForestGreenPrimary)

                SummaryFieldRow(
                    label = "মোট ক্রয় মূল্য",
                    amount = periodPurchases,
                    icon = Icons.Default.ShoppingCart,
                    iconTint = ForestGreenPrimary
                )

                SummaryFieldRow(
                    label = "মোট বিক্রয় মূল্য",
                    amount = periodSales,
                    icon = Icons.Default.MonetizationOn,
                    iconTint = Color(0xFFE65100)
                )

                SummaryFieldRow(
                    label = "মোট ব্যবসায়িক খরচ",
                    amount = periodExpenses,
                    icon = Icons.Default.ReceiptLong,
                    iconTint = ErrorRed
                )

                Divider(color = ForestGreenPrimary.copy(alpha = 0.1f))

                // Net Profit Highlight row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (periodNetProfit >= 0) ForestGreenPrimary.copy(alpha = 0.08f) else ErrorRed.copy(alpha = 0.08f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (periodNetProfit >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = if (periodNetProfit >= 0) ForestGreenPrimary else ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "নিট লাভ/ক্ষতি:",
                            fontWeight = FontWeight.Bold,
                            color = if (periodNetProfit >= 0) ForestGreenPrimary else ErrorRed
                        )
                    }

                    Text(
                        text = periodNetProfit.toBanglaCurrency(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (periodNetProfit >= 0) ForestGreenPrimary else ErrorRed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Report Documents & Sharing Actions
        Text("রিপোর্ট রপ্তানি (Export Report)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { generateAndSharePdf() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("পিডিএফ তৈরি", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Button(
                onClick = { generateAndShareCsv() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
            ) {
                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("এক্সেল (সিএসভি)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 5. Secure JSON Backup & Restore Actions
        Text("ডাটা ব্যাকআপ ও রিস্টোর", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    viewModel.exportBackup { jsonString ->
                        // Share JSON String
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, jsonString)
                        }
                        context.startActivity(Intent.createChooser(intent, "ব্যাকআপ ফাইল শেয়ার করুন"))
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
            ) {
                Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ডাটা ব্যাকআপ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Button(
                onClick = { showRestoreDialog = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
            ) {
                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ব্যাকআপ রিস্টোর", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 6. Security & 4-Digit PIN Lock Configuration
        Text("নিরাপত্তা সেটিংস (Security Settings)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isPinSet) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("৪-ডিজিটের পিন লক", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            text = if (isPinSet) "পিন কোড সক্রিয় আছে" else "পিন কোড নিষ্ক্রিয় আছে",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isPinSet) {
                            pinInputValue = ""
                            pinDialogMode = "disable"
                            showPinDialog = true
                        } else {
                            pinInputValue = ""
                            pinDialogMode = "enable"
                            showPinDialog = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPinSet) ErrorRed else ForestGreenPrimary
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isPinSet) "বন্ধ করুন" else "চালু করুন",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Interactive PIN Setup/Disable Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = {
                Text(
                    text = if (pinDialogMode == "enable") "৪-ডিজিট পিন কোড দিন" else "বর্তমান পিন দিয়ে নিশ্চিত করুন",
                    color = ForestGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "৪ সংখ্যার একটি পিন কোড লিখুন যা দিয়ে অ্যাপটি খোলা হবে:",
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = pinInputValue,
                        onValueChange = {
                            if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                pinInputValue = it
                            }
                        },
                        placeholder = { Text("যেমন: ১২৩৪") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenPrimary,
                            focusedLabelColor = ForestGreenPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInputValue.length != 4) {
                            Toast.makeText(context, "অবশ্যই ৪-ডিজিট পিন দিতে হবে!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        if (pinDialogMode == "enable") {
                            viewModel.setPin(pinInputValue)
                            Toast.makeText(context, "পিন লক সক্রিয় হয়েছে!", Toast.LENGTH_SHORT).show()
                        } else {
                            if (viewModel.verifyPin(pinInputValue)) {
                                viewModel.disablePin()
                                Toast.makeText(context, "পিন লক নিষ্ক্রিয় করা হয়েছে!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "ভুল পিন কোড!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        showPinDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
                ) {
                    Text("নিশ্চিত", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("বাতিল", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // JSON Data Import Restore Dialog
    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = {
                Text(
                    text = "ব্যাকআপ রিস্টোর নিশ্চিত করুন",
                    color = ForestGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "⚠️ সতর্কবার্তা: ব্যাকআপ রিস্টোর করলে বর্তমানের সকল হিসাব মুছে নতুন ডাটা যুক্ত হবে! ব্যাকআপ করা টেক্সটটি নিচে পেস্ট করুন:",
                        fontSize = 13.sp,
                        color = ErrorRed,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = restoreJsonText,
                        onValueChange = { restoreJsonText = it },
                        placeholder = { Text("ব্যাকআপ টেক্সট এখানে পেস্ট করুন...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenPrimary,
                            focusedLabelColor = ForestGreenPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (restoreJsonText.isBlank()) {
                            Toast.makeText(context, "ব্যাকআপ কোড পেস্ট করুন!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        viewModel.importBackup(restoreJsonText) { success ->
                            if (success) {
                                Toast.makeText(context, "অভিনন্দন! ডাটা সফলভাবে রিস্টোর হয়েছে।", Toast.LENGTH_LONG).show()
                                showRestoreDialog = false
                                restoreJsonText = ""
                            } else {
                                Toast.makeText(context, "রিস্টোর ব্যর্থ হয়েছে! ব্যাকআপ ডাটা সঠিক নয়।", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
                ) {
                    Text("রিস্টোর করুন", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text("বাতিল", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun SummaryFieldRow(
    label: String,
    amount: Double,
    icon: ImageVector,
    iconTint: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
        }

        Text(
            text = amount.toBanglaCurrency(),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
