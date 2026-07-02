package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.toBangla
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.viewmodel.BusinessViewModel

@Composable
fun PinLockScreen(
    viewModel: BusinessViewModel,
    onSuccess: () -> Unit
) {
    val context = LocalContext.current
    val isPinSet by viewModel.isPinSet.collectAsState()
    
    var enteredPin by remember { mutableStateOf("") }
    var setupStep by remember { mutableStateOf(1) } // 1: Enter new PIN, 2: Confirm new PIN
    var firstEnteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val titleText = if (isPinSet) {
        "নিরাপত্তা পিন কোড"
    } else {
        if (setupStep == 1) "নতুন পিন সেট করুন" else "পিন নিশ্চিত করুন"
    }

    val subtitleText = if (isPinSet) {
        "অ্যাপে প্রবেশ করতে ৪-ডিজিটের পিন কোডটি দিন"
    } else {
        if (setupStep == 1) "অ্যাপ লক করার জন্য ৪ সংখ্যার একটি পিন দিন" else "আগের পিনটি আবার টাইপ করুন"
    }

    fun handleKeyPress(digit: String) {
        if (enteredPin.length < 4) {
            errorMessage = ""
            enteredPin += digit
        }

        if (enteredPin.length == 4) {
            if (isPinSet) {
                // Verification flow
                if (viewModel.verifyPin(enteredPin)) {
                    Toast.makeText(context, "স্বাগতম! অ্যাপটি আনলক হয়েছে।", Toast.LENGTH_SHORT).show()
                    onSuccess()
                } else {
                    errorMessage = "ভুল পিন কোড! আবার চেষ্টা করুন।"
                    enteredPin = ""
                }
            } else {
                // Setup flow
                if (setupStep == 1) {
                    firstEnteredPin = enteredPin
                    enteredPin = ""
                    setupStep = 2
                } else {
                    if (enteredPin == firstEnteredPin) {
                        viewModel.setPin(enteredPin)
                        Toast.makeText(context, "পিন কোড সফলভাবে সেট করা হয়েছে!", Toast.LENGTH_SHORT).show()
                        onSuccess()
                    } else {
                        errorMessage = "পিন মেলেনি! আবার শুরু করুন।"
                        enteredPin = ""
                        setupStep = 1
                    }
                }
            }
        }
    }

    fun handleBackspace() {
        if (enteredPin.isNotEmpty()) {
            enteredPin = enteredPin.dropLast(1)
            errorMessage = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Top Icon Header
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(ForestGreenPrimary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPinSet) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = "Lock Status",
                tint = ForestGreenPrimary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Titles
        Text(
            text = titleText,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitleText,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Visual PIN Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 1..4) {
                val isFilled = enteredPin.length >= i
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            if (isFilled) ForestGreenPrimary else ForestGreenPrimary.copy(alpha = 0.2f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Error message placeholder
        AnimatedVisibility(visible = errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Keypad Grid
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "backspace")
            )

            rows.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.2f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (key.isNotEmpty()) {
                                if (key == "backspace") {
                                    IconButton(
                                        onClick = { handleBackspace() },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                MaterialTheme.colorScheme.surface,
                                                RoundedCornerShape(12.dp)
                                            )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Backspace,
                                            contentDescription = "Backspace",
                                            tint = ForestGreenPrimary
                                        )
                                    }
                                } else {
                                    Card(
                                        onClick = { handleKeyPress(key) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = ForestGreenPrimary
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = key.toInt().toBangla(),
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold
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
    }
}
