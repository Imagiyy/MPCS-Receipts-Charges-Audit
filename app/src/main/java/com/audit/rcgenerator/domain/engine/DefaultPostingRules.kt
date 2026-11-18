package com.audit.rcgenerator.domain.engine

import com.audit.rcgenerator.domain.model.BalanceEffect
import com.audit.rcgenerator.domain.model.PostingRule

object DefaultPostingRules {

    fun getDefaultRules(): List<PostingRule> {
        return listOf(
            // Credit Heads (Part 1 Day Book - Receipts & Collections)
            PostingRule(
                headCode = "C01",
                headNameEn = "Local Sale",
                headNameTa = "உள்ளூர் விற்பனை",
                defaultRcLine = "Receipts 2b Local milk",
                rcLineTa = "வரவுகள் 2b உள்ளூர் பால்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Receipts 2b Local milk (உள்ளூர் பால் விற்பனை)")
            ),
            PostingRule(
                headCode = "C02",
                headNameEn = "Cattle Feed Sales",
                headNameTa = "மாட்டுத் தீவன விற்பனை",
                defaultRcLine = "Receipts 4a வரவேண்டிய இனங்கள்",
                rcLineTa = "வரவுகள் 4a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.REDUCES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Receipts 4a Sundry Debtors (வரவேண்டிய இனங்கள்)",
                    "Receipts 2d Cattle Feed Resale (மாட்டுத் தீவன விற்பனை)",
                    "Schedule 5 Debtors (அட்டவணை 5)"
                ),
                balanceEffects = listOf(BalanceEffect.REDUCES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "C03",
                headNameEn = "By Products Sales",
                headNameTa = "உப பொருட்கள் விற்பனை",
                defaultRcLine = "Receipts 4a வரவேண்டிய இனங்கள்",
                rcLineTa = "வரவுகள் 4a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.REDUCES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Receipts 4a Sundry Debtors (வரவேண்டிய இனங்கள்)",
                    "Receipts 2e By-Products Resale (உப பொருட்கள் விற்பனை)",
                    "Schedule 5 Debtors (அட்டவணை 5)"
                ),
                balanceEffects = listOf(BalanceEffect.REDUCES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "C04",
                headNameEn = "Semen / FSS Sales",
                headNameTa = "தீவன விதை விற்பனை",
                defaultRcLine = "Receipts 4a வரவேண்டிய இனங்கள்",
                rcLineTa = "வரவுகள் 4a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.REDUCES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Receipts 4a Sundry Debtors (வரவேண்டிய இனங்கள்)",
                    "Schedule 5 Debtors (அட்டவணை 5)"
                ),
                balanceEffects = listOf(BalanceEffect.REDUCES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "C05",
                headNameEn = "Secretary Advance (Payable)",
                headNameTa = "செயலாளர் முன்பணம் வரவு",
                defaultRcLine = "Receipts 4b கொடுபட வேண்டியது",
                rcLineTa = "வரவுகள் 4b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Receipts 4b Sundry Creditors (கொடுபட வேண்டியது)",
                    "Schedule 6 Creditors (அட்டவணை 6)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_CREDITOR),
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "C06",
                headNameEn = "With Drawn Investments (Bank Debit)",
                headNameTa = "திரும்ப பெற்ற முதலீடுகள் (வங்கி பற்று)",
                defaultRcLine = "Receipts 6 திரும்ப பெற்ற முதலீடுகள்",
                rcLineTa = "வரவுகள் 6 திரும்ப பெற்ற முதலீடுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf(
                    "Receipts 6 Withdrawn Investments (திரும்ப பெற்ற முதலீடுகள்)",
                    "Bank Account Debit Contra (வங்கி பற்று)"
                )
            ),
            PostingRule(
                headCode = "C07",
                headNameEn = "Mineral Mix Sales",
                headNameTa = "தாது உப்பு கலவை விற்பனை",
                defaultRcLine = "Receipts 4a வரவேண்டிய இனங்கள்",
                rcLineTa = "வரவுகள் 4a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.REDUCES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Receipts 4a Sundry Debtors (வரவேண்டிய இனங்கள்)",
                    "Schedule 5 Debtors (அட்டவணை 5)"
                ),
                balanceEffects = listOf(BalanceEffect.REDUCES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "C08",
                headNameEn = "Milk Deficit Collection",
                headNameTa = "பால் பற்றாக்குறை வசூல்",
                defaultRcLine = "Receipts 4a வரவேண்டிய இனங்கள்",
                rcLineTa = "வரவுகள் 4a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.REDUCES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Receipts 4a Sundry Debtors", "Schedule 5 Debtors"),
                balanceEffects = listOf(BalanceEffect.REDUCES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "C09",
                headNameEn = "VCCB Loan",
                headNameTa = "வி.சி.சி.பி கடன் வரவு",
                defaultRcLine = "Receipts 4b கொடுபட வேண்டியது",
                rcLineTa = "வரவுகள் 4b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Receipts 4b Sundry Creditors", "Schedule 6 Creditors"),
                balanceEffects = listOf(BalanceEffect.INCREASES_CREDITOR),
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "C10",
                headNameEn = "Excess",
                headNameTa = "உபரி வரவு",
                defaultRcLine = "Receipts 4b கொடுபட வேண்டியது",
                rcLineTa = "வரவுகள் 4b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Receipts 4b Sundry Creditors", "Schedule 6 Creditors"),
                balanceEffects = listOf(BalanceEffect.INCREASES_CREDITOR),
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "C11",
                headNameEn = "Anna Insurance",
                headNameTa = "அண்ணா காப்பீடு",
                defaultRcLine = "Receipts 4a வரவேண்டிய இனங்கள்",
                rcLineTa = "வரவுகள் 4a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.REDUCES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Receipts 4a Sundry Debtors", "Schedule 5 Debtors"),
                balanceEffects = listOf(BalanceEffect.REDUCES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "C12",
                headNameEn = "Member Advance Collection",
                headNameTa = "உறுப்பினர் முன்பணம் வரவு",
                defaultRcLine = "Receipts 4a வரவேண்டிய இனங்கள்",
                rcLineTa = "வரவுகள் 4a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.REDUCES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Receipts 4a Sundry Debtors", "Schedule 5 Debtors"),
                balanceEffects = listOf(BalanceEffect.REDUCES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "C13",
                headNameEn = "EPF Member Deduction",
                headNameTa = "EPF பிடித்தம் வரவு",
                defaultRcLine = "Receipts 4b கொடுபட வேண்டியது",
                rcLineTa = "வரவுகள் 4b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Receipts 4b Sundry Creditors", "Schedule 6 Creditors"),
                balanceEffects = listOf(BalanceEffect.INCREASES_CREDITOR),
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "C14",
                headNameEn = "FBF Member Deduction",
                headNameTa = "FBF பிடித்தம் வரவு",
                defaultRcLine = "Receipts 4b கொடுபட வேண்டியது",
                rcLineTa = "வரவுகள் 4b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Receipts 4b Sundry Creditors", "Schedule 6 Creditors"),
                balanceEffects = listOf(BalanceEffect.INCREASES_CREDITOR),
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "C15",
                headNameEn = "Staff Festival Advance Collection",
                headNameTa = "பணியாளர் பண்டிகை முன்பணம்",
                defaultRcLine = "Receipts 4a வரவேண்டிய இனங்கள்",
                rcLineTa = "வரவுகள் 4a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.REDUCES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Receipts 4a Sundry Debtors", "Schedule 5 Debtors"),
                balanceEffects = listOf(BalanceEffect.REDUCES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "C16",
                headNameEn = "Bank Interest / Misc Income",
                headNameTa = "வங்கி வட்டி / இதர வரவு",
                defaultRcLine = "Receipts 1 Miscellaneous income",
                rcLineTa = "வரவுகள் 1 இதர வரவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Receipts 1 Miscellaneous income", "Schedule 1 Misc Income")
            ),
            PostingRule(
                headCode = "C17",
                headNameEn = "Payment Return (Bank Credit)",
                headNameTa = "பணம் திரும்பியது (வங்கி வரவு)",
                defaultRcLine = "Receipts 4b கொடுபட வேண்டியது",
                rcLineTa = "வரவுகள் 4b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Receipts 4b Sundry Creditors (கொடுபட வேண்டியது)",
                    "Schedule 6 Creditors (மறுபட்டுவாடா செய்ய வேண்டியது)",
                    "Bank Passbook Credit (வங்கி ஒப்புரவு)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_CREDITOR),
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "C18",
                headNameEn = "Paisa Varavu",
                headNameTa = "பைசா வரவு",
                defaultRcLine = "Receipts 1 Miscellaneous income",
                rcLineTa = "வரவுகள் 1 இதர வரவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Receipts 1 Miscellaneous income", "Schedule 1 Misc Income")
            ),

            // Debit Heads (Part 2 Day Book - Payments & Expenses)
            PostingRule(
                headCode = "D01",
                headNameEn = "Milk Disbursement",
                headNameTa = "பால் பட்டுவாடா",
                defaultRcLine = "Payments 5a வரவேண்டிய இனங்கள்",
                rcLineTa = "செலவுகள் 5a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.INCREASES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Payments 3a Milk Purchase Amount (பால் கொள்முதல் பட்டுவாடா)",
                    "Payments 5a Sundry Debtors (வரவேண்டிய இனங்கள்)",
                    "Schedule 11 Milk Purchase"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "D02",
                headNameEn = "DR / Cleaning Materials",
                headNameTa = "சுத்தம் செய்யும் பொருட்கள்",
                defaultRcLine = "Payments 1 Trade expenses",
                rcLineTa = "செலவுகள் 1 வியாபாரச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 1 Trade expenses", "Schedule 8 Trade Expenses")
            ),
            PostingRule(
                headCode = "D03",
                headNameEn = "Leave Salary",
                headNameTa = "விடுப்பு ஊதியம்",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D04",
                headNameEn = "Bicycle Allowance",
                headNameTa = "மிதிவண்டி படி",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D05",
                headNameEn = "Staff Salary",
                headNameTa = "பணியாளர்கள் சம்பளம்",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D06",
                headNameEn = "Travelling Allowance (TA)",
                headNameTa = "பயணப்படி",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D07",
                headNameEn = "Omission Paid",
                headNameTa = "விடுபட்டவை செலுத்தியது",
                defaultRcLine = "Payments 5b கொடுபட வேண்டியது",
                rcLineTa = "செலவுகள் 5b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.REDUCES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Payments 5b Sundry Creditors", "Schedule 6 Creditors"),
                balanceEffects = listOf(BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "D08",
                headNameEn = "Daily Wage Worker",
                headNameTa = "தினக்கூலி பணியாளர் கூலி",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D09",
                headNameEn = "Typing and Print",
                headNameTa = "தட்டச்சு / அச்சு செலவு",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D10",
                headNameEn = "Secretary Advance (Receivable)",
                headNameTa = "செயலாளர் முன்பணம் பற்று",
                defaultRcLine = "Payments 5a வரவேண்டிய இனங்கள்",
                rcLineTa = "செலவுகள் 5a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.INCREASES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Payments 5a Sundry Debtors", "Schedule 5 Debtors"),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "D11",
                headNameEn = "Stationery",
                headNameTa = "எழுதுபொருள் செலவு",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D12",
                headNameEn = "Books and Forms",
                headNameTa = "பதிவேடுகள் & படிவங்கள்",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D13",
                headNameEn = "EB Bill",
                headNameTa = "மின் கட்டணம்",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D14",
                headNameEn = "Pooja Expenses",
                headNameTa = "பூஜை செலவு",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D15",
                headNameEn = "Can Welding",
                headNameTa = "கேன் பற்றவைப்பு",
                defaultRcLine = "Payments 1 Trade expenses",
                rcLineTa = "செலவுகள் 1 வியாபாரச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 1 Trade expenses", "Schedule 8 Trade Expenses")
            ),
            PostingRule(
                headCode = "D16",
                headNameEn = "Staff Uniform",
                headNameTa = "சீருடை செலவு",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D17",
                headNameEn = "EPF Charges",
                headNameTa = "EPF நிர்வாக கட்டணம்",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D18",
                headNameEn = "Audit Fees",
                headNameTa = "தணிக்கைக் கட்டணம்",
                defaultRcLine = "Payments Audit fees",
                rcLineTa = "செலவுகள் தணிக்கைக் கட்டணம்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2b Audit fees", "Schedule 10 Audit Fees")
            ),
            PostingRule(
                headCode = "D19",
                headNameEn = "Pongal Parisu",
                headNameTa = "பொங்கல் பரிசு",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D20",
                headNameEn = "Deepavali Karunai Thogai",
                headNameTa = "தீபாவளி கருணைத் தொகை",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D21",
                headNameEn = "Xerox",
                headNameTa = "நகல் (ஜெராக்ஸ்) செலவு",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 2 Establishment expenses", "Schedule 9 E&C Expenses")
            ),
            PostingRule(
                headCode = "D22",
                headNameEn = "Investments Made in Bank (Bank Credit)",
                headNameTa = "செய்யப்பட்ட முதலீடுகள் (வங்கி வரவு)",
                defaultRcLine = "Payments 6 செய்யப்பட்ட முதலீடுகள்",
                rcLineTa = "செலவுகள் 6 செய்யப்பட்ட முதலீடுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf(
                    "Payments 7 Investments Made in Bank (செய்யப்பட்ட முதலீடுகள்)",
                    "Bank Passbook Credit Contra (வங்கி வரவு)"
                )
            ),
            PostingRule(
                headCode = "D23",
                headNameEn = "Bank Commission / Charges",
                headNameTa = "வங்கி சேவைக் கட்டணம்",
                defaultRcLine = "Payments 2 Establishment expenses",
                rcLineTa = "செலவுகள் 2 நிர்வாகச் செலவுகள்",
                balanceEffect = BalanceEffect.NONE,
                targetRcLines = listOf("Payments 1 Trade expenses", "Schedule 8 Trade Expenses")
            ),
            PostingRule(
                headCode = "D24",
                headNameEn = "Member Advance (Disbursement)",
                headNameTa = "உறுப்பினர் முன்பணம் வழங்கியது",
                defaultRcLine = "Payments 5a வரவேண்டிய இனங்கள்",
                rcLineTa = "செலவுகள் 5a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.INCREASES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Payments 5a Sundry Debtors", "Schedule 5 Debtors"),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "D25",
                headNameEn = "BMC Honorarium",
                headNameTa = "BMC கௌரவ ஊதியம்",
                defaultRcLine = "Payments 5a வரவேண்டிய இனங்கள்",
                rcLineTa = "செலவுகள் 5a வரவேண்டிய இனங்கள்",
                balanceEffect = BalanceEffect.INCREASES_DEBTOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Payments 5a Sundry Debtors", "Schedule 5 Debtors"),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR),
                affectsSchedule5Debtors = true
            ),
            PostingRule(
                headCode = "D26",
                headNameEn = "FBF Paid",
                headNameTa = "FBF செலுத்தியது",
                defaultRcLine = "Payments 5b கொடுபட வேண்டியது",
                rcLineTa = "செலவுகள் 5b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.REDUCES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Payments 5b Sundry Creditors", "Schedule 6 Creditors"),
                balanceEffects = listOf(BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "D27",
                headNameEn = "EPF Paid",
                headNameTa = "EPF செலுத்தியது",
                defaultRcLine = "Payments 5b கொடுபட வேண்டியது",
                rcLineTa = "செலவுகள் 5b கொடுபட வேண்டியது",
                balanceEffect = BalanceEffect.REDUCES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf("Payments 5b Sundry Creditors", "Schedule 6 Creditors"),
                balanceEffects = listOf(BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule6Creditors = true
            ),

            // Union Account Deductions (Section C - Multi-place Effects)
            PostingRule(
                headCode = "U01",
                headNameEn = "Anna Fund (Union Deduction)",
                headNameTa = "அண்ணா நிதி பிடித்தம் (ஒன்றியம்)",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "U02",
                headNameEn = "By-Product (Union Deduction)",
                headNameTa = "உப பொருட்கள் பிடித்தம் (ஒன்றியம்)",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)",
                    "Payments 3c By-Products Purchase"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "U04",
                headNameEn = "TDS Q (Union Deduction)",
                headNameTa = "டி.டி.எஸ் வரிப் பிடித்தம் (ஒன்றியம்)",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "U05",
                headNameEn = "Vetfen 600 Medicine (Union Deduction)",
                headNameTa = "கால்நடை மருந்து Vetfen 600 பிடித்தம்",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "U06",
                headNameEn = "NLM Insurance (Union Deduction)",
                headNameTa = "தேசிய கால்நடை காப்பீடு (ஒன்றியம்)",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "U07",
                headNameEn = "Ex Gratia (Union Deduction)",
                headNameTa = "கருணைத் தொகை பிடித்தம் (ஒன்றியம்)",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "U08",
                headNameEn = "Kalaignar Fund (Union Deduction)",
                headNameTa = "கலைஞர் நிதி பிடித்தம் (ஒன்றியம்)",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "U09",
                headNameEn = "Cattle Feed (Union Deduction)",
                headNameTa = "மாட்டுத் தீவனம் பிடித்தம் (ஒன்றியம்)",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)",
                    "Payments 3b Cattle Feed Purchase"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            ),
            PostingRule(
                headCode = "U10",
                headNameEn = "Mineral Mixture (Union Deduction)",
                headNameTa = "தாது உப்பு கலவை பிடித்தம் (ஒன்றியம்)",
                defaultRcLine = "Union Section C Deductions",
                rcLineTa = "ஒன்றிய பிரிவு C பிடித்தங்கள்",
                balanceEffect = BalanceEffect.INCREASES_CREDITOR,
                isDebtorOrCreditorLink = true,
                targetRcLines = listOf(
                    "Union Section C (ஒன்றிய விற்பனை பிடித்தம்)",
                    "Schedule 5 Debtors (அட்டவணை 5)",
                    "Schedule 6 Creditors (அட்டவணை 6)"
                ),
                balanceEffects = listOf(BalanceEffect.INCREASES_DEBTOR, BalanceEffect.INCREASES_CREDITOR, BalanceEffect.REDUCES_CREDITOR),
                affectsSchedule5Debtors = true,
                affectsSchedule6Creditors = true
            )
        )
    }
}
