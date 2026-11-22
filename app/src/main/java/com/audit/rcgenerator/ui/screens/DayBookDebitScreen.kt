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
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.HeadEntry
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SavedHeadDropdownSelector
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.components.SectionSaveButton
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun DayBookDebitScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val debit = projectData.dayBookDebit

    var auditFees by remember(debit) { mutableStateOf(debit.auditFees) }
    var cashDeposits by remember(debit) { mutableStateOf(debit.bankCashDepositsContra) }

    val tradeExpenses = remember(debit) { debit.tradeExpenses.toMutableStateList() }
    val ecExpenses = remember(debit) { debit.ecExpenses.toMutableStateList() }
    val debtorPayments = remember(debit) { debit.debtorPayments.toMutableStateList() }
    val creditorPayments = remember(debit) { debit.creditorPayments.toMutableStateList() }

    var showAddDialog by remember { mutableStateOf(false) }
    var addTargetCategory by remember { mutableStateOf("TRADE") } // "TRADE", "EC", "DEBTOR", "CREDITOR"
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
            .imePadding()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            titleTa = "நாள் குறிப்பேடு - பகுதி 2: பற்று / செலவு பக்கம் (Day Book Debit)",
            titleEn = "Enter annual totals for trade expenses, E&C expenses, audit fees, debtor/creditor disbursements, and contra",
            isEn = isEn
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
                    Column {
                        Text(
                            text = if (isEn) "1. Trade Expenses" else "1. வியாபாரச் செலவுகள் (Trade Expenses)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = if (isEn) "Posts to Payments Line 1" else "Payments வரிசை 1-ல் சேரும்",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Button(
                        onClick = {
                            addTargetCategory = "TRADE"
                            newHeadNameEn = ""
                            newHeadNameTa = ""
                            newHeadAmount = "0.00"
                            showAddDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEn) "Add Other" else "கூடுதல் இனம்", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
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

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Trade Expenses" else "✓ வியாபாரச் செலவுகளை சரிபார்த்து சேமி (Save Trade Exp)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Trade expenses validated and saved"
                            else "✓ வியாபாரச் செலவுகள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Part 2(b): E&C Expenses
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
                            text = if (isEn) "2. Establishment & Contingencies" else "2. நிர்வாக மற்றும் இதர செலவுகள் (Establishment & Contingencies)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = if (isEn) "Posts to Payments Line 2" else "Payments வரிசை 2-ல் சேரும்",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Button(
                        onClick = {
                            addTargetCategory = "EC"
                            newHeadNameEn = ""
                            newHeadNameTa = ""
                            newHeadAmount = "0.00"
                            showAddDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEn) "Add Other" else "கூடுதல் இனம்", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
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

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate E&C Expenses" else "✓ நிர்வாகச் செலவுகளை சரிபார்த்து சேமி (Save E&C Exp)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Establishment & contingency expenses validated and saved"
                            else "✓ நிர்வாக மற்றும் இதர செலவுகள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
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
                    text = if (isEn) "3. Audit Fees" else "3. தணிக்கைக் கட்டணம் (Audit Fees)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = if (isEn) "Separate line item in Payments side (as per standard audit statement)" else "Payments பக்கத்தில் தனி வரியாக தணிக்கைக் கட்டணம் வரும்",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                MoneyInputField(
                    labelEn = "Audit Fees",
                    labelTa = "தணிக்கைக் கட்டணம்",
                    value = auditFees,
                    onValueChange = { auditFees = it }
                )

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Audit Fees" else "✓ தணிக்கைக் கட்டணத்தை சரிபார்த்து சேமி (Save Audit Fees)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Audit fees validated and saved"
                            else "✓ தணிக்கைக் கட்டணம் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Part 2(c): Paid items of Sundry Debtors (Payments 5a)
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
                            text = if (isEn) "4. Sundry Debtors Disbursements" else "4. வரவேண்டிய இனங்கள் வழங்கல் (Sundry Debtors Disbursements)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = if (isEn) "Posts to Payments 5a (Increases Debtors)" else "Payments 5a-ல் சேரும் (வரவேண்டியவை கூடும்)",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Button(
                        onClick = {
                            addTargetCategory = "DEBTOR"
                            newHeadNameEn = ""
                            newHeadNameTa = ""
                            newHeadAmount = "0.00"
                            showAddDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEn) "Add Other" else "கூடுதல் இனம்", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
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

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Debtor Disbursements" else "✓ வரவேண்டிய இனங்கள் வழங்கலை சரிபார்த்து சேமி (Save Debtors Paid)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Debtor disbursements validated and saved"
                            else "✓ வரவேண்டிய இனங்கள் வழங்கல் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Part 2(d): Paid items of Sundry Creditors (Payments 5b)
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
                            text = if (isEn) "5. Sundry Creditors Payments" else "5. கொடுபட வேண்டியது வழங்கல் (Sundry Creditors Payments)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = if (isEn) "Posts to Payments 5b (Reduces Creditors)" else "Payments 5b-ல் சேரும் (கொடுபட வேண்டியவை குறையும்)",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Button(
                        onClick = {
                            addTargetCategory = "CREDITOR"
                            newHeadNameEn = ""
                            newHeadNameTa = ""
                            newHeadAmount = "0.00"
                            showAddDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEn) "Add Other" else "கூடுதல் இனம்", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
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

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Creditor Payments" else "✓ கொடுபட வேண்டியவை வழங்கலை சரிபார்த்து சேமி (Save Creditors Paid)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Creditor payments validated and saved"
                            else "✓ கொடுபட வேண்டியவை வழங்கல் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Part 2(e): Contra Entry - Bank Direct Cash Deposits
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEn) "6. Direct Cash Deposits to Bank (Contra Entry)" else "6. வங்கி செலுத்தியது (Bank Cash Deposits - Contra)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = if (isEn) "Contra entry - Excluded from R&C totals, verified in Bank & Cash tie-out" else "எதிர் பதிவு - R&C தொகையிலிருந்து விலக்கப்பட்டு, வங்கி & ரொக்க சமரசத்தில் சரிபார்க்கப்படும்",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )
                MoneyInputField(
                    labelEn = "Cash Deposits into Bank (Contra)",
                    labelTa = "வங்கி செலுத்தியது (எதிர் பதிவு)",
                    value = cashDeposits,
                    onValueChange = { cashDeposits = it }
                )

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Cash Deposits Contra" else "✓ வங்கி செலுத்தியதை சரிபார்த்து சேமி (Save Cash Deposit)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Cash deposits contra validated and saved"
                            else "✓ வங்கி செலுத்தியது (எதிர் பதிவு) சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }
    }

    // Add Custom Head Dialog
    if (showAddDialog) {
        val savedHeads = remember(projectData) { projectData.getSavedDebtorAndCreditorHeads() }
        val filteredHeads = when (addTargetCategory) {
            "DEBTOR" -> savedHeads.filter { it.isDebtor }
            "CREDITOR" -> savedHeads.filter { !it.isDebtor }
            else -> savedHeads
        }
        val dialogTitle = when (addTargetCategory) {
            "TRADE" -> if (isEn) "Add Other Trade Expense" else "கூடுதல் வியாபாரச் செலவு இனம்"
            "EC" -> if (isEn) "Add Other E&C Expense" else "கூடுதல் நிர்வாகச் செலவு இனம்"
            "DEBTOR" -> if (isEn) "Add Other Debtor Paid Head" else "கூடுதல் வரவேண்டிய இனம் (வழங்கல்)"
            else -> if (isEn) "Add Other Creditor Paid Head" else "கூடுதல் கொடுபட வேண்டிய இனம் (வழங்கல்)"
        }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(text = dialogTitle, fontFamily = if (isEn) null else TamilFontFamily)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SavedHeadDropdownSelector(
                        heads = filteredHeads,
                        selectedHeadName = newHeadNameEn.ifBlank { newHeadNameTa },
                        onHeadSelected = { selected ->
                            newHeadNameEn = selected.nameEn
                            newHeadNameTa = selected.nameTa
                        },
                        label = if (isEn) "Select from Saved Sundry Heads (Optional)" else "சேமிக்கப்பட்ட கணக்கு தலைப்புகளில் இருந்து தேர்வு செய்க",
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newHeadNameEn,
                        onValueChange = { newHeadNameEn = it },
                        label = { Text("Head Name (English)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newHeadNameTa,
                        onValueChange = { newHeadNameTa = it },
                        label = { Text("தலைப்பு பெயர் (தமிழ்)", fontFamily = TamilFontFamily) },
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
                                else -> "Payments 5b"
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
