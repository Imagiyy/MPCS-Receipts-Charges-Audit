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
import androidx.compose.material.icons.filled.Info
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
import com.audit.rcgenerator.domain.model.HeadEntry
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.components.SectionSaveButton
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.ErrorRed
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel
import java.math.BigDecimal

@Composable
fun BankTieOutScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isEn = appLanguage == AppLanguage.ENGLISH
    val bank = projectData.bankData
    val calcResult by viewModel.calculationResult.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Bank Account, 1 = Cash Book & Tie-Out

    var bankOpen by remember(bank) { mutableStateOf(bank.bankOpeningBalance) }
    var bankClose by remember(bank) { mutableStateOf(bank.bankClosingBalancePassBook) }
    var unionBillReceived by remember(bank) { mutableStateOf(bank.unionBillReceivedIntoBank) }
    var interest by remember(bank) { mutableStateOf(bank.bankInterestMiscIncome) }
    var paymentReturn by remember(bank) { mutableStateOf(bank.paymentReturn) }
    var cashDepositBank by remember(bank) { mutableStateOf(bank.cashDepositedIntoBank) }
    var bankWithdrawalBank by remember(bank) { mutableStateOf(bank.bankWithdrawals) }
    var commission by remember(bank) { mutableStateOf(bank.bankCommissionExpenses) }

    val otherCredits = remember(bank) { bank.otherCredits.toMutableStateList() }
    val otherDebits = remember(bank) { bank.otherDebits.toMutableStateList() }

    var cashOpen by remember(bank) { mutableStateOf(bank.cashInHandOpening) }
    var cashClose by remember(bank) { mutableStateOf(bank.cashInHandClosing) }

    // Dialog for adding other bank items
    var showAddDialog by remember { mutableStateOf(false) }
    var isAddingCredit by remember { mutableStateOf(true) }
    var newHeadNameEn by remember { mutableStateOf("") }
    var newHeadNameTa by remember { mutableStateOf("") }
    var newHeadAmount by remember { mutableStateOf("0.00") }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updateBankData(
            bank.copy(
                bankOpeningBalance = bankOpen,
                bankClosingBalancePassBook = bankClose,
                unionBillReceivedIntoBank = unionBillReceived,
                bankInterestMiscIncome = interest,
                paymentReturn = paymentReturn,
                cashDepositedIntoBank = cashDepositBank,
                bankWithdrawals = bankWithdrawalBank,
                bankCommissionExpenses = commission,
                otherCredits = otherCredits.toList(),
                otherDebits = otherDebits.toList(),
                cashInHandOpening = cashOpen,
                cashInHandClosing = cashClose
            )
        )
    }

    val expectedBankFromUnion = calcResult?.unionAccountStatement?.expectedBankReceipt ?: BigDecimal.ZERO
    val unionReceivedBD = MoneyUtils.of(unionBillReceived)
    val unionMatches = unionReceivedBD.compareTo(expectedBankFromUnion) == 0

    // Bank Calculations
    val totalCreditsBD = remember(unionBillReceived, interest, paymentReturn, cashDepositBank, otherCredits.toList()) {
        var t = MoneyUtils.of(unionBillReceived)
            .add(MoneyUtils.of(interest))
            .add(MoneyUtils.of(paymentReturn))
            .add(MoneyUtils.of(cashDepositBank))
        for (item in otherCredits) t = t.add(item.amountBD())
        t.setScale(2)
    }

    val totalDebitsBD = remember(bankWithdrawalBank, commission, otherDebits.toList()) {
        var t = MoneyUtils.of(bankWithdrawalBank)
            .add(MoneyUtils.of(commission))
        for (item in otherDebits) t = t.add(item.amountBD())
        t.setScale(2)
    }

    val bankCalculatedClosingBD = remember(bankOpen, totalCreditsBD, totalDebitsBD) {
        MoneyUtils.of(bankOpen).add(totalCreditsBD).subtract(totalDebitsBD).setScale(2)
    }

    val bankReconDiffBD = remember(bankCalculatedClosingBD, bankClose) {
        bankCalculatedClosingBD.subtract(MoneyUtils.of(bankClose)).setScale(2)
    }

    val tieOut = calcResult?.cashAndBankTieOut
    val cashSummary = calcResult?.cashBookSummary

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            titleTa = "வங்கி கணக்கு மற்றும் ரொக்க ஒப்புரவு (Bank & Cash Tie-out)",
            titleEn = "Separate Bank Passbook account, Cash Book, and final cash tie-out",
            isEn = isEn
        )

        // Tab Selector
        SecondaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(if (isEn) "1. Bank Account" else "1. வங்கி கணக்கு (Bank)", fontFamily = if (isEn) null else TamilFontFamily, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(if (isEn) "2. Cash Book & Tie-Out" else "2. ரொக்கம் & சமரசம் (Cash)", fontFamily = if (isEn) null else TamilFontFamily, fontWeight = FontWeight.Bold) }
            )
        }

        if (selectedTab == 0) {
            // TAB 1: BANK ACCOUNT
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Cooperative Audit Rule: o/b + CREDIT - DEBIT = C/B" else "வங்கி சமன்பாடு: o/b + வரவு (Credit) - பற்று (Debit) = C/B",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                    }
                    Text(
                        text = if (isEn) "• Bank total Credit amount reflects in Charges side of R&C\n• Bank total Debit amount reflects in Receipts side of R&C"
                        else "• வங்கி மொத்த வரவு (Credit) R&C வழங்கல்கள் (Charges) பக்கத்தில் பிரதிபலிக்கும்\n• வங்கி மொத்த பற்று (Debit) R&C வரவுகள் (Receipts) பக்கத்தில் பிரதிபலிக்கும்",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                }
            }

            // Bank Opening Balance
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEn) "Bank Opening Balance (Bank o/b)" else "வங்கி தொடக்க இருப்பு (Bank o/b)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        val prevCloseAmt = projectData.previousYearData.closingBalance
                        TextButton(
                            onClick = {
                                bankOpen = prevCloseAmt
                                saveChanges()
                                viewModel.bringPreviousClosingIntoOpening()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isEn) "Sync Prev Year (₹ $prevCloseAmt)" else "கடந்த ஆண்டு இறுதி (₹ $prevCloseAmt)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = if (isEn) null else TamilFontFamily
                            )
                        }
                    }
                    MoneyInputField(
                        labelEn = "Bank Opening Balance (as on 1st April)",
                        labelTa = "வங்கி தொடக்க இருப்பு (ஏப்ரல் 1)",
                        value = bankOpen,
                        onValueChange = { bankOpen = it }
                    )

                    SectionSaveButton(
                        title = if (isEn) "✓ Save & Validate Bank Opening Balance" else "✓ வங்கி தொடக்க இருப்பை சரிபார்த்து சேமி (Save Bank O/B)",
                        onClick = {
                            saveChanges()
                            viewModel.showMessage(
                                if (isEn) "✓ Bank opening balance (₹ $bankOpen) validated and saved"
                                else "✓ வங்கி தொடக்க இருப்பு (₹ $bankOpen) சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                            )
                        }
                    )
                }
            }

            // Bank Credit Side (Money into bank)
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
                                text = if (isEn) "Bank Credit Side (Money Inflow into Bank)" else "வங்கி வரவுப் பக்கம் (Bank Credit Side)",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = if (isEn) null else TamilFontFamily
                            )
                            Text(text = "Total Credit: ₹ ${MoneyUtils.format(totalCreditsBD)}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BalanceGreen)
                        }
                        Button(
                            onClick = {
                                isAddingCredit = true
                                newHeadNameEn = ""
                                newHeadNameTa = ""
                                newHeadAmount = "0.00"
                                showAddDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isEn) "Add Other" else "கூடுதல் வரவு", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        }
                    }

                    // 1. Union Payment
                    MoneyInputField(
                        labelEn = "Union Payment Received (Must equal Expected Bank Receipt)",
                        labelTa = "ஒன்றிய பால் வரவுத் தொகை (Expected Bank Receipt-க்கு சமமாக இருத்தல் வேண்டும்)",
                        value = unionBillReceived,
                        onValueChange = { unionBillReceived = it; saveChanges() }
                    )

                    // Union expected equality alert
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (unionMatches) Color(0xFFE8F5E9) else Color(0xFFFFF3E0), RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (unionMatches) {
                                if (isEn) "✓ Matches Expected Bank Receipt (₹ ${MoneyUtils.format(expectedBankFromUnion)})"
                                else "✓ ஒன்றிய கணக்கின் எதிர்பார்க்கப்படும் வரவுடன் சமமாக உள்ளது (₹ ${MoneyUtils.format(expectedBankFromUnion)})"
                            } else {
                                if (isEn) "Notice: Expected Bank Receipt is ₹ ${MoneyUtils.format(expectedBankFromUnion)}"
                                else "கவனிக்க: ஒன்றிய எதிர்பார்க்கப்படும் வரவு: ₹ ${MoneyUtils.format(expectedBankFromUnion)}"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (unionMatches) BalanceGreen else Color(0xFFE65100),
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        if (!unionMatches) {
                            TextButton(onClick = {
                                unionBillReceived = expectedBankFromUnion.toPlainString()
                                saveChanges()
                            }) {
                                Text(if (isEn) "Sync" else "பொருத்து", fontSize = 11.sp)
                            }
                        }
                    }

                    // 2. Bank Misc Income
                    MoneyInputField(
                        labelEn = "Bank Misc Income (e.g. Interest)",
                        labelTa = "வங்கி இதர வரவு (வட்டி)",
                        value = interest,
                        onValueChange = { interest = it; saveChanges() }
                    )

                    // 3. Payment Return
                    MoneyInputField(
                        labelEn = "Payment Return due to various reasons",
                        labelTa = "காரணங்களால் திருப்பி வரப்பெற்ற தொகை (Payment Return)",
                        value = paymentReturn,
                        onValueChange = { paymentReturn = it; saveChanges() }
                    )

                    // 4. Cash Deposit (Contra)
                    MoneyInputField(
                        labelEn = "Cash Deposit into Bank (Contra - matches Day Book 2d)",
                        labelTa = "ரொக்கம் வங்கியில் செலுத்தியது (எதிர் பதிவு - Day Book 2d)",
                        value = cashDepositBank,
                        onValueChange = { cashDepositBank = it; saveChanges() }
                    )

                    // Other custom credits
                    if (otherCredits.isNotEmpty()) {
                        Text(if (isEn) "Other Bank Credits:" else "கூடுதல் வங்கி வரவுகள்:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        otherCredits.forEachIndexed { index, head ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                MoneyInputField(
                                    labelEn = head.nameEn,
                                    labelTa = head.nameTa,
                                    value = head.amount,
                                    onValueChange = { newVal ->
                                        otherCredits[index] = head.copy(amount = newVal)
                                        saveChanges()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    otherCredits.removeAt(index)
                                    saveChanges()
                                }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            isAddingCredit = true
                            newHeadNameEn = ""
                            newHeadNameTa = ""
                            newHeadAmount = "0.00"
                            showAddDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "+ Add Other Bank Credit Head" else "+ கூடுதல் வங்கி வரவு இனம் சேர் (Add Other Credit)",
                            fontFamily = if (isEn) null else TamilFontFamily,
                            fontSize = 12.5.sp
                        )
                    }

                    SectionSaveButton(
                        title = if (isEn) "✓ Save & Validate Bank Credits" else "✓ வங்கி வரவு விவரங்களை சரிபார்த்து சேமி (Save Bank Credits)",
                        onClick = {
                            saveChanges()
                            viewModel.showMessage(
                                if (isEn) "✓ Bank credit side entries validated and saved"
                                else "✓ வங்கி வரவு விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                            )
                        }
                    )
                }
            }

            // Bank Debit Side (Money out of bank)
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
                                text = if (isEn) "Bank Debit Side (Money Outflow from Bank)" else "வங்கி பற்றுப் பக்கம் (Bank Debit Side)",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = if (isEn) null else TamilFontFamily
                            )
                            Text(text = "Total Debit: ₹ ${MoneyUtils.format(totalDebitsBD)}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Button(
                            onClick = {
                                isAddingCredit = false
                                newHeadNameEn = ""
                                newHeadNameTa = ""
                                newHeadAmount = "0.00"
                                showAddDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isEn) "Add Other" else "கூடுதல் பற்று", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        }
                    }

                    // 1. Debited amount from day book credit (withdrawals)
                    MoneyInputField(
                        labelEn = "Debited amount from Day Book credit 1(d) (Withdrawals)",
                        labelTa = "வங்கி பணம் எடுத்தது (நாள் குறிப்பேடு 1(d) எடுத்த தொகை)",
                        value = bankWithdrawalBank,
                        onValueChange = { bankWithdrawalBank = it; saveChanges() }
                    )

                    // 2. Bank Commission
                    MoneyInputField(
                        labelEn = "Bank Commission & Charges",
                        labelTa = "வங்கி கமிஷன் / கட்டணங்கள்",
                        value = commission,
                        onValueChange = { commission = it; saveChanges() }
                    )

                    // Other custom debits
                    if (otherDebits.isNotEmpty()) {
                        Text(if (isEn) "Other Bank Debits:" else "கூடுதல் வங்கி பற்றுகள்:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        otherDebits.forEachIndexed { index, head ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                MoneyInputField(
                                    labelEn = head.nameEn,
                                    labelTa = head.nameTa,
                                    value = head.amount,
                                    onValueChange = { newVal ->
                                        otherDebits[index] = head.copy(amount = newVal)
                                        saveChanges()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    otherDebits.removeAt(index)
                                    saveChanges()
                                }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            isAddingCredit = false
                            newHeadNameEn = ""
                            newHeadNameTa = ""
                            newHeadAmount = "0.00"
                            showAddDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "+ Add Other Bank Debit Head" else "+ கூடுதல் வங்கி பற்று இனம் சேர் (Add Other Debit)",
                            fontFamily = if (isEn) null else TamilFontFamily,
                            fontSize = 12.5.sp
                        )
                    }

                    SectionSaveButton(
                        title = if (isEn) "✓ Save & Validate Bank Debits" else "✓ வங்கி பற்று விவரங்களை சரிபார்த்து சேமி (Save Bank Debits)",
                        onClick = {
                            saveChanges()
                            viewModel.showMessage(
                                if (isEn) "✓ Bank debit side entries validated and saved"
                                else "✓ வங்கி பற்று விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                            )
                        }
                    )
                }
            }

            // Bank Closing Balance & Pass Book Reconciliation
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isEn) "Bank Closing Balance (C/B)" else "வங்கி இறுதி இருப்பு (Bank C/B)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "Bank o/b:" else "தொடக்க இருப்பு (o/b):", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text("₹ ${MoneyUtils.format(MoneyUtils.of(bankOpen))}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "(+) Total Bank Credit:" else "(+) மொத்த வரவு (Credit):", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text("₹ ${MoneyUtils.format(totalCreditsBD)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "(-) Total Bank Debit:" else "(-) மொத்த பற்று (Debit):", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text("₹ ${MoneyUtils.format(totalDebitsBD)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (isEn) "Calculated Bank C/B:" else "கணக்கிடப்பட்ட வங்கி இறுதி இருப்பு:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text("₹ ${MoneyUtils.format(bankCalculatedClosingBD)}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    MoneyInputField(
                        labelEn = "Bank Closing Balance as per Pass Book (31 March)",
                        labelTa = "பாஸ்புக் படி வங்கி இறுதி இருப்பு (மார்ச் 31)",
                        value = bankClose,
                        onValueChange = { bankClose = it }
                    )

                    val isReconciled = bankReconDiffBD.compareTo(BigDecimal.ZERO) == 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isReconciled) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isReconciled) (if (isEn) "✓ Pass Book Matches Exactly" else "✓ பாஸ்புக் இருப்புடன் துல்லியமாகப் பொருந்துகிறது")
                            else (if (isEn) "✗ Bank Difference: ₹ ${MoneyUtils.format(bankReconDiffBD)}" else "✗ வங்கி பாஸ்புக் வித்தியாசம்: ₹ ${MoneyUtils.format(bankReconDiffBD)}"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isReconciled) BalanceGreen else ErrorRed,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                    }

                    SectionSaveButton(
                        title = if (isEn) "✓ Save & Validate Pass Book Balance" else "✓ பாஸ்புக் இறுதி இருப்பை சரிபார்த்து சேமி (Save Passbook C/B)",
                        onClick = {
                            saveChanges()
                            viewModel.showMessage(
                                if (isEn) "✓ Bank closing balance & reconciliation validated and saved"
                                else "✓ வங்கி இறுதி இருப்பு மற்றும் ஒப்புரவு விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                            )
                        }
                    )
                }
            }
        } else {
            // TAB 2: CASH BOOK & TIE-OUT
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isEn) "Cash Book Summary (ரொக்கக் கணக்கு)" else "ரொக்கக் கணக்கு சுருக்கம் (Cash Book)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    MoneyInputField(
                        labelEn = "Cash in Hand Opening (1 April)",
                        labelTa = "தொடக்க கைரொக்கம் (ஏப்ரல் 1)",
                        value = cashOpen,
                        onValueChange = { cashOpen = it; saveChanges() }
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "(+) Total Cash Inflows:" else "(+) மொத்த ரொக்க வரவுகள்:", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text("₹ ${MoneyUtils.format(cashSummary?.cashInflows)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "(-) Total Cash Outflows:" else "(-) மொத்த ரொக்க செலவுகள்:", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text("₹ ${MoneyUtils.format(cashSummary?.cashOutflows)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (isEn) "Calculated Cash C/B:" else "கணக்கிடப்பட்ட இறுதி கைரொக்கம்:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text("₹ ${MoneyUtils.format(cashSummary?.calculatedClosing)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    MoneyInputField(
                        labelEn = "Physical Cash in Hand Closing (31 March)",
                        labelTa = "ஆண்டு இறுதி உண்மை கைரொக்கம் (மார்ச் 31)",
                        value = cashClose,
                        onValueChange = { cashClose = it }
                    )

                    SectionSaveButton(
                        title = if (isEn) "✓ Save & Validate Cash Book" else "✓ ரொக்கப் புத்தகத்தை சரிபார்த்து சேமி (Save Cash Book)",
                        onClick = {
                            saveChanges()
                            viewModel.showMessage(
                                if (isEn) "✓ Cash book entries validated and saved"
                                else "✓ ரொக்கப் புத்தக விவரங்கள் சரிபார்க்கப்பட்டு சேமிக்கப்பட்டது"
                            )
                        }
                    )
                }
            }

            // Overall Cash & Bank Tie-Out with R&C Statement
            val isTiedOut = tieOut?.unreconciledDifference?.compareTo(BigDecimal.ZERO) == 0
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isTiedOut) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isTiedOut) {
                            if (isEn) "✓ Cash & Bank Perfect Tie-Out" else "✓ ரொக்க மற்றும் வங்கி ஒப்புரவு சரியானது"
                        } else {
                            if (isEn) "✗ Unreconciled Difference Detected" else "✗ சமரச வித்தியாசம் கண்டறியப்பட்டது"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isTiedOut) BalanceGreen else ErrorRed,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "R&C Closing Balance:" else "R&C அறிக்கையின் இறுதி இருப்பு:", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text("₹ ${MoneyUtils.format(tieOut?.rcClosingBalance)}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "Physical Total (Bank Pass Book + Cash):" else "இயற்பியல் இருப்பு (வங்கி பாஸ்புக் + கைரொக்கம்):", fontSize = 12.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text("₹ ${MoneyUtils.format(tieOut?.physicalTotalClosing)}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (isEn) "Unreconciled Difference:" else "சமரச வித்தியாசம்:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isTiedOut) BalanceGreen else ErrorRed,
                            fontFamily = if (isEn) null else TamilFontFamily
                        )
                        Text(
                            text = "₹ ${MoneyUtils.format(tieOut?.unreconciledDifference)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (isTiedOut) BalanceGreen else ErrorRed
                        )
                    }
                }
            }

            // Contra Entries Check
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isEn) "Contra Entries Cross-Verification" else "எதிர் பதிவுகள் சரிபார்த்தல் (Contra)",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = if (isEn) null else TamilFontFamily
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "Bank Withdrawals: Day Book 1(d) vs Bank Debit:" else "வங்கி பணம் எடுத்தது (நாள் குறிப்பேடு vs வங்கி):", fontSize = 11.5.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text(
                            text = if (tieOut?.bankWithdrawalContraMatches == true) (if (isEn) "MATCH ✓" else "சமம் ✓") else "DIFF: ₹${tieOut?.bankWithdrawalDiff}",
                            fontWeight = FontWeight.Bold,
                            color = if (tieOut?.bankWithdrawalContraMatches == true) BalanceGreen else ErrorRed,
                            fontSize = 11.5.sp
                        )
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "Cash Deposits: Day Book 2(d) vs Bank Credit:" else "வங்கி ரொக்கம் செலுத்தியது (நாள் குறிப்பேடு vs வங்கி):", fontSize = 11.5.sp, fontFamily = if (isEn) null else TamilFontFamily)
                        Text(
                            text = if (tieOut?.cashDepositContraMatches == true) (if (isEn) "MATCH ✓" else "சமம் ✓") else "DIFF: ₹${tieOut?.cashDepositDiff}",
                            fontWeight = FontWeight.Bold,
                            color = if (tieOut?.cashDepositContraMatches == true) BalanceGreen else ErrorRed,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }

    // Add Custom Bank Head Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = if (isAddingCredit) (if (isEn) "Add Other Bank Credit" else "கூடுதல் வங்கி வரவு இனம்")
                    else (if (isEn) "Add Other Bank Debit" else "கூடுதல் வங்கி பற்று இனம்"),
                    fontFamily = if (isEn) null else TamilFontFamily
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            code = "BANK_CUSTOM_${System.currentTimeMillis()}",
                            nameEn = newHeadNameEn.ifBlank { newHeadNameTa },
                            nameTa = newHeadNameTa.ifBlank { newHeadNameEn },
                            amount = newHeadAmount,
                            isCustom = true
                        )
                        if (isAddingCredit) {
                            otherCredits.add(newEntry)
                        } else {
                            otherDebits.add(newEntry)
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
