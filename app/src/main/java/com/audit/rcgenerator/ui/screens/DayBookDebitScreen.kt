package com.audit.rcgenerator.ui.screens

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
import com.audit.rcgenerator.domain.model.HeadEntry
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun DayBookDebitScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val debit = projectData.dayBookDebit

    var auditFees by remember(debit) { mutableStateOf(debit.auditFees) }
    var cashDeposits by remember(debit) { mutableStateOf(debit.bankCashDepositsContra) }

    val tradeExpenses = remember(debit) { debit.tradeExpenses.toMutableStateList() }
    val ecExpenses = remember(debit) { debit.ecExpenses.toMutableStateList() }
    val debtorPayments = remember(debit) { debit.debtorPayments.toMutableStateList() }
    val creditorPayments = remember(debit) { debit.creditorPayments.toMutableStateList() }

    var showAddDialog by remember { mutableStateOf(false) }
    var addTargetCategory by remember { mutableStateOf("EC") } // "TRADE", "EC", "DEBTOR", "CREDITOR"
    var newHeadNameEn by remember { mutableStateOf("") }
    var newHeadNameTa by remember { mutableStateOf("") }
    var newHeadAmount by remember { mutableStateOf("0.00") }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updateDayBookDebit(
            debit.copy(
                auditFees = auditFees,
                bankCashDepositsContra = cashDeposits,
                tradeExpenses = tradeExpenses.toList(),
                ecExpenses = ecExpenses.toList(),
                debtorPayments = debtorPayments.toList(),
                creditorPayments = creditorPayments.toList()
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
            titleTa = "நாள் குறிப்பேடு - பகுதி 2: பற்று / செலவு பக்கம் (Day Book Debit)",
            titleEn = "Enter annual totals for trade expenses, E&C expenses, audit fees, debtor/creditor disbursements, and contra"
        )

        // Part 2(a): Trade Expenses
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
                    Text(
                        text = "1. வியாபாரச் செலவுகள் (Trade Expenses)",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = TamilFontFamily
                    )
                    IconButton(onClick = {
                        addTargetCategory = "TRADE"
                        newHeadNameEn = ""
                        newHeadNameTa = ""
                        newHeadAmount = "0.00"
                        showAddDialog = true
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    }
                }

                tradeExpenses.forEachIndexed { index, head ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoneyInputField(
                            labelEn = head.nameEn,
                            labelTa = head.nameTa,
                            value = head.amount,
                            onValueChange = { newVal ->
                                tradeExpenses[index] = head.copy(amount = newVal)
                                saveChanges()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (head.isCustom) {
                            IconButton(onClick = {
                                tradeExpenses.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        // Part 2(a): E&C Expenses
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
                    Text(
                        text = "2. நிர்வாக மற்றும் இதர செலவுகள் (Establishment & Contingencies)",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = TamilFontFamily
                    )
                    IconButton(onClick = {
                        addTargetCategory = "EC"
                        newHeadNameEn = ""
                        newHeadNameTa = ""
                        newHeadAmount = "0.00"
                        showAddDialog = true
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    }
                }

                ecExpenses.forEachIndexed { index, head ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoneyInputField(
                            labelEn = head.nameEn,
                            labelTa = head.nameTa,
                            value = head.amount,
                            onValueChange = { newVal ->
                                ecExpenses[index] = head.copy(amount = newVal)
                                saveChanges()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (head.isCustom) {
                            IconButton(onClick = {
                                ecExpenses.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        // Audit Fees Card (Separate Line)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "3. தணிக்கைக் கட்டணம் (Audit Fees)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                Text(
                    text = "Separate line item in Payments side (as per standard audit statement)",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                MoneyInputField(
                    labelEn = "Audit Fees",
                    labelTa = "தணிக்கைக் கட்டணம்",
                    value = auditFees,
                    onValueChange = { auditFees = it; saveChanges() }
                )
            }
        }

        // Part 2(b): Paid items of Sundry Debtors (Payments 5a)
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
                            text = "4. வரவேண்டிய இனங்கள் வழங்கல் (Sundry Debtors Disbursements)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = TamilFontFamily
                        )
                        Text(
                            text = "Posts to Payments 5a (Increases Debtors)",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = {
                        addTargetCategory = "DEBTOR"
                        newHeadNameEn = ""
                        newHeadNameTa = ""
                        newHeadAmount = "0.00"
                        showAddDialog = true
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    }
                }

                debtorPayments.forEachIndexed { index, head ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoneyInputField(
                            labelEn = head.nameEn,
                            labelTa = head.nameTa,
                            value = head.amount,
                            onValueChange = { newVal ->
                                debtorPayments[index] = head.copy(amount = newVal)
                                saveChanges()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (head.isCustom) {
                            IconButton(onClick = {
                                debtorPayments.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        // Part 2(c): Paid items of Sundry Creditors (Payments 5b)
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
                            text = "5. கொடுபட வேண்டியது வழங்கல் (Sundry Creditors Payments)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = TamilFontFamily
                        )
                        Text(
                            text = "Posts to Payments 5b (Reduces Creditors)",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = {
                        addTargetCategory = "CREDITOR"
                        newHeadNameEn = ""
                        newHeadNameTa = ""
                        newHeadAmount = "0.00"
                        showAddDialog = true
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    }
                }

                creditorPayments.forEachIndexed { index, head ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoneyInputField(
                            labelEn = head.nameEn,
                            labelTa = head.nameTa,
                            value = head.amount,
                            onValueChange = { newVal ->
                                creditorPayments[index] = head.copy(amount = newVal)
                                saveChanges()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (head.isCustom) {
                            IconButton(onClick = {
                                creditorPayments.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        // Part 2(d): Contra Entry - Bank Direct Cash Deposits
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "6. வங்கியில் செலுத்தியது (Cash Deposits - Contra)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                Text(
                    text = "எதிர் பதிவு (Contra entry) - Excluded from R&C lines, verified in Cash & Bank tie-out",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )
                MoneyInputField(
                    labelEn = "Bank Cash Deposits (Contra)",
                    labelTa = "வங்கி கணக்கில் செலுத்தியது",
                    value = cashDeposits,
                    onValueChange = { cashDeposits = it; saveChanges() }
                )
            }
        }
    }

    // Add Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = "புதிய செலவுத் தலைப்பு (${addTargetCategory})",
                    fontFamily = TamilFontFamily
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newHeadNameTa,
                        onValueChange = { newHeadNameTa = it },
                        label = { Text("தலைப்பு பெயர் (தமிழ்)", fontFamily = TamilFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newHeadNameEn,
                        onValueChange = { newHeadNameEn = it },
                        label = { Text("Head Name (English)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    MoneyInputField(
                        labelEn = "Amount",
                        labelTa = "தொகை",
                        value = newHeadAmount,
                        onValueChange = { newHeadAmount = it }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newHeadNameTa.isNotBlank() || newHeadNameEn.isNotBlank()) {
                        val newEntry = HeadEntry(
                            code = "CUSTOM_${System.currentTimeMillis()}",
                            nameEn = newHeadNameEn.ifBlank { newHeadNameTa },
                            nameTa = newHeadNameTa.ifBlank { newHeadNameEn },
                            amount = newHeadAmount,
                            isCustom = true,
                            mappedRcLine = when (addTargetCategory) {
                                "TRADE" -> "Payments 1"
                                "EC" -> "Payments 2"
                                "DEBTOR" -> "Payments 5a"
                                "CREDITOR" -> "Payments 5b"
                                else -> "Payments 2"
                            }
                        )
                        when (addTargetCategory) {
                            "TRADE" -> tradeExpenses.add(newEntry)
                            "EC" -> ecExpenses.add(newEntry)
                            "DEBTOR" -> debtorPayments.add(newEntry)
                            "CREDITOR" -> creditorPayments.add(newEntry)
                        }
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

