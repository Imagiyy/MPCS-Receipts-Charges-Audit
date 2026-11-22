package com.audit.rcgenerator.domain.model

import com.audit.rcgenerator.domain.engine.DefaultPostingRules
import kotlinx.serialization.Serializable

@Serializable
data class AuditProjectData(
    val profile: SocietyProfile = SocietyProfile(),
    val previousYearData: PreviousYearData = PreviousYearData(),
    val milkData: MilkData = MilkData(),
    val dayBookCredit: DayBookCreditPart = DayBookCreditPart(),
    val dayBookDebit: DayBookDebitPart = DayBookDebitPart(),
    val unionData: UnionAccountData = UnionAccountData(),
    val bankData: BankAccountData = BankAccountData(),
    val manualLines: List<ManualRcLine> = emptyList(),
    val debtorOpeningHeads: List<HeadEntry> = emptyList(),
    val creditorOpeningHeads: List<HeadEntry> = emptyList(),
    val observations: List<AuditObservation> = emptyList(),
    val postingRules: List<PostingRule> = DefaultPostingRules.getDefaultRules()
) {
    companion object {
        fun createCleanEmpty(
            id: String = "soc_${System.currentTimeMillis()}",
            code: String = "NEW 001",
            nameEn: String = "Primary Milk Producers Cooperative Society",
            nameTa: String = "தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம்",
            villageEn: String = "",
            villageTa: String = "",
            unionEn: String = "",
            unionTa: String = "",
            financialYear: String = "2024-2025",
            prevYear: String = "2023-2024"
        ): AuditProjectData {
            return AuditProjectData(
                profile = SocietyProfile(
                    id = id,
                    societyNameEn = nameEn,
                    societyNameTa = nameTa,
                    societyCode = code,
                    villageEn = villageEn,
                    villageTa = villageTa,
                    unionEn = unionEn,
                    unionTa = unionTa,
                    financialYear = financialYear,
                    previousFinancialYear = prevYear,
                    auditorName = "",
                    auditorDesignationEn = "Cooperative Audit Officer",
                    auditorDesignationTa = "கூட்டுறவு தணிக்கை அலுவலர்",
                    auditDate = "",
                    notes = ""
                ),
                previousYearData = PreviousYearData(
                    financialYear = prevYear,
                    openingBalance = "0.00",
                    totalReceipts = "0.00",
                    grandTotalReceipts = "0.00",
                    closingBalance = "0.00",
                    totalPayments = "0.00",
                    grandTotalPayments = "0.00",
                    receiptLines = listOf(
                        PreviousYearLine("1", "Miscellaneous Income", "இதர வரவுகள்", "0.00"),
                        PreviousYearLine("2a", "Union Milk Gross Sales", "ஒன்றிய பால் விற்பனை", "0.00"),
                        PreviousYearLine("2b", "Local Milk Sales", "உள்ளூர் பால் விற்பனை", "0.00"),
                        PreviousYearLine("2c", "Free Milk to Employees", "ஊழியர் இலவச பால் மதிப்பு", "0.00"),
                        PreviousYearLine("2d", "Cattle Feed Resale", "மாட்டுத் தீவன விற்பனை", "0.00"),
                        PreviousYearLine("2e", "By-Products Resale", "உப பொருட்கள் விற்பனை", "0.00"),
                        PreviousYearLine("3", "Milk Shortage Recoverable", "பால் பற்றாக்குறை மதிப்பு", "0.00"),
                        PreviousYearLine("4a", "Sundry Debtors Collection", "வரவேண்டிய இனங்கள் வசூல்", "0.00"),
                        PreviousYearLine("4b", "Sundry Creditors Receipts", "கொடுபட வேண்டியது வரவு", "0.00"),
                        PreviousYearLine("5", "Capital Returned from Union", "பங்குத் தொகை திரும்பப் பெற்றது", "0.00")
                    ),
                    paymentLines = listOf(
                        PreviousYearLine("1", "Trade Expenses", "வியாபாரச் செலவுகள்", "0.00"),
                        PreviousYearLine("2", "Establishment & Contingencies", "நிர்வாக மற்றும் இதர செலவுகள்", "0.00"),
                        PreviousYearLine("2b", "Audit Fees", "தணிக்கைக் கட்டணம்", "0.00"),
                        PreviousYearLine("3a", "Milk Purchase Amount", "பால் கொள்முதல் பட்டுவாடா", "0.00"),
                        PreviousYearLine("3b", "Cattle Feed Purchase", "மாட்டுத் தீவனம் கொள்முதல்", "0.00"),
                        PreviousYearLine("3c", "By-Products Purchase", "உப பொருட்கள் கொள்முதல்", "0.00"),
                        PreviousYearLine("3d", "A-Centre & Other Purchases", "A சென்டர் மற்றும் இதர கொள்முதல்", "0.00"),
                        PreviousYearLine("4", "Deposits Paid & Implements", "வைப்புத் தொகை / கருவிகள்", "0.00"),
                        PreviousYearLine("5a", "Sundry Debtors Additions", "வரவேண்டிய இனங்கள் அதிகரிப்பு", "0.00"),
                        PreviousYearLine("5b", "Sundry Creditors Payments", "கொடுபட வேண்டியது வழங்கல்", "0.00"),
                        PreviousYearLine("6", "Capital Invested in Union", "பங்குத் தொகை செலுத்தியது", "0.00")
                    )
                ),
                milkData = MilkData(),
                dayBookCredit = DayBookCreditPart(
                    paisaVaravu = "0.00",
                    bankWithdrawalsContra = "0.00",
                    debtorReceipts = listOf(
                        HeadEntry("C02", "Cattle Feed Sales", "மாட்டுத் தீவன விற்பனை", "0.00"),
                        HeadEntry("C03", "By Products Sales", "உப பொருட்கள் விற்பனை", "0.00"),
                        HeadEntry("C04", "Semen Sales", "விந்து உறை விற்பனை", "0.00"),
                        HeadEntry("C07", "Mineral Mix Sales", "தாது உப்பு கலவை விற்பனை", "0.00"),
                        HeadEntry("C13", "Anna Insurance", "அண்ணா காப்பீடு பிடித்தம்", "0.00"),
                        HeadEntry("C08", "Milk Deficit Collection", "பால் பற்றாக்குறை வசூல்", "0.00"),
                        HeadEntry("C14", "Member Advance", "உறுப்பினர் முன்பணம் வரவு", "0.00"),
                        HeadEntry("C15", "Staff Festival Advance", "பணியாளர் பண்டிகை முன்பணம்", "0.00")
                    ),
                    creditorReceipts = listOf(
                        HeadEntry("C05", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் வரவு", "0.00"),
                        HeadEntry("C10", "Excess", "உபரி வரவு", "0.00"),
                        HeadEntry("C11", "EPF Member Deduction", "EPF உறுப்பினர் பிடித்தம்", "0.00"),
                        HeadEntry("C12", "FBF Member Deduction", "FBF உறுப்பினர் பிடித்தம்", "0.00"),
                        HeadEntry("C09", "VCCB Loan", "வி.சி.சி.பி கடன் வரவு", "0.00")
                    )
                ),
                dayBookDebit = DayBookDebitPart(
                    tradeExpenses = listOf(
                        HeadEntry("D15", "Can Welding", "பால் கேன் வெல்டிங் செலவு", "0.00"),
                        HeadEntry("D02", "DR / Cleaning Materials", "சுத்தம் செய்யும் பொருட்கள்", "0.00")
                    ),
                    ecExpenses = listOf(
                        HeadEntry("D03", "Leave Salary", "விடுப்பு ஊதியம்", "0.00"),
                        HeadEntry("D04", "Bicycle Allowance", "மிதிவண்டி படி", "0.00"),
                        HeadEntry("D05", "Staff Salary", "பணியாளர்கள் சம்பளம்", "0.00"),
                        HeadEntry("D06", "Travelling Allowance (TA)", "பயணப்படி", "0.00"),
                        HeadEntry("D08", "Daily Wage Worker", "தினக்கூலி பணியாளர் கூலி", "0.00"),
                        HeadEntry("D09", "Typing and Print", "தட்டச்சு / அச்சு செலவு", "0.00"),
                        HeadEntry("D11", "Stationery", "எழுதுபொருள் செலவு", "0.00"),
                        HeadEntry("D12", "Books and Forms", "பதிவேடுகள் & படிவங்கள்", "0.00"),
                        HeadEntry("D13", "Electricity (EB Bill)", "மின்சார கட்டணம்", "0.00"),
                        HeadEntry("D16", "Pooja Expenses", "பூஜை செலவு", "0.00"),
                        HeadEntry("D17", "Staff Uniform", "பணியாளர் சீருடை", "0.00"),
                        HeadEntry("D18", "EPF Charges", "EPF நிர்வாக கட்டணங்கள்", "0.00"),
                        HeadEntry("D19", "Pongal Parisu", "பொங்கல் பரிசு", "0.00"),
                        HeadEntry("D20", "Deepavali Karunai Thogai", "தீபாவளி கருணை தொகை", "0.00"),
                        HeadEntry("D22", "Xerox Expenses", "நகல் செலவு", "0.00")
                    ),
                    auditFees = "0.00",
                    debtorPayments = listOf(
                        HeadEntry("D01", "Disbursement of Milk", "பால் பட்டுவாடா வழங்கல்", "0.00"),
                        HeadEntry("D10", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் பற்று", "0.00"),
                        HeadEntry("D14", "Member Advance Disbursed", "உறுப்பினர் முன்பணம் பட்டுவாடா", "0.00"),
                        HeadEntry("D23", "BMC Honourarium", "குளிர்விப்பு மைய மதிப்பூதியம்", "0.00")
                    ),
                    creditorPayments = listOf(
                        HeadEntry("D07", "Omission Paid", "விடுபட்டவை செலுத்தியது", "0.00"),
                        HeadEntry("D24", "FBF Paid", "FBF செலுத்தியது", "0.00"),
                        HeadEntry("D25", "EPF Paid", "EPF செலுத்தியது", "0.00")
                    ),
                    bankCashDepositsContra = "0.00"
                ),
                unionData = UnionAccountData(
                    prevGross = "0.00",
                    prevDeductions = emptyList(),
                    currGross = "0.00",
                    currDeductions = UnionAccountData.defaultCurrentDeductions(),
                    closingGrossDue = "0.00",
                    closingDeductions = emptyList(),
                    actualBankReceived = "0.00",
                    openingReceivable = "0.00",
                    deductions = UnionAccountData.defaultCurrentDeductions(),
                    paymentsReceived = "0.00"
                ),
                bankData = BankAccountData(),
                manualLines = emptyList(),
                debtorOpeningHeads = listOf(
                    HeadEntry("D_FEED", "Cattle Feed Debtor", "மாட்டுத் தீவனம் நிலுவை", "0.00"),
                    HeadEntry("D_BYPROD", "By-Products Debtor", "உப பொருட்கள் நிலுவை", "0.00"),
                    HeadEntry("D_SEMEN", "Semen Debtor", "விந்து உறை நிலுவை", "0.00"),
                    HeadEntry("D_MINERAL", "Mineral Mix Debtor", "தாது உப்பு கலவை நிலுவை", "0.00"),
                    HeadEntry("D_INSURANCE", "Anna Insurance Debtor", "அண்ணா காப்பீடு நிலுவை", "0.00"),
                    HeadEntry("D_DEFICIT", "Milk Deficit Debtor", "பால் பற்றாக்குறை நிலுவை", "0.00"),
                    HeadEntry("D_MEM_ADV", "Member Advance Debtor", "உறுப்பினர் முன்பணம் நிலுவை", "0.00"),
                    HeadEntry("D_FEST_ADV", "Staff Festival Advance Debtor", "பணியாளர் பண்டிகை முன்பணம் நிலுவை", "0.00"),
                    HeadEntry("D_SEC_REC", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் (வரவேண்டியது)", "0.00"),
                    HeadEntry("D_TDS", "TDS Receivable", "வருமான வரி பிடித்தம் (TDS நிலுவை)", "0.00")
                ),
                creditorOpeningHeads = listOf(
                    HeadEntry("C_SEC_PAY", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் (கொடுபட வேண்டியது)", "0.00"),
                    HeadEntry("C_EXCESS", "Excess Creditor", "உபரி நிலுவை", "0.00"),
                    HeadEntry("C_EPF", "EPF Member Deduction Creditor", "EPF உறுப்பினர் பிடித்தம் நிலுவை", "0.00"),
                    HeadEntry("C_FBF", "FBF Member Deduction Creditor", "FBF உறுப்பினர் பிடித்தம் நிலுவை", "0.00"),
                    HeadEntry("C_VCCB", "VCCB Loan Creditor", "வி.சி.சி.பி கடன் நிலுவை", "0.00")
                ),
                observations = emptyList(),
                postingRules = DefaultPostingRules.getDefaultRules()
            )
        }
    }

    /**
     * Aggregates all saved Sundry Debtors and Creditors heads from:
     * 1. debtorOpeningHeads & creditorOpeningHeads
     * 2. Standard MPCS domain trading and deduction heads
     * 3. Day Book Credit and Debit debtor/creditor lists
     * 4. Union Account Section B, C, D deductions
     *
     * Enables dropdown selection in Cash Book and Union Account so that new entries
     * automatically interlink as payables against receivables and vice-versa.
     */
    fun getSavedDebtorAndCreditorHeads(): List<SavedHeadOption> {
        val list = mutableListOf<SavedHeadOption>()
        val seen = mutableSetOf<String>()

        fun addIfNew(code: String, nameEn: String, nameTa: String, isDebtor: Boolean, cls: DeductionClass = DeductionClass.A_GOODS) {
            val cleanEn = nameEn.trim()
            val cleanTa = nameTa.trim()
            val key = "${cleanEn.lowercase()}_${cleanTa.lowercase()}_$isDebtor"
            if (cleanEn.isNotBlank() && seen.add(key)) {
                list.add(
                    SavedHeadOption(
                        code = code.ifBlank { "HEAD_${list.size + 1}" },
                        nameEn = cleanEn,
                        nameTa = cleanTa.ifBlank { cleanEn },
                        isDebtor = isDebtor,
                        defaultClass = cls
                    )
                )
            }
        }

        // 1. From debtorOpeningHeads
        for (h in debtorOpeningHeads) {
            addIfNew(h.code, h.nameEn, h.nameTa, isDebtor = true)
        }

        // 2. From creditorOpeningHeads
        for (h in creditorOpeningHeads) {
            addIfNew(h.code, h.nameEn, h.nameTa, isDebtor = false)
        }

        // 3. Standard cooperative domain heads
        val standardDebtors = listOf(
            Triple("Cattle Feed", "மாட்டுத் தீவனம்", DeductionClass.A_GOODS),
            Triple("By-Products", "உப பொருட்கள்", DeductionClass.A_GOODS),
            Triple("Mineral Mixture", "தாது உப்பு கலவை", DeductionClass.A_GOODS),
            Triple("Semen FSS", "விந்து உறை / குச்சி", DeductionClass.A_GOODS),
            Triple("Anna Fund", "அண்ணா நிதி", DeductionClass.B_RECOVERIES),
            Triple("Anna Insurance", "அண்ணா காப்பீடு", DeductionClass.B_RECOVERIES),
            Triple("TDS Q", "வருமான வரி பிடித்தம் TDS", DeductionClass.D_TAX),
            Triple("Vetfen 600 Medicine", "கால்நடை மருந்து Vetfen 600", DeductionClass.A_GOODS),
            Triple("NLM Insurance", "தேசிய கால்நடை காப்பீடு", DeductionClass.B_RECOVERIES),
            Triple("Ex Gratia", "கருணைத் தொகை", DeductionClass.B_RECOVERIES),
            Triple("Kalaignar Fund", "கலைஞர் நிதி", DeductionClass.B_RECOVERIES),
            Triple("Flag Day", "கொடி நாள் நிதி", DeductionClass.B_RECOVERIES),
            Triple("Milk Deficit", "பால் பற்றாக்குறை", DeductionClass.B_RECOVERIES),
            Triple("Member Advance", "உறுப்பினர் முன்பணம்", DeductionClass.C_ADVANCE),
            Triple("Staff Festival Advance", "பணியாளர் பண்டிகை முன்பணம்", DeductionClass.C_ADVANCE),
            Triple("Secretary Advance Receivable", "செயலாளர் முன்பணம் (வரவேண்டியது)", DeductionClass.C_ADVANCE)
        )
        for ((en, ta, cls) in standardDebtors) {
            addIfNew("DED_${en.take(4).uppercase()}", en, ta, isDebtor = true, cls = cls)
        }

        val standardCreditors = listOf(
            Triple("TDS", "வருமான வரி பிடித்தம்", DeductionClass.D_TAX),
            Triple("Cattle Feed", "மாட்டுத் தீவனம்", DeductionClass.A_GOODS),
            Triple("By Products", "உப பொருட்கள்", DeductionClass.A_GOODS),
            Triple("Mineral Mixture", "தாது உப்பு கலவை", DeductionClass.A_GOODS),
            Triple("Semen", "விந்து உறை", DeductionClass.A_GOODS),
            Triple("MPCS Incentive", "கூட்டுறவு சங்க ஊக்கத்தொகை", DeductionClass.E_UNCLASSIFIED),
            Triple("Secretary Advance Payable", "செயலாளர் முன்பணம் (கொடுபட வேண்டியது)", DeductionClass.C_ADVANCE),
            Triple("Excess", "உபரி வரவு", DeductionClass.E_UNCLASSIFIED),
            Triple("EPF Member Deduction", "EPF உறுப்பினர் பிடித்தம்", DeductionClass.B_RECOVERIES),
            Triple("FBF Member Deduction", "FBF உறுப்பினர் பிடித்தம்", DeductionClass.B_RECOVERIES),
            Triple("VCCB Loan", "வி.சி.சி.பி கடன் வரவு", DeductionClass.C_ADVANCE),
            Triple("Payment Return", "காரணங்களால் திருப்பி வரப்பெற்ற தொகை", DeductionClass.E_UNCLASSIFIED)
        )
        for ((en, ta, cls) in standardCreditors) {
            addIfNew("CRED_${en.take(4).uppercase()}", en, ta, isDebtor = false, cls = cls)
        }

        // 4. From Day Book Credit & Debit
        for (h in dayBookCredit.debtorReceipts) addIfNew(h.code, h.nameEn, h.nameTa, isDebtor = true)
        for (h in dayBookCredit.creditorReceipts) addIfNew(h.code, h.nameEn, h.nameTa, isDebtor = false)
        for (h in dayBookDebit.debtorPayments) addIfNew(h.code, h.nameEn, h.nameTa, isDebtor = true)
        for (h in dayBookDebit.creditorPayments) addIfNew(h.code, h.nameEn, h.nameTa, isDebtor = false)

        // 5. From Union Account
        for (d in unionData.currDeductions) {
            addIfNew(d.id, d.nameEn, d.nameTa, isDebtor = true, cls = d.deductionClass)
            addIfNew(d.id, d.nameEn, d.nameTa, isDebtor = false, cls = d.deductionClass)
        }
        for (d in unionData.prevDeductions) {
            addIfNew(d.id, d.nameEn, d.nameTa, isDebtor = true, cls = d.deductionClass)
            addIfNew(d.id, d.nameEn, d.nameTa, isDebtor = false, cls = d.deductionClass)
        }
        for (d in unionData.closingDeductions) {
            addIfNew(d.id, d.nameEn, d.nameTa, isDebtor = true, cls = d.deductionClass)
            addIfNew(d.id, d.nameEn, d.nameTa, isDebtor = false, cls = d.deductionClass)
        }

        return list.sortedWith(compareBy({ !it.isDebtor }, { it.nameEn }))
    }
}

@Serializable
data class SavedHeadOption(
    val code: String,
    val nameEn: String,
    val nameTa: String,
    val isDebtor: Boolean, // true = debtor (receivable), false = creditor (payable)
    val defaultClass: DeductionClass = DeductionClass.A_GOODS
) {
    fun displayName(lang: AppLanguage = AppLanguage.ENGLISH): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.TAMIL -> nameTa.ifBlank { nameEn }
    }

    fun fullLabel(lang: AppLanguage = AppLanguage.ENGLISH): String {
        val typeTag = if (lang == AppLanguage.ENGLISH) {
            if (isDebtor) "[Debtor - Receivable]" else "[Creditor - Payable]"
        } else {
            if (isDebtor) "[வரவேண்டியது (Debtor)]" else "[கொடுபடவேண்டியது (Creditor)]"
        }
        return "${displayName(lang)} $typeTag"
    }
}

@Serializable
data class MultiSocietyContainer(
    val activeSocietyId: String,
    val societies: List<AuditProjectData>,
    val appLanguage: String = "TAMIL"
)
