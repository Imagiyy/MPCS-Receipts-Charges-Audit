package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.RCStatementLine
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.ErrorRed
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun RCStatementScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val calcResult by viewModel.calculationResult.collectAsState()
    val stmt = calcResult?.statement

    var selectedTab by remember { mutableStateOf(0) } // 0 = Receipts, 1 = Payments

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            titleTa = "வரவு செலவு அறிக்கை (Receipts & Charges Statement)",
            titleEn = "Standard Tamil Cooperative Audit Format with Comparative Previous Year Column"
        )

        // Tab Selector (Receipts vs Payments)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("வரவுகள் (Receipts)", fontFamily = TamilFontFamily, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("செலவுகள் (Payments)", fontFamily = TamilFontFamily, fontWeight = FontWeight.Bold) }
            )
        }

        if (stmt != null) {
            if (selectedTab == 0) {
                // Receipts Page Table
                RCTableCard(
                    titleTa = "வரவுகள் பக்கம் (Receipts)",
                    lines = stmt.receiptsLines,
                    totalCurrent = stmt.totalReceiptsCurrent,
                    totalPrev = stmt.totalReceiptsPrevious,
                    balanceCurrent = stmt.openingBalanceCurrent,
                    balancePrev = stmt.openingBalancePrevious,
                    balanceLabel = "தொடக்க இருப்பு (Opening Balance)",
                    grandTotalCurrent = stmt.grandTotalReceiptsCurrent,
                    grandTotalPrev = stmt.grandTotalReceiptsPrevious,
                    grandTotalLabel = "மொத்த வரவுகள் (Grand Total Receipts)"
                )
            } else {
                // Payments Page Table
                RCTableCard(
                    titleTa = "செலவுகள் / வழங்கல்கள் பக்கம் (Payments)",
                    lines = stmt.paymentsLines,
                    totalCurrent = stmt.totalPaymentsCurrent,
                    totalPrev = stmt.totalPaymentsPrevious,
                    balanceCurrent = stmt.closingBalanceCurrent,
                    balancePrev = stmt.closingBalancePrevious,
                    balanceLabel = "இறுதி இருப்பு (Closing Balance)",
                    grandTotalCurrent = stmt.grandTotalPaymentsCurrent,
                    grandTotalPrev = stmt.grandTotalPaymentsPrevious,
                    grandTotalLabel = "மொத்த வழங்கல்கள் (Grand Total Payments)"
                )
            }

            // Equilibrium Footer Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (stmt.isBalanced) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (stmt.isBalanced) "✓ அறிக்கை சமநிலை பெற்றது (Balanced)" else "✗ சமநிலை அடையவில்லை",
                        fontWeight = FontWeight.Bold,
                        color = if (stmt.isBalanced) BalanceGreen else ErrorRed,
                        fontFamily = TamilFontFamily
                    )
                    Text(
                        text = "மொத்தம்: ₹ ${stmt.grandTotalReceiptsCurrent}",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun RCTableCard(
    titleTa: String,
    lines: List<RCStatementLine>,
    totalCurrent: String,
    totalPrev: String,
    balanceCurrent: String,
    balancePrev: String,
    balanceLabel: String,
    grandTotalCurrent: String,
    grandTotalPrev: String,
    grandTotalLabel: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = titleTa,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = TamilFontFamily,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("வ.எண்", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), fontFamily = TamilFontFamily)
                Text("L.F.", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
                Text("விவரம் (Particulars)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = TamilFontFamily)
                Text("Sch", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp))
                Text("நடப்பு ஆண்டு", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(82.dp), fontFamily = TamilFontFamily)
                Text("கடந்த ஆண்டு", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(82.dp), fontFamily = TamilFontFamily)
            }

            Divider()

            lines.forEach { line ->
                if (line.isHeader) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F8E9))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${line.sNo}. ${line.particularsTa}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                            fontFamily = TamilFontFamily
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(line.sNo, fontSize = 10.5.sp, modifier = Modifier.width(36.dp))
                        Text(line.ledgerFolio, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.width(30.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(line.particularsTa, fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFamily = TamilFontFamily)
                            Text(line.particularsEn, fontSize = 9.sp, color = Color.DarkGray)
                        }
                        Text(line.scheduleNo, fontSize = 9.5.sp, color = Color.Gray, modifier = Modifier.width(36.dp))
                        Text(line.currentYearAmount, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(82.dp))
                        Text(line.previousYearAmount, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.width(82.dp))
                    }
                    Divider(color = Color(0xFFEEEEEE))
                }
            }

            // Summary Totals
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF9FBE7), RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("கூட்டுத்தொகை (Total):", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = TamilFontFamily)
                    Row {
                        Text("₹ $totalCurrent", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                        Text("₹ $totalPrev", fontSize = 10.5.sp, color = Color.Gray, modifier = Modifier.width(80.dp))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(balanceLabel, fontSize = 11.sp, fontFamily = TamilFontFamily)
                    Row {
                        Text("₹ $balanceCurrent", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                        Text("₹ $balancePrev", fontSize = 10.5.sp, color = Color.Gray, modifier = Modifier.width(80.dp))
                    }
                }
                Divider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(grandTotalLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontFamily = TamilFontFamily)
                    Row {
                        Text("₹ $grandTotalCurrent", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(90.dp))
                        Text("₹ $grandTotalPrev", fontSize = 11.sp, color = Color.DarkGray, modifier = Modifier.width(80.dp))
                    }
                }
            }
        }
    }
}

