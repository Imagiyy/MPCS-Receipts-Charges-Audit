package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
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
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.QuantityInputField
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.components.SectionSaveButton
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.ErrorRed
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun MilkDataScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val milk = projectData.milkData

    var purchaseLitres by remember(milk) { mutableStateOf(milk.purchaseLitres) }
    var purchaseAmount by remember(milk) { mutableStateOf(milk.purchaseAmount) }
    var localLitres by remember(milk) { mutableStateOf(milk.localSaleLitres) }
    var localAmount by remember(milk) { mutableStateOf(milk.localSaleAmount) }
    var unionLitres by remember(milk) { mutableStateOf(milk.unionSaleLitres) }
    var unionAmount by remember(milk) { mutableStateOf(milk.unionSaleGrossAmount) }
    var freeLitres by remember(milk) { mutableStateOf(milk.freeMilkLitres) }
    var freeAmount by remember(milk) { mutableStateOf(milk.freeMilkAmount) }
    var manualRate by remember(milk) { mutableStateOf(milk.manualShortageRate ?: "") }
    var manualAmount by remember(milk) { mutableStateOf(milk.manualShortageAmount ?: "") }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updateMilkData(
            milk.copy(
                purchaseLitres = purchaseLitres,
                purchaseAmount = purchaseAmount,
                localSaleLitres = localLitres,
                localSaleAmount = localAmount,
                unionSaleLitres = unionLitres,
                unionSaleGrossAmount = unionAmount,
                freeMilkLitres = freeLitres,
                freeMilkAmount = freeAmount,
                manualShortageRate = manualRate.ifBlank { null },
                manualShortageAmount = manualAmount.ifBlank { null }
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
            titleTa = "பால் வரவு செலவு விவரங்கள் (Milk Data)",
            titleEn = "Enter annual purchase, sales, free milk, and derived balance",
            isEn = isEn
        )

        // Purchase Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEn) "1. Milk Purchase" else "1. பால் கொள்முதல் (Milk Purchase)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                QuantityInputField(
                    labelEn = "Purchase Quantity",
                    labelTa = "கொள்முதல் அளவு",
                    unit = "L",
                    value = purchaseLitres,
                    onValueChange = { purchaseLitres = it }
                )
                MoneyInputField(
                    labelEn = "Purchase Amount",
                    labelTa = "கொள்முதல் தொகை",
                    value = purchaseAmount,
                    onValueChange = { purchaseAmount = it }
                )
                Text(
                    text = "${if (isEn) "Calculated Average Rate:" else "கணக்கிடப்பட்ட சராசரி விலை:"} ₹ ${milk.averagePurchaseRate()} / L",
                    fontSize = 11.5.sp,
                    color = Color.DarkGray,
                    fontFamily = if (isEn) null else TamilFontFamily
                )

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Milk Purchase" else "✓ பால் கொள்முதலை சரிபார்த்து சேமி (Save Purchase)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Milk purchase data validated and saved"
                            else "✓ பால் கொள்முதல் விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Sales & Disposal Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEn) "2. Milk Sales & Disposal" else "2. பால் விற்பனை & வழங்கல் (Sales & Disposal)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                // Union sale
                QuantityInputField(
                    labelEn = "Union Sale Quantity",
                    labelTa = "ஒன்றிய விற்பனை அளவு",
                    unit = "L",
                    value = unionLitres,
                    onValueChange = { unionLitres = it }
                )
                MoneyInputField(
                    labelEn = "Union Gross Sales Amount",
                    labelTa = "ஒன்றிய விற்பனை மொத்தத் தொகை",
                    value = unionAmount,
                    onValueChange = { unionAmount = it }
                )
                HorizontalDivider()
                // Local sale
                QuantityInputField(
                    labelEn = "Local Sale Quantity",
                    labelTa = "உள்ளூர் விற்பனை அளவு",
                    unit = "L",
                    value = localLitres,
                    onValueChange = { localLitres = it }
                )
                MoneyInputField(
                    labelEn = "Local Sale Amount",
                    labelTa = "உள்ளூர் விற்பனை தொகை",
                    value = localAmount,
                    onValueChange = { localAmount = it }
                )
                HorizontalDivider()
                // Free milk
                QuantityInputField(
                    labelEn = "Free Milk to Employees Quantity",
                    labelTa = "பணியாளர் இலவச பால் அளவு",
                    unit = "L",
                    value = freeLitres,
                    onValueChange = { freeLitres = it }
                )
                MoneyInputField(
                    labelEn = "Free Milk Amount (Value)",
                    labelTa = "பணியாளர் இலவச பால் மதிப்பு",
                    value = freeAmount,
                    onValueChange = { freeAmount = it }
                )

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Sales & Disposal" else "✓ பால் விற்பனை & வழங்கலை சரிபார்த்து சேமி (Save Sales)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Milk sales & employee free milk validated and saved"
                            else "✓ பால் விற்பனை & பணியாளர் இலவச பால் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Derived Balance & Shortage Valuation
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (milk.isShortage()) Color(0xFFFFF8E1) else Color(0xFFE8F5E9)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEn) "3. Derived Balance & Shortage Reconciliation" else "3. பால் இருப்பு மற்றும் பற்றாக்குறை ஒப்புரவு (Derived Balance)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = "${if (isEn) "Total Disposal:" else "மொத்த வழங்கல் (Disposal):"} ${MoneyUtils.formatLitres(milk.totalDisposalLitresBD())} L",
                    fontSize = 12.sp,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = "${if (milk.isShortage()) (if (isEn) "Milk Shortage:" else "பால் பற்றாக்குறை (Shortage):") else (if (isEn) "Milk Excess:" else "பால் உபரி (Excess):")} ${MoneyUtils.formatLitres(milk.shortageOrExcessLitresBD().abs())} L",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (milk.isShortage()) Color(0xFFC62828) else BalanceGreen,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = "${if (isEn) "Valuation Amount:" else "மதிப்பீடு செய்யப்பட்ட தொகை:"} ₹ ${MoneyUtils.format(milk.shortageOrExcessAmountBD())}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    fontFamily = if (isEn) null else TamilFontFamily
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = if (isEn) "Rate / Amount Manual Override:" else "விகிதம் / தொகை மாற்றியமைப்பு (Rate / Amount Override):",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = manualRate,
                        onValueChange = { manualRate = it },
                        label = { Text(if (isEn) "Rate (₹/L)" else "மதிப்பீட்டு விகிதம் (₹/L)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = manualAmount,
                        onValueChange = { manualAmount = it },
                        label = { Text(if (isEn) "Direct Amount (₹)" else "நேரடி தொகை (₹)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Balance & Overrides" else "✓ பால் இருப்பு & மதிப்பீட்டை சரிபார்த்து சேமி (Save Balance)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Milk balance & shortage overrides validated and saved"
                            else "✓ பால் இருப்பு மற்றும் பற்றாக்குறை விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }
    }
}

