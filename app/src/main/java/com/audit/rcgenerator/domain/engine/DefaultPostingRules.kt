package com.audit.rcgenerator.domain.engine

import com.audit.rcgenerator.domain.model.BalanceEffect
import com.audit.rcgenerator.domain.model.PostingRule

object DefaultPostingRules {

    fun getDefaultRules(): List<PostingRule> {
        return listOf(
            // Credit Heads (Part 1 Day Book)
            PostingRule("C01", "Local Sale", "உள்ளூர் விற்பனை", "Receipts 2b Local milk", "வரவுகள் 2b உள்ளூர் பால்", BalanceEffect.NONE),
            PostingRule("C02", "Cattle Feed Sales", "மாட்டுத் தீவன விற்பனை", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C03", "By Products Sales", "உப பொருட்கள் விற்பனை", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C04", "Semen / FSS Sales", "தீவன விதை விற்பனை", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C05", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் வரவு", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C06", "With Drawn Investments (Bank Debit)", "திரும்ப பெற்ற முதலீடுகள் (வங்கி பற்று)", "Receipts 6 திரும்ப பெற்ற முதலீடுகள்", "வரவுகள் 6 திரும்ப பெற்ற முதலீடுகள்", BalanceEffect.NONE),
            PostingRule("C07", "Mineral Mix Sales", "தாது உப்பு கலவை விற்பனை", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C08", "Milk Deficit Collection", "பால் பற்றாக்குறை வசூல்", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C09", "VCCB Loan", "வி.சி.சி.பி கடன் வரவு", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C10", "Excess", "உபரி வரவு", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C11", "Anna Insurance", "அண்ணா காப்பீடு", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C12", "Member Advance Collection", "உறுப்பினர் முன்பணம் வரவு", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C13", "EPF Member Deduction", "EPF பிடித்தம் வரவு", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C14", "FBF Member Deduction", "FBF பிடித்தம் வரவு", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C15", "Staff Festival Advance Collection", "பணியாளர் பண்டிகை முன்பணம்", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C16", "Bank Interest / Misc Income", "வங்கி வட்டி / இதர வரவு", "Receipts 1 Miscellaneous income", "வரவுகள் 1 இதர வரவுகள்", BalanceEffect.NONE),
            PostingRule("C17", "Payment Return (Bank Credit)", "பணம் திரும்பியது (வங்கி வரவு)", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C18", "Paisa Varavu", "பைசா வரவு", "Receipts 1 Miscellaneous income", "வரவுகள் 1 இதர வரவுகள்", BalanceEffect.NONE),

            // Debit Heads (Part 2 Day Book)
            PostingRule("D01", "Milk Disbursement", "பால் பட்டுவாடா", "Payments 5a வரவேண்டிய இனங்கள்", "செலவுகள் 5a வரவேண்டிய இனங்கள்", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D02", "DR / Cleaning Materials", "சுத்தம் செய்யும் பொருட்கள்", "Payments 1 Trade expenses", "செலவுகள் 1 வியாபாரச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D03", "Leave Salary", "விடுப்பு ஊதியம்", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D04", "Bicycle Allowance", "மிதிவண்டி படி", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D05", "Staff Salary", "பணியாளர்கள் சம்பளம்", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D06", "Travelling Allowance (TA)", "பயணப்படி", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D07", "Omission Paid", "விடுபட்டவை செலுத்தியது", "Payments 5b கொடுபட வேண்டியது", "செலவுகள் 5b கொடுபட வேண்டியது", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("D08", "Daily Wage Worker", "தினக்கூலி பணியாளர் கூலி", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D09", "Typing and Print", "தட்டச்சு / அச்சு செலவு", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D10", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் பற்று", "Payments 5a வரவேண்டிய இனங்கள்", "செலவுகள் 5a வரவேண்டிய இனங்கள்", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D11", "Stationery", "எழுதுபொருள் செலவு", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D12", "Books and Forms", "பதிவேடுகள் & படிவங்கள்", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D13", "EB Bill", "மின் கட்டணம்", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D14", "Pooja Expenses", "பூஜை செலவு", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D15", "Can Welding", "கேன் பற்றவைப்பு", "Payments 1 Trade expenses", "செலவுகள் 1 வியாபாரச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D16", "Staff Uniform", "சீருடை செலவு", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D17", "EPF Charges", "EPF நிர்வாக கட்டணம்", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D18", "Audit Fees", "தணிக்கைக் கட்டணம்", "Payments Audit fees", "செலவுகள் தணிக்கைக் கட்டணம்", BalanceEffect.NONE),
            PostingRule("D19", "Pongal Parisu", "பொங்கல் பரிசு", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D20", "Deepavali Karunai Thogai", "தீபாவளி கருணைத் தொகை", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D21", "Xerox", "நகல் (ஜெராக்ஸ்) செலவு", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D22", "Investments Made in Bank (Bank Credit)", "செய்யப்பட்ட முதலீடுகள் (வங்கி வரவு)", "Payments 6 செய்யப்பட்ட முதலீடுகள்", "செலவுகள் 6 செய்யப்பட்ட முதலீடுகள்", BalanceEffect.NONE),
            PostingRule("D23", "Bank Commission / Charges", "வங்கி சேவைக் கட்டணம்", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", BalanceEffect.NONE),
            PostingRule("D24", "Member Advance (Disbursement)", "உறுப்பினர் முன்பணம் வழங்கியது", "Payments 5a வரவேண்டிய இனங்கள்", "செலவுகள் 5a வரவேண்டிய இனங்கள்", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D25", "BMC Honorarium", "BMC கௌரவ ஊதியம்", "Payments 5a வரவேண்டிய இனங்கள்", "செலவுகள் 5a வரவேண்டிய இனங்கள்", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D26", "FBF Paid", "FBF செலுத்தியது", "Payments 5b கொடுபட வேண்டியது", "செலவுகள் 5b கொடுபட வேண்டியது", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("D27", "EPF Paid", "EPF செலுத்தியது", "Payments 5b கொடுபட வேண்டியது", "செலவுகள் 5b கொடுபட வேண்டியது", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true)
        )
    }
}
