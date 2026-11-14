package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.DeductionClass
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.domain.model.UnionDeductionItem
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun UnionAccountScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val union = projectData.unionData
    val grossUnionSales = projectData.milkData.unionSaleGrossAmountBD()

    var openingReceivable by remember(union) { mutableStateOf(union.openingReceivable) }
    var paymentsReceived by remember(union) { mutableStateOf(union.paymentsReceived) }
    val deductions = remember(union) { union.deductions.toMutableStateList() }

    var showAddDialog by remember { mutableStateOf(false) }
    var newDedNameTa by remember { mutableStateOf("") }
    var newDedNameEn by remember { mutableStateOf("") }
    var newDedAmount by remember { mutableStateOf("0.00") }
    var newDedClass by remember { mutableStateOf(DeductionClass.A_GOODS) }
    var newDedIsAddition by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updateUnionData(
            union.copy(
                openingReceivable = openingReceivable,
                paymentsReceived = paymentsReceived,
                deductions = deductions.toList()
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
            titleTa = "ஒன்றியக் கணக்கு மற்றும் பிடித்தங்கள் (Union Account)",
            titleEn = "Track Union gross sales, bill deductions, bank realization, and closing receivable"
        )

        // Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ஒன்றிய இருப்பு ஒப்புரவு சுருக்கம் (Summary)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontFamily = TamilFontFamily
                )
                Text("மொத்த விற்பனை (Gross Sales): ₹ ${MoneyUtils.format(grossUnionSales)}", fontSize = 12.sp)
                Text("மொத்த பிடித்தங்கள் (Deductions): ₹ ${MoneyUtils.format(union.totalDeductionsBD())}", fontSize = 12.sp)
                Text(
                    text = "நிகர பில் தொகை (Net Bill): ₹ ${MoneyUtils.format(union.netBillBD(grossUnionSales))}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "இறுதி வரவேண்டிய நிலுவை (Closing Receivable): ₹ ${MoneyUtils.format(union.closingReceivableBD(grossUnionSales))}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = BalanceGreen
                )
            }
        }

        // Opening & Received Inputs
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MoneyInputField(
                    labelEn = "Opening Union Receivable (from Debtors Schedule)",
                    labelTa = "தொடக்க ஒன்றிய நிலுவை (வரவேண்டியது)",
                    value = openingReceivable,
                    onValueChange = { openingReceivable = it; saveChanges() }
                )
                MoneyInputField(
                    labelEn = "Union Payments Received (Realized into Bank)",
                    labelTa = "வங்கியில் பெறப்பட்ட ஒன்றிய தொகை",
                    value = paymentsReceived,
                    onValueChange = { paymentsReceived = it; saveChanges() }
                )
            }
        }

        // Deductions List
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
                    Column {
                        Text(
                            text = "ஒன்றிய பில் பிடித்தங்கள் (Deductions)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = TamilFontFamily
                        )
                        Text(
                            text = "Class A: Goods | B: Recoveries | C: Advance | D: Tax | E: Incentive",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Deduction")
                    }
                }

                deductions.forEachIndexed { index, ded ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ded.nameTa,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = TamilFontFamily
                                )
                                Text(
                                    text = "${ded.nameEn} • [${ded.deductionClass.name.take(7)}]",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                            MoneyInputField(
                                labelEn = if (ded.isAddition) "Addition (+)" else "Deduction (-)",
                                labelTa = if (ded.isAddition) "கூடுதல் (+)" else "பிடித்தம் (-)",
                                value = ded.amount,
                                onValueChange = { newVal ->
                                    deductions[index] = ded.copy(amount = newVal)
                                    saveChanges()
                                },
                                modifier = Modifier.width(170.dp)
                            )
                        }

                        // Resold at cost toggle for Class A
                        if (ded.deductionClass == DeductionClass.A_GOODS) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = ded.resoldToMembersAtCost,
                                    onCheckedChange = { checked ->
                                        deductions[index] = ded.copy(resoldToMembersAtCost = checked)
                                        saveChanges()
                                    }
                                )
                                Text(
                                    text = "உறுப்பினர்களுக்கு அடக்கவிலையில் வழங்கியது (Resold to members at cost)",
                                    fontSize = 10.5.sp,
                                    fontFamily = TamilFontFamily
                                )
                            }
                        }
                        Divider(modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }

    // Add Deduction Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("புதிய பிடித்தம் (Add Union Deduction)", fontFamily = TamilFontFamily) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newDedNameTa,
                        onValueChange = { newDedNameTa = it },
                        label = { Text("பெயர் (தமிழ்)", fontFamily = TamilFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDedNameEn,
                        onValueChange = { newDedNameEn = it },
                        label = { Text("Name (English)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    MoneyInputField(
                        labelEn = "Amount",
                        labelTa = "தொகை",
                        value = newDedAmount,
                        onValueChange = { newDedAmount = it }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = newDedIsAddition,
                            onCheckedChange = { newDedIsAddition = it }
                        )
                        Text("பில்லில் சேர்க்க வேண்டிய தொகை (Addition to Bill e.g. Incentive)", fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newDedNameTa.isNotBlank() || newDedNameEn.isNotBlank()) {
                        val newDed = UnionDeductionItem(
                            id = "UD_${System.currentTimeMillis()}",
                            nameEn = newDedNameEn.ifBlank { newDedNameTa },
                            nameTa = newDedNameTa.ifBlank { newDedNameEn },
                            amount = newDedAmount,
                            deductionClass = newDedClass,
                            isAddition = newDedIsAddition
                        )
                        deductions.add(newDed)
                        saveChanges()
                    }
                    showAddDialog = false
                }) {
                    Text("சேர் (Add)", fontFamily = TamilFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("ரத்து (Cancel)", fontFamily = TamilFontFamily)
                }
            }
        )
    }
}

