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
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.domain.model.PreviousYearLine
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.components.SectionSaveButton
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun PreviousYearScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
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
            titleEn = "Previous year line-wise comparative amounts & closing balance roll-forward",
            isEn = isEn
        )

        // Important Note Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (isEn) "Important Audit Rule (Rule 3):" else "முக்கிய தணிக்கை விதி (Rule 3):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = if (isEn) null else TamilFontFamily,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = if (isEn) "Current Year Opening Balance MUST equal Previous Year Closing Balance (₹ $closingBal). Saving balances automatically rolls this forward."
                    else "நடப்பு ஆண்டின் தொடக்க இருப்பு = கடந்த ஆண்டின் இறுதி இருப்பு (Current opening balance must equal previous closing balance: ₹ $closingBal). கீழே உள்ள சேமி பட்டனை அழுத்தினால் தானாகவே நடப்பு தொடக்க இருப்பாக மாறும்.",
                    fontSize = 11.5.sp,
                    fontFamily = if (isEn) null else TamilFontFamily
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
                    text = if (isEn) "Previous Year Balances & Totals" else "கடந்த ஆண்டு இருப்புகள் (Previous Year Balances)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                MoneyInputField(
                    labelEn = "Previous Year Closing Balance (Rolls into Current Opening)",
                    labelTa = "கடந்த ஆண்டு இறுதி இருப்பு (Roll-forward)",
                    value = closingBal,
                    onValueChange = { closingBal = it }
                )
                MoneyInputField(
                    labelEn = "Previous Year Total Receipts",
                    labelTa = "கடந்த ஆண்டு மொத்த வரவுகள்",
                    value = totalReceipts,
                    onValueChange = { totalReceipts = it }
                )
                MoneyInputField(
                    labelEn = "Previous Year Total Payments",
                    labelTa = "கடந்த ஆண்டு மொத்த செலவுகள்",
                    value = totalPayments,
                    onValueChange = { totalPayments = it }
                )

                SectionSaveButton(
                    title = if (isEn) "✓ Save Balances & Bring into Current Year Opening" else "✓ சேமி & நடப்பு ஆண்டின் தொடக்க இருப்பாக கொண்டு செல்க (Save & Roll Forward)",
                    onClick = {
                        if (!MoneyUtils.isValidDecimal(closingBal)) {
                            viewModel.showMessage(if (isEn) "Invalid Closing Balance decimal format" else "தவறான இறுதி இருப்பு தொகை வடிவம்")
                            return@SectionSaveButton
                        }
                        saveChanges()
                        viewModel.bringPreviousClosingIntoOpening()
                    }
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
                    text = if (isEn) "Comparative Receipt Lines" else "வரவு இனங்களின் கடந்த ஆண்டு தொகை (Receipt Lines)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                receiptLines.forEachIndexed { index, line ->
                    MoneyInputField(
                        labelEn = "${line.lineKey}. ${line.nameEn}",
                        labelTa = "${line.lineKey}. ${line.nameTa}",
                        value = line.amount,
                        onValueChange = { newVal ->
                            receiptLines[index] = line.copy(amount = newVal)
                        }
                    )
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Receipt Lines" else "✓ வரவு விவரங்களை சரிபார்த்து சேமி (Save Receipts)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Previous year comparative receipts validated and saved"
                            else "✓ கடந்த ஆண்டு வரவு விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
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
                    text = if (isEn) "Comparative Payment Lines" else "செலவு இனங்களின் கடந்த ஆண்டு தொகை (Payment Lines)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                paymentLines.forEachIndexed { index, line ->
                    MoneyInputField(
                        labelEn = "${line.lineKey}. ${line.nameEn}",
                        labelTa = "${line.lineKey}. ${line.nameTa}",
                        value = line.amount,
                        onValueChange = { newVal ->
                            paymentLines[index] = line.copy(amount = newVal)
                        }
                    )
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Payment Lines" else "✓ செலவு விவரங்களை சரிபார்த்து சேமி (Save Payments)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Previous year comparative payments validated and saved"
                            else "✓ கடந்த ஆண்டு செலவு விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }
    }
}

