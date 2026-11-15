package com.audit.rcgenerator.domain.engine

import com.audit.rcgenerator.domain.model.*

object SampleData {

    fun getTPD728Profile(): SocietyProfile {
        return SocietyProfile(
            id = "TPD_728_2024_25",
            societyNameEn = "TPD 728 Vellore Primary Milk Producers Cooperative Society",
            societyNameTa = "டி.பி.டி 728 வேலூர் தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம்",
            societyCode = "TPD 728",
            villageEn = "Vellore",
            villageTa = "வேலூர்",
            unionEn = "Tiruchirappalli District Milk Union",
            unionTa = "திருச்சிராப்பள்ளி மாவட்ட கூட்டுறவு பால் உற்பத்தியாளர்கள் ஒன்றியம்",
            financialYear = "2024-2025",
            previousFinancialYear = "2023-2024",
            auditorName = "K. Ramanathan",
            auditorDesignationEn = "Cooperative Audit Officer",
            auditorDesignationTa = "கூட்டுறவு தணிக்கை அலுவலர்",
            auditDate = "14-11-2026",
            notes = "Acceptance test dataset matching official audit statement"
        )
    }

    fun getTPD728PreviousYearData(): PreviousYearData {
        return PreviousYearData(
            financialYear = "2023-2024",
            openingBalance = "0.00",
            totalReceipts = "36621949.87",
            grandTotalReceipts = "36627337.87",
            closingBalance = "5388.00", // Current opening balance must equal previous closing balance!
            totalPayments = "36628539.57",
            grandTotalPayments = "36633927.57",
            receiptLines = listOf(
                PreviousYearLine("1", "Miscellaneous Income", "இதர வரவுகள்", "1250.00"),
                PreviousYearLine("2a", "Union Milk Gross Sales", "ஒன்றிய பால் விற்பனை", "36100000.00"),
                PreviousYearLine("2b", "Local Milk Sales", "உள்ளூர் பால் விற்பனை", "72000.00"),
                PreviousYearLine("2c", "Free Milk to Employees", "ஊழியர் இலவச பால் மதிப்பு", "4800.00"),
                PreviousYearLine("2d", "Cattle Feed Resale", "மாட்டுத் தீவன விற்பனை", "145200.00"),
                PreviousYearLine("2e", "By-Products Resale", "உப பொருட்கள் விற்பனை", "42100.00"),
                PreviousYearLine("3", "Milk Shortage Recoverable", "பால் பற்றாக்குறை மதிப்பு", "1850.00"),
                PreviousYearLine("4a", "Sundry Debtors Collection", "வரவேண்டிய இனங்கள் வசூல்", "210000.00"),
                PreviousYearLine("4b", "Sundry Creditors Receipts", "கொடுபட வேண்டியது வரவு", "44749.87"),
                PreviousYearLine("5", "Capital Returned from Union", "பங்குத் தொகை திரும்பப் பெற்றது", "0.00"),
                PreviousYearLine("6", "With Drawn Investments", "திரும்ப பெற்ற முதலீடுகள்", "0.00")
            ),
            paymentLines = listOf(
                PreviousYearLine("1", "Trade Expenses", "வியாபாரச் செலவுகள்", "22100.00"),
                PreviousYearLine("2", "Establishment & Contingencies", "நிர்வாக மற்றும் இதர செலவுகள்", "342000.00"),
                PreviousYearLine("2b", "Audit Fees", "தணிக்கைக் கட்டணம்", "11500.00"),
                PreviousYearLine("3a", "Milk Purchase Amount", "பால் கொள்முதல் பட்டுவாடா", "35010000.00"),
                PreviousYearLine("3b", "Cattle Feed Purchase", "மாட்டுத் தீவனம் கொள்முதல்", "145200.00"),
                PreviousYearLine("3c", "By-Products Purchase", "உப பொருட்கள் கொள்முதல்", "42100.00"),
                PreviousYearLine("3d", "A-Centre & Other Purchases", "A சென்டர் மற்றும் இதர கொள்முதல்", "18000.00"),
                PreviousYearLine("4", "Deposits Paid & Implements", "வைப்புத் தொகை / கருவிகள்", "12000.00"),
                PreviousYearLine("5a", "Sundry Debtors Additions", "வரவேண்டிய இனங்கள் அதிகரிப்பு", "925639.57"),
                PreviousYearLine("5b", "Sundry Creditors Payments", "கொடுபட வேண்டியது வழங்கல்", "100000.00"),
                PreviousYearLine("6", "Capital Invested in Union", "பங்குத் தொகை செலுத்தியது", "0.00"),
                PreviousYearLine("7", "Investments Made in Bank", "செய்யப்பட்ட முதலீடுகள்", "0.00")
            )
        )
    }

