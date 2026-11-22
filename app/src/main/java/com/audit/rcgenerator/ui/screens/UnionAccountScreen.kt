package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.DeductionClass
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.domain.model.UnionDeductionItem
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SavedHeadDropdownSelector
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.components.SectionSaveButton
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.ErrorRed
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel
import java.math.BigDecimal

@Composable
fun UnionAccountScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val union = projectData.unionData
    val autoGrossMilk = projectData.milkData.unionSaleGrossAmountBD()

    var prevGross by remember(union) { mutableStateOf(union.prevGrossBD().toPlainString()) }
    val prevDeductions = remember(union) { union.prevDeductions.toMutableStateList() }
    var prevAddAmount by remember(union) { mutableStateOf(union.prevAddAmount) }

    var currGross by remember(union) {
        val g = union.currGrossBD(autoGrossMilk)
        mutableStateOf(if (g.compareTo(BigDecimal.ZERO) != 0) g.toPlainString() else autoGrossMilk.toPlainString())
    }
    val currDeductions = remember(union) { union.activeCurrDeductions().toMutableStateList() }
    var currAddAmount by remember(union) { mutableStateOf(union.currAddAmount) }

    var closingGrossDue by remember(union) { mutableStateOf(union.closingGrossDue) }
    val closingDeductions = remember(union) { union.closingDeductions.toMutableStateList() }
    var closingAddAmount by remember(union) { mutableStateOf(union.closingAddAmount) }

    var actualBankReceived by remember(union) { mutableStateOf(union.actualBankReceivedBD().toPlainString()) }

    // Dialog for adding custom deduction or addition
    var showAddDialog by remember { mutableStateOf(false) }
    var addTargetSection by remember { mutableStateOf("CURR") } // "PREV", "CURR", "CLOSING"
    var newDedNameEn by remember { mutableStateOf("") }
    var newDedNameTa by remember { mutableStateOf("") }
    var newDedAmount by remember { mutableStateOf("0.00") }
    var newDedClass by remember { mutableStateOf(DeductionClass.A_GOODS) }
    var newDedIsAddition by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updateUnionData(
            union.copy(
                prevGross = prevGross,
                prevDeductions = prevDeductions.toList(),
                prevAddAmount = prevAddAmount,
                currGross = currGross,
                currDeductions = currDeductions.toList(),
                currAddAmount = currAddAmount,
                closingGrossDue = closingGrossDue,
                closingDeductions = closingDeductions.toList(),
                closingAddAmount = closingAddAmount,
                actualBankReceived = actualBankReceived,
                openingReceivable = prevGross,
                deductions = currDeductions.toList(),
                paymentsReceived = actualBankReceived
            )
        )
    }

    // Calculations for live display: Net = Gross - Deductions + Add_Amount
    val prevNet = remember(prevGross, prevDeductions.toList(), prevAddAmount) {
        val g = MoneyUtils.of(prevGross)
        var d = BigDecimal.ZERO
        var a = MoneyUtils.of(prevAddAmount)
        for (item in prevDeductions) {
            if (item.isAddition) a = a.add(item.amountBD()) else d = d.add(item.amountBD())
        }
        g.subtract(d).add(a).setScale(2)
    }

    val currNet = remember(currGross, currDeductions.toList(), currAddAmount) {
        val g = MoneyUtils.of(currGross)
        var d = BigDecimal.ZERO
        var a = MoneyUtils.of(currAddAmount)
        for (item in currDeductions) {
            if (item.isAddition) a = a.add(item.amountBD()) else d = d.add(item.amountBD())
        }
        g.subtract(d).add(a).setScale(2)
    }

    val closingNet = remember(closingGrossDue, closingDeductions.toList(), closingAddAmount) {
        val g = MoneyUtils.of(closingGrossDue)
        var d = BigDecimal.ZERO
        var a = MoneyUtils.of(closingAddAmount)
        for (item in closingDeductions) {
            if (item.isAddition) a = a.add(item.amountBD()) else d = d.add(item.amountBD())
        }
        g.subtract(d).add(a).setScale(2)
    }

    val expectedBankReceipt = remember(prevNet, currNet, closingNet) {
        prevNet.add(currNet).subtract(closingNet).setScale(2)
    }

    val variance = remember(actualBankReceived, expectedBankReceipt) {
        MoneyUtils.of(actualBankReceived).subtract(expectedBankReceipt).setScale(2)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            titleTa = "ஒன்றியக் கணக்கு மற்றும் பிடித்தங்கள் (Union Account)",
            titleEn = "Track Union gross sales, itemized deductions, net dues, and bank reconciliation",
            isEn = isEn
        )

        // Final Bank Reconciliation Summary (Top Highlight)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEn) "Final Bank Reconciliation Summary" else "ஒன்றிய வங்கி வரவு சுருக்கம் (Bank Reconciliation)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = "Expected_Bank_Receipt = Prev_Net + Curr_Net - Closing_Net",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )
                HorizontalDivider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "Prev_Net:" else "சென்ற ஆண்டு நிகர நிலுவை (Prev Net):", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                    Text("₹ ${MoneyUtils.format(prevNet)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "(+) Curr_Net:" else "(+) நடப்பு ஆண்டு நிகர விற்பனை (Curr Net):", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                    Text("₹ ${MoneyUtils.format(currNet)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "(-) Closing_Net:" else "(-) ஆண்டு இறுதி நிகர நிலுவை (Closing Net):", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                    Text("₹ ${MoneyUtils.format(closingNet)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Expected Bank Receipt:" else "எதிர்பார்க்கப்படும் வங்கி வரவு:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Text(
                        text = "₹ ${MoneyUtils.format(expectedBankReceipt)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                MoneyInputField(
                    labelEn = "Actual Bank Received (Passbook Realization)",
                    labelTa = "வங்கி பாஸ்புக்கில் வரவு வைக்கப்பட்ட உண்மைத் தொகை",
                    value = actualBankReceived,
                    onValueChange = { actualBankReceived = it; saveChanges() }
                )

                // Variance Indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (variance.compareTo(BigDecimal.ZERO) == 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (variance.compareTo(BigDecimal.ZERO) == 0) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (variance.compareTo(BigDecimal.ZERO) == 0) BalanceGreen else ErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                variance.compareTo(BigDecimal.ZERO) == 0 -> if (isEn) "Matched with Bank (No Variance)" else "வங்கி வரவுடன் துல்லியமாகப் பொருந்துகிறது"
                                variance > BigDecimal.ZERO -> if (isEn) "Surplus Variance (+)" else "உபரி வரவு வேறுபாடு (+)"
                                else -> if (isEn) "Shortfall Variance (-)" else "குறைவு வரவு வேறுபாடு (-)"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (variance.compareTo(BigDecimal.ZERO) == 0) BalanceGreen else ErrorRed,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                    }
                    Text(
                        text = "₹ ${MoneyUtils.format(variance.abs())}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (variance.compareTo(BigDecimal.ZERO) == 0) BalanceGreen else ErrorRed
                    )
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Bank Reconciliation" else "✓ வங்கி வரவு & ஒப்புரவை சரிபார்த்து சேமி (Save Bank Rec)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Union bank reconciliation summary validated and saved"
                            else "✓ ஒன்றிய வங்கி வரவு ஒப்புரவு விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Section B: Previous Year Receivables
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = if (isEn) "Section B: Previous Year Receivables" else "பிரிவு B: சென்ற ஆண்டு ஒன்றிய நிலுவை (Previous Year)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = "Prev_Net = Prev_Gross - Sum(Prev_Deductions) + Prev_Add_Amount",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(
                            onClick = {
                                addTargetSection = "PREV"
                                newDedNameEn = ""
                                newDedNameTa = ""
                                newDedAmount = "0.00"
                                newDedIsAddition = false
                                showAddDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(if (isEn) "Deduction" else "பிடித்தம்", fontSize = 11.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        }
                        OutlinedButton(
                            onClick = {
                                addTargetSection = "PREV"
                                newDedNameEn = ""
                                newDedNameTa = ""
                                newDedAmount = "0.00"
                                newDedIsAddition = true
                                showAddDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(if (isEn) "+ Add Amount" else "+ சேர்த்த தொகை", fontSize = 11.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        }
                    }
                }

                MoneyInputField(
                    labelEn = "Prev_Gross: Gross receivable carried forward",
                    labelTa = "சென்ற ஆண்டிலிருந்து எடுத்துவரப்பட்ட மொத்த நிலுவை",
                    value = prevGross,
                    onValueChange = { prevGross = it; saveChanges() }
                )

                MoneyInputField(
                    labelEn = "Prev_Add_Amount: Additional amount added to Net",
                    labelTa = "சென்ற ஆண்டு கூடுதல் சேர்த்த தொகை (Prev Add Amount)",
                    value = prevAddAmount,
                    onValueChange = { prevAddAmount = it; saveChanges() }
                )

                if (prevDeductions.isNotEmpty()) {
                    Text(
                        text = if (isEn) "Itemized Deductions against Previous Year:" else "சென்ற ஆண்டு நிலுவை மீதான பிடித்தங்கள்:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    )
                    prevDeductions.forEachIndexed { index, ded ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MoneyInputField(
                                labelEn = ded.nameEn,
                                labelTa = ded.nameTa,
                                value = ded.amount,
                                onValueChange = { newVal ->
                                    prevDeductions[index] = ded.copy(amount = newVal)
                                    saveChanges()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                prevDeductions.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F8E9), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Prev_Net (Calculated):" else "சென்ற ஆண்டு நிகர நிலுவை (Prev_Net):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Text("₹ ${MoneyUtils.format(prevNet)}", fontWeight = FontWeight.Bold, color = BalanceGreen, fontSize = 13.sp)
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Section B" else "✓ பிரிவு B: சென்ற ஆண்டு நிலுவையை சரிபார்த்து சேமி (Save Section B)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Section B (Previous Year Receivables) validated and saved"
                            else "✓ பிரிவு B (சென்ற ஆண்டு நிலுவை) சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Section C: Current Year Receivables
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = if (isEn) "Section C: Current Year Receivables" else "பிரிவு C: நடப்பு ஆண்டு ஒன்றிய விற்பனை & பிடித்தங்கள்",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = "Curr_Net = Curr_Gross - Sum(Curr_Deductions) + Curr_Add_Amount",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(
                            onClick = {
                                addTargetSection = "CURR"
                                newDedNameEn = ""
                                newDedNameTa = ""
                                newDedAmount = "0.00"
                                newDedIsAddition = false
                                showAddDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(if (isEn) "Deduction" else "பிடித்தம்", fontSize = 11.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        }
                        OutlinedButton(
                            onClick = {
                                addTargetSection = "CURR"
                                newDedNameEn = ""
                                newDedNameTa = ""
                                newDedAmount = "0.00"
                                newDedIsAddition = true
                                showAddDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(if (isEn) "+ Add Amount" else "+ சேர்த்த தொகை", fontSize = 11.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        }
                    }
                }

                MoneyInputField(
                    labelEn = "Curr_Gross: Gross sales generated in Current Year",
                    labelTa = "நடப்பு ஆண்டு மொத்த ஒன்றிய பால் விற்பனை (Curr_Gross)",
                    value = currGross,
                    onValueChange = { currGross = it; saveChanges() }
                )

                MoneyInputField(
                    labelEn = "Curr_Add_Amount: Additional amounts / Incentives added to Net",
                    labelTa = "நடப்பு ஆண்டு கூடுதல் சேர்த்த தொகை (Curr Add Amount)",
                    value = currAddAmount,
                    onValueChange = { currAddAmount = it; saveChanges() }
                )

                Text(
                    text = if (isEn) "Current Year Deductions:" else "நடப்பு ஆண்டு பிடித்தங்கள்:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.DarkGray
                )

                currDeductions.forEachIndexed { index, ded ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoneyInputField(
                            labelEn = ded.nameEn,
                            labelTa = ded.nameTa,
                            value = ded.amount,
                            onValueChange = { newVal ->
                                currDeductions[index] = ded.copy(amount = newVal)
                                saveChanges()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (ded.isCustom) {
                            IconButton(onClick = {
                                currDeductions.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F8E9), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Curr_Net (Calculated):" else "நடப்பு ஆண்டு நிகர பில் (Curr_Net):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Text("₹ ${MoneyUtils.format(currNet)}", fontWeight = FontWeight.Bold, color = BalanceGreen, fontSize = 13.sp)
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Section C" else "✓ பிரிவு C: நடப்பு ஆண்டு ஒன்றிய கணக்கை சரிபார்த்து சேமி (Save Section C)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Section C (Current Year Receivables) validated and saved"
                            else "✓ பிரிவு C (நடப்பு ஆண்டு விற்பனை/பிடித்தங்கள்) சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Section D: Closing Pending Dues (Carry Forward to Next Year)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = if (isEn) "Section D: Closing Pending Dues" else "பிரிவு D: ஆண்டு இறுதி நிலுவை (Closing Pending Dues)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = "Closing_Net = Closing_Gross_Due - Sum(Closing_Deductions) + Closing_Add_Amount",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(
                            onClick = {
                                addTargetSection = "CLOSING"
                                newDedNameEn = ""
                                newDedNameTa = ""
                                newDedAmount = "0.00"
                                newDedIsAddition = false
                                showAddDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(if (isEn) "Deduction" else "பிடித்தம்", fontSize = 11.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        }
                        OutlinedButton(
                            onClick = {
                                addTargetSection = "CLOSING"
                                newDedNameEn = ""
                                newDedNameTa = ""
                                newDedAmount = "0.00"
                                newDedIsAddition = true
                                showAddDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(if (isEn) "+ Add Amount" else "+ சேர்த்த தொகை", fontSize = 11.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        }
                    }
                }

                MoneyInputField(
                    labelEn = "Closing_Gross_Due: Unpaid gross remaining at year end",
                    labelTa = "ஆண்டு இறுதியில் வழங்கப்படாமல் உள்ள மொத்த நிலுவை",
                    value = closingGrossDue,
                    onValueChange = { closingGrossDue = it; saveChanges() }
                )

                MoneyInputField(
                    labelEn = "Closing_Add_Amount: Additional amount added to Net",
                    labelTa = "ஆண்டு இறுதி கூடுதல் சேர்த்த தொகை (Closing Add Amount)",
                    value = closingAddAmount,
                    onValueChange = { closingAddAmount = it; saveChanges() }
                )

                if (closingDeductions.isNotEmpty()) {
                    Text(
                        text = if (isEn) "Deductions applicable to Pending Due:" else "நிலுவை மீதான பிடித்தங்கள்:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    )
                    closingDeductions.forEachIndexed { index, ded ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MoneyInputField(
                                labelEn = ded.nameEn,
                                labelTa = ded.nameTa,
                                value = ded.amount,
                                onValueChange = { newVal ->
                                    closingDeductions[index] = ded.copy(amount = newVal)
                                    saveChanges()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                closingDeductions.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F8E9), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Closing_Net_Receivable (Calculated):" else "அடுத்த ஆண்டுக்கு செல்லும் நிகர நிலுவை (Closing_Net):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Text("₹ ${MoneyUtils.format(closingNet)}", fontWeight = FontWeight.Bold, color = BalanceGreen, fontSize = 13.sp)
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Section D" else "✓ பிரிவு D: இறுதி நிலுவையை சரிபார்த்து சேமி (Save Section D)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Section D (Closing Pending Dues) validated and saved"
                            else "✓ பிரிவு D (இறுதி நிலுவை & பிடித்தங்கள்) சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }
    }

    // Add Custom Deduction / Addition Dialog
    if (showAddDialog) {
        val savedHeads = remember(projectData) { projectData.getSavedDebtorAndCreditorHeads() }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = when (addTargetSection) {
                        "PREV" -> if (newDedIsAddition) (if (isEn) "Add Addition (Previous Year)" else "சென்ற ஆண்டு சேர்த்த தொகை") else (if (isEn) "Add Deduction (Previous Year)" else "சென்ற ஆண்டு நிலுவை பிடித்தம்")
                        "CLOSING" -> if (newDedIsAddition) (if (isEn) "Add Addition (Closing Pending)" else "இறுதி நிலுவை சேர்த்த தொகை") else (if (isEn) "Add Deduction (Closing Pending)" else "இறுதி நிலுவை பிடித்தம்")
                        else -> if (newDedIsAddition) (if (isEn) "Add Addition (Current Year)" else "நடப்பு ஆண்டு சேர்த்த தொகை") else (if (isEn) "Add Deduction / Other (Current Year)" else "கூடுதல் ஒன்றிய பிடித்தம் (Others)")
                    },
                    fontFamily = if (isEn) null else TamilFontFamily
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SavedHeadDropdownSelector(
                        heads = savedHeads,
                        selectedHeadName = newDedNameEn.ifBlank { newDedNameTa },
                        onHeadSelected = { selected ->
                            newDedNameEn = selected.nameEn
                            newDedNameTa = selected.nameTa
                            newDedClass = selected.defaultClass
                        },
                        label = if (isEn) "Select from Saved Sundry Heads (Optional)" else "சேமிக்கப்பட்ட கணக்கு தலைப்புகளில் இருந்து தேர்வு செய்க",
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newDedNameEn,
                        onValueChange = { newDedNameEn = it },
                        label = { Text("Head Name (English)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDedNameTa,
                        onValueChange = { newDedNameTa = it },
                        label = { Text("தலைப்பு பெயர் (தமிழ்)", fontFamily = TamilFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    MoneyInputField(
                        labelEn = "Amount",
                        labelTa = "தொகை",
                        value = newDedAmount,
                        onValueChange = { newDedAmount = it }
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = newDedIsAddition,
                            onCheckedChange = { newDedIsAddition = it }
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isEn) "Is Add Amount (+ Added to Net)" else "கூடுதல் சேர்த்த தொகை (+ நிகர தொகையுடன் கூட்டப்படும்)",
                            fontSize = 12.sp,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newDedNameTa.isNotBlank() || newDedNameEn.isNotBlank()) {
                        val newEntry = UnionDeductionItem(
                            id = "UD_CUSTOM_${System.currentTimeMillis()}",
                            nameEn = newDedNameEn.ifBlank { newDedNameTa },
                            nameTa = newDedNameTa.ifBlank { newDedNameEn },
                            amount = newDedAmount,
                            deductionClass = newDedClass,
                            isAddition = newDedIsAddition,
                            isCustom = true
                        )
                        when (addTargetSection) {
                            "PREV" -> prevDeductions.add(newEntry)
                            "CLOSING" -> closingDeductions.add(newEntry)
                            else -> currDeductions.add(newEntry)
                        }
                        saveChanges()
                    }
                    showAddDialog = false
                }) {
                    Text(if (isEn) "Add" else "சேர் (Add)", fontFamily = if (isEn) null else TamilFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(if (isEn) "Cancel" else "ரத்து (Cancel)", fontFamily = if (isEn) null else TamilFontFamily)
                }
            }
        )
    }
}
