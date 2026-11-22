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
import com.audit.rcgenerator.domain.model.AppLanguage
import com.audit.rcgenerator.domain.model.HeadEntry
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SavedHeadDropdownSelector
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.components.SectionSaveButton
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun DayBookCreditScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val credit = projectData.dayBookCredit

    var paisaVaravu by remember(credit) { mutableStateOf(credit.paisaVaravu) }
    var bankWithdrawals by remember(credit) { mutableStateOf(credit.bankWithdrawalsContra) }

    // Lists
    val otherDirectIncomes = remember(credit) { credit.otherDirectIncomes.toMutableStateList() }
    val debtorReceipts = remember(credit) { credit.debtorReceipts.toMutableStateList() }
    val creditorReceipts = remember(credit) { credit.creditorReceipts.toMutableStateList() }

    // Dialog for adding custom head
    var showAddDialog by remember { mutableStateOf(false) }
    var addTargetCategory by remember { mutableStateOf("DIRECT_INCOME") } // "DIRECT_INCOME", "DEBTOR", "CREDITOR"
    var newHeadNameEn by remember { mutableStateOf("") }
    var newHeadNameTa by remember { mutableStateOf("") }
    var newHeadAmount by remember { mutableStateOf("0.00") }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updateDayBookCredit(
            credit.copy(
                paisaVaravu = paisaVaravu,
                otherDirectIncomes = otherDirectIncomes.toList(),
                bankWithdrawalsContra = bankWithdrawals,
                debtorReceipts = debtorReceipts.toList(),
                creditorReceipts = creditorReceipts.toList()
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
            titleTa = "நாள் குறிப்பேடு - பகுதி 1: வரவுப் பக்கம் (Day Book Credit)",
            titleEn = "Enter annual totals for direct incomes, debtor receipts, creditor receipts, and contra",
            isEn = isEn
        )

        // Part 1(a): Direct Incomes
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
                            text = if (isEn) "a. Direct Incomes" else "அ. நேரடி வரவுகள் (Direct Incomes)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = if (isEn) "Posts to Receipts Line 1 (Miscellaneous Income)" else "Receipts வரிசை 1 (இதர வரவுகள்)-ல் சேரும்",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Button(
                        onClick = {
                            addTargetCategory = "DIRECT_INCOME"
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

                // Local sale (auto from milk)
                OutlinedTextField(
                    value = "₹ ${projectData.milkData.localSaleAmount}",
                    onValueChange = {},
                    enabled = false,
                    label = { Text(if (isEn) "Local Milk Sale (Auto from Milk Data)" else "உள்ளூர் விற்பனை (பால் கணக்கிலிருந்து பெறப்பட்டது)", fontFamily = if (isEn) null else TamilFontFamily) },
                    modifier = Modifier.fillMaxWidth()
                )

                MoneyInputField(
                    labelEn = "Paisa Varavu",
                    labelTa = "பைசா வரவு",
                    value = paisaVaravu,
                    onValueChange = { paisaVaravu = it; saveChanges() }
                )

                // Other direct income dynamic items
                if (otherDirectIncomes.isNotEmpty()) {
                    Text(
                        text = if (isEn) "Other Direct Incomes:" else "இதர நேரடி வரவு இனங்கள்:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    )
                    otherDirectIncomes.forEachIndexed { index, head ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MoneyInputField(
                                labelEn = head.nameEn.ifBlank { "Other Income" },
                                labelTa = head.nameTa.ifBlank { "இதர வரவு" },
                                value = head.amount,
                                onValueChange = { newVal ->
                                    otherDirectIncomes[index] = head.copy(amount = newVal)
                                    saveChanges()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                otherDirectIncomes.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Direct Incomes" else "✓ நேரடி வரவுகளை சரிபார்த்து சேமி (Save Direct Incomes)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Direct incomes validated and saved"
                            else "✓ நேரடி வரவுகள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Part 1(b): Sundry Debtors Received items (Receipts 4a)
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
                            text = if (isEn) "b. Sundry Debtors Collections" else "ஆ. வரவேண்டிய இனங்கள் வரவு (Sundry Debtors Collections)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = if (isEn) "Posts to Receipts 4a (Reduces Debtors)" else "Receipts 4a-ல் சேரும் (வரவேண்டியவை குறையும்)",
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

                debtorReceipts.forEachIndexed { index, head ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoneyInputField(
                            labelEn = head.nameEn,
                            labelTa = head.nameTa,
                            value = head.amount,
                            onValueChange = { newVal ->
                                debtorReceipts[index] = head.copy(amount = newVal)
                                saveChanges()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (head.isCustom) {
                            IconButton(onClick = {
                                debtorReceipts.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Debtor Collections" else "✓ கடனாளிகள் வசூலை சரிபார்த்து சேமி (Save Debtor Collections)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Debtor collections validated and saved"
                            else "✓ வரவேண்டிய இனங்கள் வசூல் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Part 1(c): Sundry Creditors Received items (Receipts 4b)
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
                            text = if (isEn) "c. Sundry Creditors Receipts" else "இ. கொடுபட வேண்டியது வரவு (Sundry Creditors Receipts)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = if (isEn) "Posts to Receipts 4b (Increases Creditors)" else "Receipts 4b-ல் சேரும் (கொடுபட வேண்டியவை கூடும்)",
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

                creditorReceipts.forEachIndexed { index, head ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MoneyInputField(
                            labelEn = head.nameEn,
                            labelTa = head.nameTa,
                            value = head.amount,
                            onValueChange = { newVal ->
                                creditorReceipts[index] = head.copy(amount = newVal)
                                saveChanges()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (head.isCustom) {
                            IconButton(onClick = {
                                creditorReceipts.removeAt(index)
                                saveChanges()
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Creditor Receipts" else "✓ கடனீந்தோர் வரவுகளை சரிபார்த்து சேமி (Save Creditors)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Creditor receipts validated and saved"
                            else "✓ கொடுபட வேண்டியவை வரவு சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                        )
                    }
                )
            }
        }

        // Part 1(d): Contra Entry - Bank Withdrawals
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEn) "d. Bank Withdrawals (Contra Entry)" else "ஈ. வங்கி பணம் எடுத்தது (Bank Withdrawals - Contra)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = if (isEn) null else TamilFontFamily
                )
                Text(
                    text = if (isEn) "Contra entry - Excluded from R&C totals, verified in Bank & Cash tie-out" else "எதிர் பதிவு - R&C தொகையிலிருந்து விலக்கப்பட்டு, ரொக்க/வங்கி சமரசத்தில் சரிபார்க்கப்படும்",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )
                MoneyInputField(
                    labelEn = "Bank Withdrawals (Contra)",
                    labelTa = "வங்கி 1 பற்று / பணம் எடுத்தது",
                    value = bankWithdrawals,
                    onValueChange = { bankWithdrawals = it }
                )

                SectionSaveButton(
                    title = if (isEn) "✓ Save & Validate Bank Withdrawals Contra" else "✓ வங்கி பணம் எடுத்ததை சரிபார்த்து சேமி (Save Contra)",
                    onClick = {
                        saveChanges()
                        viewModel.showMessage(
                            if (isEn) "✓ Bank withdrawals contra validated and saved"
                            else "✓ வங்கி பணம் எடுத்தது (எதிர் பதிவு) சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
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
            "DIRECT_INCOME" -> if (isEn) "Add Other Direct Income" else "கூடுதல் நேரடி வரவு இனம்"
            "DEBTOR" -> if (isEn) "Add Other Debtor Collection" else "கூடுதல் வரவேண்டிய இனம் (Debtor)"
            else -> if (isEn) "Add Other Creditor Receipt" else "கூடுதல் கொடுபட வேண்டிய இனம் (Creditor)"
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
                                "DIRECT_INCOME" -> "Receipts 1"
                                "DEBTOR" -> "Receipts 4a"
                                else -> "Receipts 4b"
                            }
                        )
                        when (addTargetCategory) {
                            "DIRECT_INCOME" -> otherDirectIncomes.add(newEntry)
                            "DEBTOR" -> debtorReceipts.add(newEntry)
                            "CREDITOR" -> creditorReceipts.add(newEntry)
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