    fun getTPD728MilkData(): MilkData {
        return MilkData(
            purchaseLitres = "920075.00",
            purchaseAmount = "34780000.00",
            localSaleLitres = "2000.00",
            localSaleAmount = "78500.00",
            unionSaleLitres = "917900.00",
            unionSaleGrossAmount = "35860000.00",
            freeMilkLitres = "100.00",
            freeMilkAmount = "5200.00",
            manualShortageRate = "38.00",
            manualShortageAmount = "2850.00"
        )
    }

    fun getTPD728UnionAccountData(): UnionAccountData {
        val standardDeds = listOf(
            UnionDeductionItem("UD1", "Cattle Feed", "மாட்டுத் தீவனம்", "139419.36", DeductionClass.A_GOODS, resoldToMembersAtCost = true),
            UnionDeductionItem("UD2", "By-Product", "உப பொருட்கள்", "38487.48", DeductionClass.A_GOODS, resoldToMembersAtCost = true),
            UnionDeductionItem("UD3", "Advance", "முன்பணம் கழிவு", "50000.00", DeductionClass.C_ADVANCE),
            UnionDeductionItem("UD4", "TDS Q", "வருமான வரி பிடித்தம் TDS", "35860.00", DeductionClass.D_TAX),
            UnionDeductionItem("UD5", "Vetfen 600 Medicine", "கால்நடை மருந்து Vetfen 600", "4500.00", DeductionClass.A_GOODS),
            UnionDeductionItem("UD6", "NLM Insurance", "NLM காப்பீடு", "8200.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("UD7", "Ex Gratia", "கருணைத் தொகை", "12000.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("UD8", "Kalaignar Fund", "கலைஞர் நிதி", "5000.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("UD9", "Flag Day", "கொடி நாள் நிதி", "2500.00", DeductionClass.B_RECOVERIES),
            UnionDeductionItem("UD10", "Mineral Mixture", "தாது உப்பு கலவை", "6800.00", DeductionClass.A_GOODS),
            UnionDeductionItem("UD11", "MPCS Incentive", "ஊக்கத்தொகை வரவு", "15000.00", DeductionClass.E_UNCLASSIFIED, isAddition = true),
            UnionDeductionItem("UD12", "Semen FSS", "விந்து உறை / தீவன விதை", "3200.00", DeductionClass.A_GOODS),
            UnionDeductionItem("UD13", "N2 (Liquid Nitrogen)", "திரவ நைட்ரஜன் N2", "1800.00", DeductionClass.E_UNCLASSIFIED)
        )
        return UnionAccountData(
            prevGross = "145000.00",
            currGross = "35860000.00",
            currDeductions = standardDeds,
            closingGrossDue = "212233.16",
            actualBankReceived = "35500000.00",
            openingReceivable = "145000.00",
            deductions = standardDeds,
            paymentsReceived = "35500000.00"
        )
    }

    fun getTPD728DayBookCredit(): DayBookCreditPart {
        return DayBookCreditPart(
            paisaVaravu = "420.00",
            bankWithdrawalsContra = "450000.00",
            debtorReceipts = listOf(
                HeadEntry("C02", "Cattle Feed Sales", "மாட்டுத் தீவன விற்பனை", "45000.00"),
                HeadEntry("C03", "By Products Sales", "உப பொருட்கள் விற்பனை", "12000.00"),
                HeadEntry("C04", "Semen Sales", "விந்து உறை விற்பனை", "8500.00"),
                HeadEntry("C07", "Mineral Mix Sales", "தாது உப்பு கலவை விற்பனை", "14500.00"),
                HeadEntry("C13", "Anna Insurance", "அண்ணா காப்பீடு பிடித்தம்", "18880.00"),
                HeadEntry("C08", "Milk Deficit Collection", "பால் பற்றாக்குறை வசூல்", "7500.00"),
                HeadEntry("C14", "Member Advance", "உறுப்பினர் முன்பணம் வரவு", "65000.00"),
                HeadEntry("C15", "Staff Festival Advance", "பணியாளர் பண்டிகை முன்பணம்", "35500.00")
            ),
            creditorReceipts = listOf(
                HeadEntry("C05", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் வரவு", "12500.00"),
                HeadEntry("C10", "Excess", "உபரி வரவு", "4371.56"),
                HeadEntry("C11", "EPF Member Deduction", "EPF உறுப்பினர் பிடித்தம்", "14200.00"),
                HeadEntry("C12", "FBF Member Deduction", "FBF உறுப்பினர் பிடித்தம்", "6500.00"),
                HeadEntry("C09", "VCCB Loan", "வி.சி.சி.பி கடன் வரவு", "10000.00")
            )
        )
    }

    fun getTPD728DayBookDebit(): DayBookDebitPart {
        return DayBookDebitPart(
            tradeExpenses = listOf(
                HeadEntry("D15", "Can Welding", "பால் கேன் வெல்டிங் செலவு", "11250.00"),
                HeadEntry("D02", "DR / Cleaning Materials", "சுத்தம் செய்யும் பொருட்கள்", "7850.00")
            ),
            ecExpenses = listOf(
                HeadEntry("D03", "Leave Salary", "விடுப்பு ஊதியம்", "18000.00"),
                HeadEntry("D04", "Bicycle Allowance", "மிதிவண்டி படி", "4800.00"),
                HeadEntry("D05", "Staff Salary", "பணியாளர்கள் சம்பளம்", "192000.00"),
                HeadEntry("D06", "Travelling Allowance (TA)", "பயணப்படி", "9500.00"),
                HeadEntry("D08", "Daily Wage Worker", "தினக்கூலி பணியாளர் கூலி", "24000.00"),
                HeadEntry("D09", "Typing and Print", "தட்டச்சு / அச்சு செலவு", "6800.00"),
                HeadEntry("D11", "Stationery", "எழுதுபொருள் செலவு", "7500.00"),
                HeadEntry("D12", "Books and Forms", "பதிவேடுகள் & படிவங்கள்", "6400.00"),
                HeadEntry("D13", "Electricity (EB Bill)", "மின்சார கட்டணம்", "14200.00"),
                HeadEntry("D16", "Pooja Expenses", "பூஜை செலவு", "3500.00"),
                HeadEntry("D17", "Staff Uniform", "பணியாளர் சீருடை", "7200.00"),
                HeadEntry("D18", "EPF Charges", "EPF நிர்வாக கட்டணங்கள்", "12800.00"),
                HeadEntry("D19", "Pongal Parisu", "பொங்கல் பரிசு", "15000.00"),
                HeadEntry("D20", "Deepavali Karunai Thogai", "தீபாவளி கருணை தொகை", "14000.00"),
                HeadEntry("D22", "Xerox Expenses", "நகல் செலவு", "2500.00")
            ),
            auditFees = "12500.00",
            debtorPayments = listOf(
                HeadEntry("D01", "Disbursement of Milk", "பால் பட்டுவாடா வழங்கல்", "780000.00"),
                HeadEntry("D10", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் பற்று", "25000.00"),
                HeadEntry("D14", "Member Advance Disbursed", "உறுப்பினர் முன்பணம் பட்டுவாடா", "95000.00"),
                HeadEntry("D23", "BMC Honourarium", "குளிர்விப்பு மைய மதிப்பூதியம்", "24850.00")
            ),
            creditorPayments = listOf(
                HeadEntry("D07", "Omission Paid", "விடுபட்டவை செலுத்தியது", "8500.00"),
                HeadEntry("D24", "FBF Paid", "FBF செலுத்தியது", "22500.00"),
                HeadEntry("D25", "EPF Paid", "EPF செலுத்தியது", "76719.56")
            ),
            bankCashDepositsContra = "320000.00"
        )
    }

    fun getTPD728BankAccountData(): BankAccountData {
        return BankAccountData(
            bankOpeningBalance = "4298.00",
            bankClosingBalancePassBook = "35374948.00",
            cashInHandOpening = "1090.00",
            cashInHandClosing = "1000.00",
            unionBillReceivedIntoBank = "35500000.00",
            bankInterestMiscIncome = "1000.00",
            cashDepositedIntoBank = "320000.00",
            bankWithdrawals = "450000.00",
            bankCommissionExpenses = "350.00"
        )
    }

    fun getTPD728ManualLines(): List<ManualRcLine> {
        return listOf(
            ManualRcLine("M1", "A-Centre & Other Purchases", "A சென்டர் மற்றும் இதர கொள்முதல்", "52", "Sch 12", "14500.00", false, "PURCHASES"),
            ManualRcLine("M2", "Deposits Paid & Implements", "வைப்புத் தொகை / கருவிகள் கொள்முதல்", "54", "Sch 13", "8500.00", false, "DEPOSITS")
        )
    }

    fun getTPD728DebtorOpeningHeads(): List<HeadEntry> {
        return listOf(
            HeadEntry("D_FEED", "Cattle Feed Debtor", "மாட்டுத் தீவனம் நிலுவை", "12500.00"),
            HeadEntry("D_BYPROD", "By-Products Debtor", "உப பொருட்கள் நிலுவை", "4500.00"),
            HeadEntry("D_SEMEN", "Semen Debtor", "விந்து உறை நிலுவை", "1200.00"),
            HeadEntry("D_MINERAL", "Mineral Mix Debtor", "தாது உப்பு கலவை நிலுவை", "3400.00"),
            HeadEntry("D_INSURANCE", "Anna Insurance Debtor", "அண்ணா காப்பீடு நிலுவை", "5600.00"),
            HeadEntry("D_DEFICIT", "Milk Deficit Debtor", "பால் பற்றாக்குறை நிலுவை", "2800.00"),
            HeadEntry("D_MEM_ADV", "Member Advance Debtor", "உறுப்பினர் முன்பணம் நிலுவை", "45000.00"),
            HeadEntry("D_FEST_ADV", "Staff Festival Advance Debtor", "பணியாளர் பண்டிகை முன்பணம் நிலுவை", "15000.00"),
            HeadEntry("D_SEC_REC", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் (வரவேண்டியது)", "8000.00"),
            HeadEntry("D_TDS", "TDS Receivable", "வருமான வரி பிடித்தம் (TDS நிலுவை)", "32000.00")
        )
    }

    fun getTPD728CreditorOpeningHeads(): List<HeadEntry> {
        return listOf(
            HeadEntry("C_SEC_PAY", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் (கொடுபட வேண்டியது)", "6500.00"),
            HeadEntry("C_EXCESS", "Excess Creditor", "உபரி நிலுவை", "2450.00"),
            HeadEntry("C_EPF", "EPF Member Deduction Creditor", "EPF உறுப்பினர் பிடித்தம் நிலுவை", "18500.00"),
            HeadEntry("C_FBF", "FBF Member Deduction Creditor", "FBF உறுப்பினர் பிடித்தம் நிலுவை", "7800.00"),
            HeadEntry("C_VCCB", "VCCB Loan Creditor", "வி.சி.சி.பி கடன் நிலுவை", "14000.00")
        )
    }

    fun getTPD728Observations(): List<AuditObservation> {
        return listOf(
            AuditObservation(
                id = "OBS_1",
                sNo = 1,
                observationEn = "Previous year comparative figures verified against 2023-24 audited R&C statement and found in order.",
                observationTa = "முந்தைய ஆண்டின் ஒப்பீட்டு விவரங்கள் 2023-24 தணிக்கை செய்யப்பட்ட அறிக்கையுடன் சரிபார்க்கப்பட்டு சரியாக உள்ளது.",
                auditorRemarkEn = "Verified and agreed",
                auditorRemarkTa = "சரிபார்க்கப்பட்டு ஏற்கப்பட்டது",
            ),
            AuditObservation(
                id = "OBS_2",
                sNo = 2,
                observationEn = "Cattle feed and by-product resale to members match purchases at cost with zero margin.",
                observationTa = "உறுப்பினர்களுக்கு வழங்கப்பட்ட மாட்டுத் தீவனம் மற்றும் உபபொருட்கள் கொள்முதல் விலையிலேயே அடக்கவிலையில் வழங்கப்பட்டுள்ளன.",
                auditorRemarkEn = "In compliance with cooperative rules",
                auditorRemarkTa = "கூட்டுறவு விதிகளின்படி உள்ளது",
            ),
            AuditObservation(
                id = "OBS_3",
                sNo = 3,
                observationEn = "Physical cash in hand and bank passbook balances reconcile with zero unreconciled difference.",
                observationTa = "ஆண்டு இறுதி கைரொக்கம் மற்றும் வங்கி இருப்பு ஆகியவை சமரச வித்தியாசம் ஏதுமின்றி துல்லியமாகப் பொருந்துகின்றன.",
                auditorRemarkEn = "Satisfactory",
                auditorRemarkTa = "திருப்திகரமாக உள்ளது",
            )
        )
    }

    fun getSampleProjectData(id: String = "TPD_728_2024_25"): AuditProjectData {
        return AuditProjectData(
            profile = getTPD728Profile().copy(id = id),
            previousYearData = getTPD728PreviousYearData(),
            milkData = getTPD728MilkData(),
            dayBookCredit = getTPD728DayBookCredit(),
            dayBookDebit = getTPD728DayBookDebit(),
            unionData = getTPD728UnionAccountData(),
            bankData = getTPD728BankAccountData(),
            manualLines = getTPD728ManualLines(),
            debtorOpeningHeads = getTPD728DebtorOpeningHeads(),
            creditorOpeningHeads = getTPD728CreditorOpeningHeads(),
            observations = getTPD728Observations(),
            postingRules = DefaultPostingRules.getDefaultRules()
        )
    }
}
