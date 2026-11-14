package com.audit.rcgenerator.domain.engine

import com.audit.rcgenerator.domain.model.BalanceEffect
import com.audit.rcgenerator.domain.model.PostingRule

object DefaultPostingRules {

    fun getDefaultRules(): List<PostingRule> {
        return listOf(
            // Credit Heads (Part 1 Day Book)
            PostingRule("C01", "Local Sale", "உள்ளூர் விற்பனை", "Receipts 2b Local milk", BalanceEffect.NONE),
            PostingRule("C02", "Cattle Feed Sales", "மாட்டுத் தீவன விற்பனை", "Receipts 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C03", "By Products Sales", "உப பொருட்கள் விற்பனை", "Receipts 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C04", "Semen / FSS Sales", "தீவன விதை விற்பனை", "Receipts 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C05", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் வரவு", "Receipts 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C06", "Bank-1 Debit (Withdrawals)", "வங்கி பணம் எடுத்தது", "Contra Entry (Excl from R&C)", BalanceEffect.NONE),
            PostingRule("C07", "Mineral Mix Sales", "தாது உப்பு கலவை விற்பனை", "Receipts 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C08", "Milk Deficit Collection", "பால் பற்றாக்குறை வசூல்", "Receipts 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C09", "VCCB Loan", "வி.சி.சி.பி கடன் வரவு", "Receipts 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C10", "Excess", "உபரி வரவு", "Receipts 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C11", "EPF Member Deduction", "EPF உறுப்பினர் பிடித்தம்", "Receipts 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C12", "FBF Member Deduction", "FBF உறுப்பினர் பிடித்தம்", "Receipts 4b கொடுபட வேண்டியது", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C13", "Anna Insurance", "அண்ணா காப்பீடு பிடித்தம்", "Receipts 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C14", "Member Advance Collection", "உறுப்பினர் முன்பணம் வரவு", "Receipts 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C15", "Staff Festival Advance", "பணியாளர் பண்டிகை முன்பணம்", "Receipts 4a வரவேண்டிய இனங்கள்", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C16", "Paisa Varavu", "பைசா வரவு", "Receipts 1 Miscellaneous income", BalanceEffect.NONE),

            // Debit Heads (Part 2 Day Book)
            PostingRule("D01", "Milk Disbursement", "பால் பட்டுவாடா", "Payments 5a வரவேண்டிய இனங்கள்", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D02", "DR / Cleaning Materials", "சுத்தம் செய்யும் பொருட்கள்", "Payments 1 Trade expenses", BalanceEffect.NONE),
            PostingRule("D03", "Leave Salary", "விடுப்பு ஊதியம்", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D04", "Bicycle Allowance", "மிதிவண்டி படி", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D05", "Staff Salary", "பணியாளர்கள் சம்பளம்", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D06", "Travelling Allowance (TA)", "பயணப்படி", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D07", "Omission Paid", "விடுபட்டவை செலுத்தியது", "Payments 5b கொடுபட வேண்டியது", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("D08", "Daily Wage Worker", "தினக்கூலி பணியாளர் கூலி", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D09", "Typing and Print", "தட்டச்சு / அச்சு செலவு", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D10", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் பற்று", "Payments 5a வரவேண்டிய இனங்கள்", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D11", "Stationery", "எழுதுபொருள் செலவு", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D12", "Books and Forms", "பதிவேடுகள் & படிவங்கள்", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D13", "Electricity (EB Bill)", "மின்சார கட்டணம்", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D14", "Member Advance Disbursed", "உறுப்பினர் முன்பணம் பட்டுவாடா", "Payments 5a வரவேண்டிய இனங்கள்", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D15", "Can Welding", "கேன் வெல்டிங் செலவு", "Payments 1 Trade expenses", BalanceEffect.NONE),
            PostingRule("D16", "Pooja Expenses", "பூஜை செலவு", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D17", "Staff Uniform", "பணியாளர் சீருடை", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D18", "EPF Charges", "EPF நிர்வாக கட்டணங்கள்", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D19", "Pongal Parisu", "பொங்கல் பரிசு", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D20", "Deepavali Karunai Thogai", "தீபாவளி கருணை தொகை", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D21", "Audit Fees", "தணிக்கை கட்டணம்", "Payments Audit fee line", BalanceEffect.NONE),
            PostingRule("D22", "Xerox Expenses", "நகல் செலவு", "Payments 2 Establishment expenses", BalanceEffect.NONE),
            PostingRule("D23", "BMC Honourarium", "குளிர்விப்பு மைய மதிப்பூதியம்", "Payments 5a வரவேண்டிய இனங்கள்", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D24", "FBF Paid", "FBF செலுத்தியது", "Payments 5b கொடுபட வேண்டியது", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("D25", "EPF Paid", "EPF செலுத்தியது", "Payments 5b கொடுபட வேண்டியது", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("D26", "Bank Cash Deposit", "வங்கி கணக்கில் செலுத்தியது", "Contra Entry (Excl from R&C)", BalanceEffect.NONE),

            // Union Deduction Classes
            PostingRule("UD_FEED", "Union Deduction: Cattle Feed", "ஒன்றிய மாட்டுத் தீவனம்", "Payments 3b / Receipts 2d", BalanceEffect.NONE),
            PostingRule("UD_BYPROD", "Union Deduction: By-Products", "ஒன்றிய உப பொருட்கள்", "Payments 3c / Receipts 2e", BalanceEffect.NONE),
            PostingRule("UD_SEMEN", "Union Deduction: Semen / FSS", "ஒன்றிய விந்து உறை", "Payments 3d Purchases", BalanceEffect.NONE),
            PostingRule("UD_MED", "Union Deduction: Vetfen 600", "ஒன்றிய கால்நடை மருந்து", "Payments 3d Purchases", BalanceEffect.NONE),
            PostingRule("UD_ANNA", "Union Deduction: Anna Fund", "ஒன்றிய அண்ணா நிதி", "Payments 5a (Recoverable)", BalanceEffect.INCREASES_DEBTOR),
            PostingRule("UD_NLM", "Union Deduction: NLM Insurance", "ஒன்றிய NLM காப்பீடு", "Payments 5a (Recoverable)", BalanceEffect.INCREASES_DEBTOR),
            PostingRule("UD_ADV", "Union Deduction: Advance", "ஒன்றிய முன்பணம் கழிவு", "Payments 5b (Reduces Creditor)", BalanceEffect.REDUCES_CREDITOR),
            PostingRule("UD_TDS", "Union Deduction: TDS Q", "வருமான வரி பிடித்தம் TDS", "Payments 5a (TDS Receivable)", BalanceEffect.INCREASES_DEBTOR)
        )
    }
}

