package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.domain.model.PreviousYearLine
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun PreviousYearScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val prev = projectData.previousYearData

    var closingBal by remember(prev) { mutableStateOf(prev.closingBalance) }
    var totalReceipts by remember(prev) { mutableStateOf(prev.totalReceipts) }
    var totalPayments by remember(prev) { mutableStateOf(prev.totalPayments) }

    val receiptLines = remember(prev) { prev.receiptLines.toMutableStateList() }
    val paymentLines = remember(prev) { prev.paymentLines.toMutableStateList() }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updatePreviousYearData(
            prev.copy(
                closingBalance = closingBal,
                totalReceipts = totalReceipts,
                totalPayments = totalPayments,
                receiptLines = receiptLines.toList(),
                paymentLines = paymentLines.toList()
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            titleTa = "கடந்த ஆண்டு ஒப்பீட்டு விவரங்கள் (Previous Year Data)",
            titleEn = "Previous year line-wise comparative amounts & closing balance roll-forward"
        )

        // Important Note Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "முக்கிய தணிக்கை விதி (Rule 3):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = TamilFontFamily,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "நடப்பு ஆண்டின் தொடக்க இருப்பு = கடந்த ஆண்டின் இறுதி இருப்பு (Current opening balance must equal previous closing balance: ₹ $closingBal).",
                    fontSize = 11.5.sp,
                    fontFamily = TamilFontFamily
                )
            }
        }

        // Previous Closing & Totals
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "கடந்த ஆண்டு இருப்புகள் (Previous Year Balances)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                MoneyInputField(
                    labelEn = "Previous Year Closing Balance (Rolls into Current Opening)",
                    labelTa = "கடந்த ஆண்டு இறுதி இருப்பு",
                    value = closingBal,
                    onValueChange = { closingBal = it; saveChanges() }
                )
                MoneyInputField(
                    labelEn = "Previous Year Total Receipts",
                    labelTa = "கடந்த ஆண்டு மொத்த வரவுகள்",
                    value = totalReceipts,
                    onValueChange = { totalReceipts = it; saveChanges() }
                )
                MoneyInputField(
                    labelEn = "Previous Year Total Payments",
                    labelTa = "கடந்த ஆண்டு மொத்த செலவுகள்",
                    value = totalPayments,
                    onValueChange = { totalPayments = it; saveChanges() }
                )
            }
        }

        // Receipt Lines
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "வரவு இனங்களின் கடந்த ஆண்டு தொகை (Receipt Lines)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                receiptLines.forEachIndexed { index, line ->
                    MoneyInputField(
                        labelEn = "${line.lineKey}. ${line.nameEn}",
                        labelTa = "${line.lineKey}. ${line.nameTa}",
                        value = line.amount,
                        onValueChange = { newVal ->
                            receiptLines[index] = line.copy(amount = newVal)
                            saveChanges()
                        }
                    )
                }
            }
        }

        // Payment Lines
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "செலவு இனங்களின் கடந்த ஆண்டு தொகை (Payment Lines)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                paymentLines.forEachIndexed { index, line ->
                    MoneyInputField(
                        labelEn = "${line.lineKey}. ${line.nameEn}",
                        labelTa = "${line.lineKey}. ${line.nameTa}",
                        value = line.amount,
                        onValueChange = { newVal ->
                            paymentLines[index] = line.copy(amount = newVal)
                            saveChanges()
                        }
                    )
                }
            }
        }
    }
}

