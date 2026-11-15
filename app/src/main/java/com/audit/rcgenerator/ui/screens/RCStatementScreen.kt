package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.RCStatementLine
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.CooperativePrimary
import com.audit.rcgenerator.ui.theme.ErrorRed
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun RCStatementScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val calcResult by viewModel.calculationResult.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val stmt = calcResult?.statement

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Receipts, 1 = Payments
    var isTableView by remember { mutableStateOf(false) } // false = Portrait Card View, true = Full Audit Table

    val verticalScroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(verticalScroll)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            titleTa = "வரவு செலவு அறிக்கை (Receipts & Charges Statement)",
            titleEn = "Standard Tamil Cooperative Audit Format with Comparative Previous Year Column",
            isEn = isEn
        )

        // View Mode Switcher for Portrait Compatibility
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEEEEEE), RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { isTableView = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isTableView) CooperativePrimary else Color.Transparent,
                    contentColor = if (!isTableView) Color.White else Color.DarkGray
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isEn) "📱 Portrait View" else "📱 கார்டு பார்வை",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isEn) null else TamilFontFamily,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Button(
                onClick = { isTableView = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTableView) CooperativePrimary else Color.Transparent,
                    contentColor = if (isTableView) Color.White else Color.DarkGray
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isEn) "📊 Full Table" else "📊 முழு அட்டவணை",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isEn) null else TamilFontFamily,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Tab Selector (Receipts vs Payments)
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = when (appLanguage) {
                            AppLanguage.TAMIL -> "வரவுகள் (Receipts)"
                            AppLanguage.HINDI -> "प्राप्तियाँ (Receipts)"
                            AppLanguage.ENGLISH -> "Receipts"
                        },
                        fontFamily = if (isEn) null else TamilFontFamily,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = when (appLanguage) {
                            AppLanguage.TAMIL -> "வழங்கல்கள் (Payments)"
                            AppLanguage.HINDI -> "भुगतान (Payments)"
                            AppLanguage.ENGLISH -> "Payments"
                        },
                        fontFamily = if (isEn) null else TamilFontFamily,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            )
        }

        if (stmt != null) {
            if (selectedTab == 0) {
                // Receipts Page
                RCTableCard(
                    titleEn = "Receipts Page",
                    titleTa = "வரவுகள் பக்கம் (Receipts)",
                    lines = stmt.receiptsLines,
                    totalCurrent = stmt.totalReceiptsCurrent,
                    totalPrev = stmt.totalReceiptsPrevious,
                    balanceCurrent = stmt.openingBalanceCurrent,
                    balancePrev = stmt.openingBalancePrevious,
                    balanceLabelEn = "Opening Balance",
                    balanceLabelTa = "தொடக்க இருப்பு (Opening Balance)",
                    grandTotalCurrent = stmt.grandTotalReceiptsCurrent,
                    grandTotalPrev = stmt.grandTotalReceiptsPrevious,
                    grandTotalLabelEn = "Grand Total Receipts",
                    grandTotalLabelTa = "மொத்த வரவுகள் (Grand Total Receipts)",
                    isEn = isEn,
                    isTableView = isTableView,
                    language = appLanguage
                )
            } else {
                // Payments Page
                RCTableCard(
                    titleEn = "Payments / Charges Page",
                    titleTa = "செலவுகள் / வழங்கல்கள் பக்கம் (Payments)",
                    lines = stmt.paymentsLines,
                    totalCurrent = stmt.totalPaymentsCurrent,
                    totalPrev = stmt.totalPaymentsPrevious,
                    balanceCurrent = stmt.closingBalanceCurrent,
                    balancePrev = stmt.closingBalancePrevious,
                    balanceLabelEn = "Closing Balance",
                    balanceLabelTa = "இறுதி இருப்பு (Closing Balance)",
                    grandTotalCurrent = stmt.grandTotalPaymentsCurrent,
                    grandTotalPrev = stmt.grandTotalPaymentsPrevious,
                    grandTotalLabelEn = "Grand Total Payments",
                    grandTotalLabelTa = "மொத்த வழங்கல்கள் (Grand Total Payments)",
                    isEn = isEn,
                    isTableView = isTableView,
                    language = appLanguage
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
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (stmt.isBalanced) {
                                if (isEn) "✓ R&C Statement Balanced" else "✓ அறிக்கை சமநிலை பெற்றது (Balanced)"
                            } else {
                                if (isEn) "✗ Unbalanced" else "✗ சமநிலை அடையவில்லை"
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (stmt.isBalanced) BalanceGreen else ErrorRed,
                            fontSize = 13.5.sp,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = "${if (isEn) "Grand Total:" else "மொத்தம்:"} ₹ ${stmt.grandTotalReceiptsCurrent}",
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontSize = 13.5.sp
                        )
                    }
                    if (!stmt.isBalanced) {
                        Text(
                            text = if (isEn) "Difference: ₹ ${stmt.balanceDifference}" else "சமரச வித்தியாசம்: ₹ ${stmt.balanceDifference}",
                            color = ErrorRed,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RCTableCard(
    titleEn: String,
    titleTa: String,
    lines: List<RCStatementLine>,
    totalCurrent: String,
    totalPrev: String,
    balanceCurrent: String,
    balancePrev: String,
    balanceLabelEn: String,
    balanceLabelTa: String,
    grandTotalCurrent: String,
    grandTotalPrev: String,
    grandTotalLabelEn: String,
    grandTotalLabelTa: String,
    isEn: Boolean,
    isTableView: Boolean,
    language: AppLanguage = if (isEn) AppLanguage.ENGLISH else AppLanguage.TAMIL
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = if (isEn) titleEn else titleTa,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = if (isEn) null else TamilFontFamily,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (!isTableView) {
                // ================= OPTION 1: NATIVE PORTRAIT CARD VIEW =================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lines.forEach { line ->
                        if (line.isHeader) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF1F8E9), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${line.sNo}. ${line.particulars(language)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32),
                                    fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null
                                )
                            }
                        } else {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = line.sNo,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = line.particulars(language),
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null
                                                )
                                                Text(
                                                    text = if (language == AppLanguage.TAMIL) line.particularsEn else line.particularsTa,
                                                    fontSize = 10.sp,
                                                    color = Color.Gray,
                                                    fontFamily = if (language == AppLanguage.TAMIL) null else TamilFontFamily
                                                )
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (line.ledgerFolio.isNotBlank()) {
                                                Surface(color = Color(0xFFE0E0E0), shape = RoundedCornerShape(4.dp)) {
                                                    Text("LF:${line.ledgerFolio}", fontSize = 9.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                                }
                                            }
                                            if (line.scheduleNo.isNotBlank()) {
                                                Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(4.dp)) {
                                                    Text(line.scheduleNo, fontSize = 9.sp, color = BalanceGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = Color(0xFFEEEEEE))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(if (isEn) "Current Year" else "நடப்பு ஆண்டு", fontSize = 10.sp, color = Color.Gray, fontFamily = if (isEn) null else TamilFontFamily)
                                            Text(
                                                text = "₹ ${line.currentYearAmount}",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(if (isEn) "Previous Year" else "கடந்த ஆண்டு", fontSize = 10.sp, color = Color.Gray, fontFamily = if (isEn) null else TamilFontFamily)
                                            Text(
                                                text = "₹ ${line.previousYearAmount}",
                                                fontSize = 12.sp,
                                                color = Color.DarkGray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // ================= OPTION 2: FULL AUDIT TABLE WITH HORIZONTAL SCROLL =================
                val sNoWidth = 46.dp
                val lfWidth = 38.dp
                val particularsWidth = 200.dp
                val schWidth = 44.dp
                val currAmountWidth = 120.dp
                val prevAmountWidth = 120.dp
                val totalTableWidth = sNoWidth + lfWidth + particularsWidth + schWidth + currAmountWidth + prevAmountWidth // 568.dp

                Text(
                    text = if (isEn) "↔ Swipe horizontally to view all columns" else "↔ முழு விவரங்களை காண பக்கவாட்டில் நகர்த்தவும்",
                    fontSize = 10.5.sp,
                    color = Color.Gray,
                    fontFamily = if (isEn) null else TamilFontFamily,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                val tableHorizontalScroll = rememberScrollState()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(tableHorizontalScroll)
                ) {
                    Column(modifier = Modifier.width(totalTableWidth)) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .width(totalTableWidth)
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isEn) "S.No" else "வ.எண்", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(sNoWidth), fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Text("L.F.", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(lfWidth), maxLines = 1, softWrap = false)
                            Text(if (isEn) "Particulars (Account Head)" else "விவரம் (Particulars)", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(particularsWidth).padding(horizontal = 4.dp), fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Text("Sch", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(schWidth), maxLines = 1, softWrap = false)
                            Text(if (isEn) "Current Year (₹)" else "நடப்பு ஆண்டு (₹)", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(currAmountWidth), fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Text(if (isEn) "Previous Year (₹)" else "கடந்த ஆண்டு (₹)", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(prevAmountWidth), fontFamily = if (isEn) null else TamilFontFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }

                        HorizontalDivider()

                        lines.forEach { line ->
                            if (line.isHeader) {
                                Box(
                                    modifier = Modifier
                                        .width(totalTableWidth)
                                        .background(Color(0xFFF1F8E9))
                                        .padding(horizontal = 6.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${line.sNo}. ${line.particulars(language)}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32),
                                        fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .width(totalTableWidth)
                                        .padding(horizontal = 6.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(line.sNo, fontSize = 10.5.sp, textAlign = TextAlign.Center, modifier = Modifier.width(sNoWidth))
                                    Text(line.ledgerFolio, fontSize = 10.sp, textAlign = TextAlign.Center, color = Color.Gray, modifier = Modifier.width(lfWidth))
                                    Column(modifier = Modifier.width(particularsWidth).padding(horizontal = 4.dp)) {
                                        Text(text = line.particulars(language), fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFamily = if (language == AppLanguage.TAMIL) TamilFontFamily else null)
                                        Text(text = if (language == AppLanguage.TAMIL) line.particularsEn else line.particularsTa, fontSize = 9.sp, color = Color.Gray, fontFamily = if (language == AppLanguage.TAMIL) null else TamilFontFamily)
                                    }
                                    Text(line.scheduleNo, fontSize = 9.5.sp, textAlign = TextAlign.Center, color = Color.Gray, modifier = Modifier.width(schWidth))
                                    Text(text = line.currentYearAmount, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.width(currAmountWidth))
                                    Text(text = line.previousYearAmount, fontSize = 10.5.sp, textAlign = TextAlign.End, color = Color.Gray, modifier = Modifier.width(prevAmountWidth))
                                }
                                HorizontalDivider(color = Color(0xFFEEEEEE))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // ================= SUMMARY TOTALS (ADAPTED FOR BOTH PORTRAIT AND TABLE) =================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF9FBE7), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Sub-Total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Sub-Total:" else "கூட்டுத்தொகை (Sub-Total):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (isEn) "Curr: ₹ $totalCurrent" else "நடப்பு: ₹ $totalCurrent", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (isEn) "Prev: ₹ $totalPrev" else "கடந்த: ₹ $totalPrev", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }

                // 2. Opening / Closing Balance
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) balanceLabelEn else balanceLabelTa,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("₹ $balanceCurrent", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("₹ $balancePrev", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                HorizontalDivider()

                // 3. Grand Total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) grandTotalLabelEn else grandTotalLabelTa,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("₹ $grandTotalCurrent", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("₹ $grandTotalPrev", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}
