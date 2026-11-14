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
import com.audit.rcgenerator.domain.model.HeadEntry
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun DayBookCreditScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val credit = projectData.dayBookCredit

    var paisaVaravu by remember(credit) { mutableStateOf(credit.paisaVaravu) }
    var bankWithdrawals by remember(credit) { mutableStateOf(credit.bankWithdrawalsContra) }

    // Debtor receipts list
    val debtorReceipts = remember(credit) { credit.debtorReceipts.toMutableStateList() }
    // Creditor receipts list
    val creditorReceipts = remember(credit) { credit.creditorReceipts.toMutableStateList() }

    // Dialog for adding custom head
    var showAddDialog by remember { mutableStateOf(false) }
    var isAddingDebtorHead by remember { mutableStateOf(true) }
    var newHeadNameEn by remember { mutableStateOf("") }
    var newHeadNameTa by remember { mutableStateOf("") }
    var newHeadAmount by remember { mutableStateOf("0.00") }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updateDayBookCredit(
            credit.copy(
                paisaVaravu = paisaVaravu,
                bankWithdrawalsContra = bankWithdrawals,
                debtorReceipts = debtorReceipts.toList(),
                creditorReceipts = creditorReceipts.toList()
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
            titleTa = "நாள் குறிப்பேடு - பகுதி 1: வரவுப் பக்கம் (Day Book Credit)",
            titleEn = "Enter annual totals for direct incomes, debtor receipts, creditor receipts, and contra"
        )

        // Part 1(a): Direct Incomes
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "அ. நேரடி வரவுகள் (Direct Incomes)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                // Local sale (auto from milk)
                OutlinedTextField(
                    value = "₹ ${projectData.milkData.localSaleAmount}",
                    onValueChange = {},
                    enabled = false,
                    label = { Text("உள்ளூர் விற்பனை (Local Sale) - Auto-filled from Milk Data", fontFamily = TamilFontFamily) },
                    modifier = Modifier.fillMaxWidth()
                )
                MoneyInputField(
                    labelEn = "Paisa Varavu (Posts to Receipts Line 1)",
                    labelTa = "பைசா வரவு",
                    value = paisaVaravu,
                    onValueChange = { paisaVaravu = it; saveChanges() }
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
                            text = "ஆ. வரவேண்டிய இனங்கள் வரவு (Sundry Debtors Collections)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = TamilFontFamily
                        )
                        Text(
                            text = "Posts to Receipts 4a (Reduces Debtors)",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = {
                        isAddingDebtorHead = true
                        newHeadNameEn = ""
                        newHeadNameTa = ""
                        newHeadAmount = "0.00"
                        showAddDialog = true
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Other Head")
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
                            text = "இ. கொடுபட வேண்டியது வரவு (Sundry Creditors Receipts)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = TamilFontFamily
                        )
                        Text(
                            text = "Posts to Receipts 4b (Increases Creditors)",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = {
                        isAddingDebtorHead = false
                        newHeadNameEn = ""
                        newHeadNameTa = ""
                        newHeadAmount = "0.00"
                        showAddDialog = true
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Other Head")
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
                    text = "ஈ. வங்கி பணம் எடுத்தது (Bank Withdrawals - Contra)",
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
                    labelEn = "Bank Withdrawals (Contra)",
                    labelTa = "வங்கி 1 பற்று / பணம் எடுத்தது",
                    value = bankWithdrawals,
                    onValueChange = { bankWithdrawals = it; saveChanges() }
                )
            }
        }
    }

    // Add Custom Head Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = if (isAddingDebtorHead) "புதிய வரவு தலைப்பு (Debtors Head)" else "புதிய வரவு தலைப்பு (Creditors Head)",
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
                            mappedRcLine = if (isAddingDebtorHead) "Receipts 4a" else "Receipts 4b"
                        )
                        if (isAddingDebtorHead) {
                            debtorReceipts.add(newEntry)
                        } else {
                            creditorReceipts.add(newEntry)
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

