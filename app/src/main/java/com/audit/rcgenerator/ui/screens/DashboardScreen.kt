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
import androidx.compose.ui.text.style.TextOverflow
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
    val strings = com.audit.rcgenerator.domain.model.AuditStrings.get(appLanguage)
    val isEn = appLanguage == AppLanguage.ENGLISH

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- Society Header Card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = projectData.profile.societyName(appLanguage),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                )
                Text(
                    text = if (appLanguage == AppLanguage.TAMIL) projectData.profile.societyNameEn else projectData.profile.societyNameTa,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    fontFamily = if (appLanguage == AppLanguage.TAMIL) null else TamilFontFamily
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${strings.societyCode}: ${projectData.profile.societyCode}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
                    )
                    Text(
                        text = "${strings.financialYear}: ${projectData.profile.financialYear}",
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
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (isBalanced) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (isBalanced) BalanceGreen else ErrorRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isBalanced) {
                                if (isEn) "R&C Equilibrium: BALANCED ✓" else "வரவு செலவு சமநிலை: சரி (BALANCED)"
                            } else {
                                if (isEn) "R&C Equilibrium: UNBALANCED ✗" else "சமநிலை இல்லை (UNBALANCED)"
                            },
                            fontSize = 13.5.sp,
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
                            fontSize = 11.5.sp,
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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Receipts Total Card
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = if (isEn) "TOTAL RECEIPTS" else "வரவுகள் (RECEIPTS)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹ ${stmt?.totalReceiptsCurrent ?: "0.00"}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${if (isEn) "Opening" else "தொடக்க"}: ₹ ${stmt?.openingBalanceCurrent ?: "0.00"}",
                        fontSize = 9.5.sp,
                        color = Color.Gray,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "${if (isEn) "Total" else "மொத்தம்"}: ₹ ${stmt?.grandTotalReceiptsCurrent ?: "0.00"}",
                        fontSize = 10.5.sp,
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
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = if (isEn) "TOTAL PAYMENTS" else "செலவுகள் (PAYMENTS)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹ ${stmt?.totalPaymentsCurrent ?: "0.00"}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${if (isEn) "Closing" else "இறுதி"}: ₹ ${stmt?.closingBalanceCurrent ?: "0.00"}",
                        fontSize = 9.5.sp,
                        color = Color.Gray,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "${if (isEn) "Total" else "மொத்தம்"}: ₹ ${stmt?.grandTotalPaymentsCurrent ?: "0.00"}",
                        fontSize = 10.5.sp,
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
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Cash & Bank Balance Tie-Out" else "ரொக்க & வங்கி ஒப்புரவு (Tie-out)",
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
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                    Text(
                        text = "${if (isEn) "Diff" else "வித்தியாசம்"}: ₹ ${MoneyUtils.format(tieOut?.unreconciledDifference)}",
                        fontSize = 11.sp,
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
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isEn) "Automated Audit Checks (Rules 1-10)" else "தானியங்கி தணிக்கை சோதனைகள் (Checks)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isEn) "$passCount Passed  |  $warnCount Warnings  |  $failCount Failed"
                        else "$passCount சரி  |  $warnCount கவனம்  |  $failCount தவறு",
                        fontSize = 11.sp,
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
            text = "Audit Data Modules",
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = if (appLanguage == AppLanguage.TAMIL) TamilFontFamily else null
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(strings.societySetup, "Profile Details", Icons.Default.AccountBalance, isEn, Modifier.weight(1f)) { onNavigateTo("society_setup") }
            NavShortcutCard(strings.milkData, "Milk Purchase & Sales", Icons.Default.LocalDrink, isEn, Modifier.weight(1f)) { onNavigateTo("milk_data") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(strings.dayBookPart1, "Incomes & Debtors", Icons.Default.AddCircleOutline, isEn, Modifier.weight(1f)) { onNavigateTo("day_book_credit") }
            NavShortcutCard(strings.dayBookPart2, "Expenses & Creditors", Icons.Default.RemoveCircleOutline, isEn, Modifier.weight(1f)) { onNavigateTo("day_book_debit") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(strings.unionAccount, "Gross, Deds & Bank", Icons.Default.Business, isEn, Modifier.weight(1f)) { onNavigateTo("union_account") }
            NavShortcutCard(strings.bankAndCash, "Passbook & Cash Book", Icons.Default.AccountBalanceWallet, isEn, Modifier.weight(1f)) { onNavigateTo("bank_tie_out") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(strings.rcStatement, "Full Audit Statement", Icons.Default.Description, isEn, Modifier.weight(1f)) { onNavigateTo("rc_statement") }
            NavShortcutCard(strings.schedules, "Schedules 1 to 9", Icons.AutoMirrored.Filled.ViewList, isEn, Modifier.weight(1f)) { onNavigateTo("schedules") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NavShortcutCard(strings.auditChecks, "10 Rules Verification", Icons.Default.Verified, isEn, Modifier.weight(1f)) { onNavigateTo("audit_checks") }
            NavShortcutCard(strings.postingRules, "Ledger Mapping Rules", Icons.Default.Settings, isEn, Modifier.weight(1f)) { onNavigateTo("posting_rules") }
        }
    }
}

@Composable
fun NavShortcutCard(
    primaryTitle: String,
    secondaryTitle: String,
    icon: ImageVector,
    isEn: Boolean,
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
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = primaryTitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = if (isEn) null else TamilFontFamily,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = secondaryTitle,
                fontSize = 9.sp,
                color = Color.Gray,
                fontFamily = if (isEn) null else TamilFontFamily,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
