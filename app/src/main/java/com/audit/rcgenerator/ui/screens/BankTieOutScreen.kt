package com.audit.rcgenerator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audit.rcgenerator.domain.model.MoneyUtils
import com.audit.rcgenerator.ui.components.MoneyInputField
import com.audit.rcgenerator.ui.components.SectionHeader
import com.audit.rcgenerator.ui.theme.BalanceGreen
import com.audit.rcgenerator.ui.theme.ErrorRed
import com.audit.rcgenerator.ui.theme.TamilFontFamily
import com.audit.rcgenerator.ui.viewmodel.AuditViewModel

@Composable
fun BankTieOutScreen(
    viewModel: AuditViewModel,
    modifier: Modifier = Modifier
) {
    val projectData by viewModel.projectData.collectAsState()
    val bank = projectData.bankData
    val calcResult by viewModel.calculationResult.collectAsState()

    var bankOpen by remember(bank) { mutableStateOf(bank.bankOpeningBalance) }
    var bankClose by remember(bank) { mutableStateOf(bank.bankClosingBalancePassBook) }
    var cashOpen by remember(bank) { mutableStateOf(bank.cashInHandOpening) }
    var cashClose by remember(bank) { mutableStateOf(bank.cashInHandClosing) }
    var interest by remember(bank) { mutableStateOf(bank.bankInterestMiscIncome) }
    var commission by remember(bank) { mutableStateOf(bank.bankCommissionExpenses) }
    var cashDepositBank by remember(bank) { mutableStateOf(bank.cashDepositedIntoBank) }
    var bankWithdrawalBank by remember(bank) { mutableStateOf(bank.bankWithdrawals) }

    val scrollState = rememberScrollState()

    fun saveChanges() {
        viewModel.updateBankData(
            bank.copy(
                bankOpeningBalance = bankOpen,
                bankClosingBalancePassBook = bankClose,
                cashInHandOpening = cashOpen,
                cashInHandClosing = cashClose,
                bankInterestMiscIncome = interest,
                bankCommissionExpenses = commission,
                cashDepositedIntoBank = cashDepositBank,
                bankWithdrawals = bankWithdrawalBank
            )
        )
    }

    val tieOut = calcResult?.cashAndBankTieOut
    val isTiedOut = tieOut?.unreconciledDifference?.compareTo(java.math.BigDecimal.ZERO) == 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            titleTa = "வங்கி கணக்கு மற்றும் ரொக்க ஒப்புரவு (Bank & Cash Tie-out)",
            titleEn = "Pass book reconciliation, contra entries tie-out, and physical cash verification"
        )

        // Reconciliation Result Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isTiedOut) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isTiedOut) "✓ ரொக்க மற்றும் வங்கி ஒப்புரவு சரியானது (PERFECT TIE-OUT)" else "✗ சமரச வித்தியாசம் கண்டறியப்பட்டது (UNRECONCILED)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = if (isTiedOut) BalanceGreen else ErrorRed,
                    fontFamily = TamilFontFamily
                )
                Text(
                    text = "R&C இறுதி இருப்பு: ₹ ${MoneyUtils.format(tieOut?.rcClosingBalance)}  |  இயற்பியல் இருப்பு: ₹ ${MoneyUtils.format(tieOut?.physicalTotalClosing)}",
                    fontSize = 12.sp
                )
                Text(
                    text = "சமரச வித்தியாசம்: ₹ ${MoneyUtils.format(tieOut?.unreconciledDifference)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = if (isTiedOut) BalanceGreen else ErrorRed
                )
            }
        }

        // Cash in Hand Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. கைரொக்கம் (Cash in Hand)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MoneyInputField(
                        labelEn = "Opening Cash (1 April)",
                        labelTa = "தொடக்க கைரொக்கம்",
                        value = cashOpen,
                        onValueChange = { cashOpen = it; saveChanges() },
                        modifier = Modifier.weight(1f)
                    )
                    MoneyInputField(
                        labelEn = "Closing Cash (31 March)",
                        labelTa = "இறுதி கைரொக்கம்",
                        value = cashClose,
                        onValueChange = { cashClose = it; saveChanges() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Bank Pass Book Balances Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2. வங்கி பாஸ்புக் இருப்பு (Bank Pass Book Balances)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MoneyInputField(
                        labelEn = "Bank Opening Passbook",
                        labelTa = "வங்கி தொடக்க இருப்பு",
                        value = bankOpen,
                        onValueChange = { bankOpen = it; saveChanges() },
                        modifier = Modifier.weight(1f)
                    )
                    MoneyInputField(
                        labelEn = "Bank Closing Passbook",
                        labelTa = "வங்கி இறுதி இருப்பு",
                        value = bankClose,
                        onValueChange = { bankClose = it; saveChanges() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Bank Transactions & Income/Expenses
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "3. வங்கி வரவு & பற்று விவரங்கள் (Bank Credits & Debits)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                MoneyInputField(
                    labelEn = "Bank Interest / Misc Income (Posts to Receipts 1)",
                    labelTa = "வங்கி வட்டி / இதர வரவு",
                    value = interest,
                    onValueChange = { interest = it; saveChanges() }
                )
                MoneyInputField(
                    labelEn = "Bank Commission Expenses (Posts to Payments 1)",
                    labelTa = "வங்கி கமிஷன் செலவு",
                    value = commission,
                    onValueChange = { commission = it; saveChanges() }
                )
            }
        }

        // Contra Verification Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "4. எதிர் பதிவுகள் சமநிலை (Contra Verification)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = TamilFontFamily
                )
                // Withdrawals contra
                MoneyInputField(
                    labelEn = "Bank Withdrawals as per Bank Debit",
                    labelTa = "வங்கி கணக்கில் பணம் எடுத்தது (Debit)",
                    value = bankWithdrawalBank,
                    onValueChange = { bankWithdrawalBank = it; saveChanges() }
                )
                Text(
                    text = "நாள் குறிப்பேடு Part 1(d) எடுத்தது: ₹ ${projectData.dayBookCredit.bankWithdrawalsContra}  |  வித்தியாசம்: ₹ ${tieOut?.bankWithdrawalDiff}",
                    fontSize = 11.5.sp,
                    color = if (tieOut?.bankWithdrawalContraMatches == true) BalanceGreen else ErrorRed
                )
                Divider()
                // Deposits contra
                MoneyInputField(
                    labelEn = "Cash Deposited as per Bank Credit",
                    labelTa = "வங்கி கணக்கில் ரொக்கம் செலுத்தியது (Credit)",
                    value = cashDepositBank,
                    onValueChange = { cashDepositBank = it; saveChanges() }
                )
                Text(
                    text = "நாள் குறிப்பேடு Part 2(d) செலுத்தியது: ₹ ${projectData.dayBookDebit.bankCashDepositsContra}  |  வித்தியாசம்: ₹ ${tieOut?.cashDepositDiff}",
                    fontSize = 11.5.sp,
                    color = if (tieOut?.cashDepositContraMatches == true) BalanceGreen else ErrorRed
                )
            }
        }
    }
}

