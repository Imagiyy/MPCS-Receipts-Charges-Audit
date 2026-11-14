package com.audit.rcgenerator.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.AuditStatus
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.ErrorRed
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun DashboardScreen(
    viewModel: AuditViewModel,
    onNavigateTo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val calcResult by viewModel.calculationResult.collectAsState()
    val validation by viewModel.validationSummary.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Society Header Card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isEn) projectData.profile.societyNameEn else projectData.profile.societyNameTa,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = if (isEn) projectData.profile.societyNameTa else projectData.profile.societyNameEn,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    fontFamily = if (isEn) TamilFontFamily else null
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${if (isEn) "Society Code" else "சங்க குறியீடு"}: ${projectData.profile.societyCode}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Text(
                        text = "${if (isEn) "Audit Year" else "ஆண்டு"}: ${projectData.profile.financialYear}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // --- Balance Equilibrium Banner ---
        val stmt = calcResult?.statement
        val isBalanced = stmt?.isBalanced == true
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isBalanced) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isBalanced) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (isBalanced) BalanceGreen else ErrorRed,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isBalanced) {
                                if (isEn) "R&C Equilibrium: BALANCED ✓" else "வரவு செலவு சமநிலை: சரி (BALANCED)"
                            } else {
                                if (isEn) "R&C Equilibrium: UNBALANCED ✗" else "சமநிலை இல்லை (UNBALANCED)"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isBalanced) BalanceGreen else ErrorRed,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = if (isBalanced) {
                                "${if (isEn) "Grand Total" else "மொத்தம்"}: ₹ ${stmt?.grandTotalReceiptsCurrent ?: "0.00"}"
                            } else {
                                "${if (isEn) "Difference" else "வித்தியாசம்"}: ₹ ${stmt?.balanceDifference ?: "0.00"}"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }

        // --- Grand Totals Cards (Receipts vs Payments) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Receipts Total Card
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isEn) "TOTAL RECEIPTS" else "வரவுகள் (RECEIPTS)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹ ${stmt?.totalReceiptsCurrent ?: "0.00"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${if (isEn) "Opening Bal" else "தொடக்க இருப்பு"}: ₹ ${stmt?.openingBalanceCurrent ?: "0.00"}",
                        fontSize = 10.5.sp,
                        color = Color.Gray,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "${if (isEn) "Total" else "மொத்தம்"}: ₹ ${stmt?.grandTotalReceiptsCurrent ?: "0.00"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BalanceGreen
                    )
                }
            }

            // Payments Total Card
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isEn) "TOTAL PAYMENTS" else "செலவுகள் (PAYMENTS)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹ ${stmt?.totalPaymentsCurrent ?: "0.00"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${if (isEn) "Closing Bal" else "இறுதி இருப்பு"}: ₹ ${stmt?.closingBalanceCurrent ?: "0.00"}",
                        fontSize = 10.5.sp,
                        color = Color.Gray,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "${if (isEn) "Total" else "மொத்தம்"}: ₹ ${stmt?.grandTotalPaymentsCurrent ?: "0.00"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BalanceGreen
                    )
                }
            }
        }

        // --- Cash and Bank Tie-Out Card ---
        val tieOut = calcResult?.cashAndBankTieOut
        val isTiedOut = tieOut?.unreconciledDifference?.compareTo(java.math.BigDecimal.ZERO) == 0
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Cash & Bank Balance Tie-Out" else "ரொக்க & வங்கி ஒப்புரவு (Cash & Bank Tie-out)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Text(
                        text = if (isTiedOut) "TIED OUT ✓" else "UNRECONCILED ✗",
                        color = if (isTiedOut) BalanceGreen else ErrorRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${if (isEn) "Cash" else "கைரொக்கம்"}: ₹ ${MoneyUtils.format(tieOut?.cashInHandClosing)} | ${if (isEn) "Bank" else "வங்கி"}: ₹ ${MoneyUtils.format(tieOut?.bankPassBookClosing)}",
                        fontSize = 11.5.sp,
                        color = Color.DarkGray
                    )
                    Text(
                        text = "${if (isEn) "Diff" else "வித்தியாசம்"}: ₹ ${MoneyUtils.format(tieOut?.unreconciledDifference)}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isTiedOut) BalanceGreen else ErrorRed
                    )
                }
            }
        }

        // --- Audit Verification Rules Summary Card ---
        val checks = validation?.results ?: emptyList()
        val passCount = checks.count { it.status == AuditStatus.PASS }
        val warnCount = checks.count { it.status == AuditStatus.WARNING }
        val failCount = checks.count { it.status == AuditStatus.FAIL }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateTo("audit_checks") },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isEn) "Automated Audit Checks (Rules 1-10)" else "தானியங்கி தணிக்கை சோதனைகள் (Audit Checks)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isEn) "$passCount Passed  |  $warnCount Warnings  |  $failCount Failed"
                        else "$passCount சரி  |  $warnCount கவனம்  |  $failCount தவறு (மொத்தம் 10 விதிகள்)",
                        fontSize = 11.5.sp,
                        color = Color.DarkGray,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // --- Primary Action Buttons ---
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.exportAndSharePdf(context) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isEn) "Export & Share PDF Report" else "PDF அறிக்கை பதிவிறக்கு / பகிர் (Export PDF)")
            }

            OutlinedButton(
                onClick = { viewModel.exportAndShareExcel(context) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.TableChart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isEn) "Export Excel Spreadsheet" else "Excel தாள் பதிவிறக்கு (Export Excel)")
            }

            TextButton(
                onClick = { viewModel.loadTPD728Sample() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEn) "Load Sample Demo Data (TPD 728)" else "TPD 728 மாதிரி தரவு ஏற்று (Sample Data)",
                    fontFamily = if (isEn) null else TamilFontFamily
                )
            }
        }

        // --- Quick Navigation Section ---
        Text(
            text = if (isEn) "Audit Data Modules" else "தரவு உள்ளீடு மற்றும் அறிக்கைகள் (Modules)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = if (isEn) null else TamilFontFamily
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(if (isEn) "Society Setup" else "சங்க விவரம்", "Society Setup", Icons.Default.AccountBalance, Modifier.weight(1f)) { onNavigateTo("society_setup") }
            NavShortcutCard(if (isEn) "Milk Data" else "பால் வரவு", "Milk Data", Icons.Default.LocalDrink, Modifier.weight(1f)) { onNavigateTo("milk_data") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(if (isEn) "Day Book Credit" else "நாள் குறிப்பேடு வரவு", "Day Book Credit", Icons.Default.AddCircleOutline, Modifier.weight(1f)) { onNavigateTo("day_book_credit") }
            NavShortcutCard(if (isEn) "Day Book Debit" else "நாள் குறிப்பேடு செலவு", "Day Book Debit", Icons.Default.RemoveCircleOutline, Modifier.weight(1f)) { onNavigateTo("day_book_debit") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(if (isEn) "Union Account" else "ஒன்றியக் கணக்கு", "Union Account", Icons.Default.Business, Modifier.weight(1f)) { onNavigateTo("union_account") }
            NavShortcutCard(if (isEn) "Bank & Cash" else "வங்கி & ரொக்கம்", "Bank & Cash", Icons.Default.AccountBalanceWallet, Modifier.weight(1f)) { onNavigateTo("bank_tie_out") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(if (isEn) "R&C Statement" else "R&C அறிக்கை", "Full Statement", Icons.Default.Description, Modifier.weight(1f)) { onNavigateTo("rc_statement") }
            NavShortcutCard(if (isEn) "Schedules" else "துணை அட்டவணை", "Schedules", Icons.AutoMirrored.Filled.ViewList, Modifier.weight(1f)) { onNavigateTo("schedules") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(if (isEn) "Audit Checks" else "தணிக்கை சோதனைகள்", "Audit Checks", Icons.Default.Verified, Modifier.weight(1f)) { onNavigateTo("audit_checks") }
            NavShortcutCard(if (isEn) "Posting Rules" else "விதிகள் மேலாண்மை", "Posting Rules", Icons.Default.Settings, Modifier.weight(1f)) { onNavigateTo("posting_rules") }
        }
    }
}

@Composable
fun NavShortcutCard(
    titleTa: String,
    titleEn: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = titleTa,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = TamilFontFamily
            )
            Text(
                text = titleEn,
                fontSize = 9.sp,
                color = Color.Gray
            )
        }
    }
}
