package com.audit.rcgenerator.domain.engine

import com.audit.rcgenerator.domain.model.BalanceEffect
import com.audit.rcgenerator.domain.model.PostingRule

object DefaultPostingRules {

    fun getDefaultRules(): List<PostingRule> {
        return listOf(
            // Credit Heads (Part 1 Day Book)
            PostingRule("C01", "Local Sale", "உள்ளூர் விற்பனை", "स्थानीय दुग्ध विक्रय", "Receipts 2b Local milk", "வரவுகள் 2b உள்ளூர் பால்", "प्राप्तियां 2b स्थानीय दूध", BalanceEffect.NONE),
            PostingRule("C02", "Cattle Feed Sales", "மாட்டுத் தீவன விற்பனை", "पशु आहार बिक्री", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", "प्राप्तियां 4a विविध देनदार वसूली", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C03", "By Products Sales", "உப பொருட்கள் விற்பனை", "उप-उत्पाद बिक्री", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", "प्राप्तियां 4a विविध देनदार वसूली", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C04", "Semen / FSS Sales", "தீவன விதை விற்பனை", "कृत्रिम गर्भाधान / चारा बीज बिक्री", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", "प्राप्तियां 4a विविध देनदार वसूली", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C05", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் வரவு", "सचिव अग्रिम (देय)", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", "प्राप्तियां 4b विविध लेनदार प्राप्ति", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C06", "With Drawn Investments (Bank Debit)", "திரும்ப பெற்ற முதலீடுகள் (வங்கி பற்று)", "आहरित निवेश (बैंक नामे)", "Receipts 6 திரும்ப பெற்ற முதலீடுகள்", "வரவுகள் 6 திரும்ப பெற்ற முதலீடுகள்", "प्राप्तियां 6 आहरित निवेश", BalanceEffect.NONE),
            PostingRule("C07", "Mineral Mix Sales", "தாது உப்பு கலவை விற்பனை", "खनिज मिश्रण बिक्री", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", "प्राप्तियां 4a विविध देनदार वसूली", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C08", "Milk Deficit Collection", "பால் பற்றாக்குறை வசூல்", "दूध घाटा वसूली", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", "प्राप्तियां 4a विविध देनदार वसूली", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C09", "VCCB Loan", "வி.சி.சி.பி கடன் வரவு", "वी.सी.सी.बी. ऋण प्राप्ति", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", "प्राप्तियां 4b विविध लेनदार प्राप्ति", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C10", "Excess", "உபரி வரவு", "अधिकता प्राप्ति", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", "प्राप्तियां 4b विविध लेनदार प्राप्ति", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C11", "EPF Member Deduction", "EPF உறுப்பினர் பிடித்தம்", "ई.पी.एफ. सदस्य कटौती", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", "प्राप्तियां 4b विविध लेनदार प्राप्ति", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C12", "FBF Member Deduction", "FBF உறுப்பினர் பிடித்தம்", "एफ.बी.एफ. सदस्य कटौती", "Receipts 4b கொடுபட வேண்டியது", "வரவுகள் 4b கொடுபட வேண்டியது", "प्राप्तियां 4b विविध लेनदार प्राप्ति", BalanceEffect.INCREASES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("C13", "Anna Insurance", "அண்ணா காப்பீடு பிடித்தம்", "अन्ना बीमा प्रीमियम कटौती", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", "प्राप्तियां 4a विविध देनदार वसूली", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C14", "Member Advance Collection", "உறுப்பினர் முன்பணம் வரவு", "सदस्य अग्रिम वसूली", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", "प्राप्तियां 4a विविध देनदार वसूली", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C15", "Staff Festival Advance", "பணியாளர் பண்டிகை முன்பணம்", "कर्मचारी त्योहार अग्रिम वसूली", "Receipts 4a வரவேண்டிய இனங்கள்", "வரவுகள் 4a வரவேண்டிய இனங்கள்", "प्राप्तियां 4a विविध देनदार वसूली", BalanceEffect.REDUCES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("C16", "Paisa Varavu", "பைசா வரவு", "पैसा जमा (विविध आय)", "Receipts 1 Miscellaneous income", "வரவுகள் 1 இதர வரவுகள்", "प्राप्तियां 1 विविध आय", BalanceEffect.NONE),

            // Debit Heads (Part 2 Day Book)
            PostingRule("D01", "Milk Disbursement", "பால் பட்டுவாடா", "दूध मूल्य भुगतान", "Payments 5a வரவேண்டிய இனங்கள்", "செலவுகள் 5a வரவேண்டிய இனங்கள்", "भुगतान 5a विविध देनदार वृद्धि", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D02", "DR / Cleaning Materials", "சுத்தம் செய்யும் பொருட்கள்", "सफाई सामग्री व्यय", "Payments 1 Trade expenses", "செலவுகள் 1 வியாபாரச் செலவுகள்", "भुगतान 1 व्यापारिक व्यय", BalanceEffect.NONE),
            PostingRule("D03", "Leave Salary", "விடுப்பு ஊதியம்", "अवकाश वेतन", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D04", "Bicycle Allowance", "மிதிவண்டி படி", "साइकिल भत्ता", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D05", "Staff Salary", "பணியாளர்கள் சம்பளம்", "कर्मचारी वेतन", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D06", "Travelling Allowance (TA)", "பயணப்படி", "यात्रा भत्ता", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D07", "Omission Paid", "விடுபட்டவை செலுத்தியது", "छूटी हुई प्रविष्टि भुगतान", "Payments 5b கொடுபட வேண்டியது", "செலவுகள் 5b கொடுபட வேண்டியது", "भुगतान 5b विविध लेनदार भुगतान", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("D08", "Daily Wage Worker", "தினக்கூலி பணியாளர் கூலி", "दैनिक मजदूरी व्यय", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D09", "Typing and Print", "தட்டச்சு / அச்சு செலவு", "टाइपिंग एवं मुद्रण व्यय", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D10", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் பற்று", "सचिव अग्रिम (प्राप्य)", "Payments 5a வரவேண்டிய இனங்கள்", "செலவுகள் 5a வரவேண்டிய இனங்கள்", "भुगतान 5a विविध देनदार वृद्धि", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D11", "Stationery", "எழுதுபொருள் செலவு", "लेखन सामग्री (स्टेशनरी)", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D12", "Books and Forms", "பதிவேடுகள் & படிவங்கள்", "लेखा पुस्तकें व प्रपत्र", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D13", "Electricity (EB Bill)", "மின்சார கட்டணம்", "बिजली बिल व्यय", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D14", "Member Advance Disbursed", "உறுப்பினர் முன்பணம் பட்டுவாடா", "सदस्य अग्रिम भुगतान", "Payments 5a வரவேண்டிய இனங்கள்", "செலவுகள் 5a வரவேண்டிய இனங்கள்", "भुगतान 5a विविध देनदार वृद्धि", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D15", "Can Welding", "கேன் வெல்டிங் செலவு", "कैन वेल्डिंग व मरम्मत", "Payments 1 Trade expenses", "செலவுகள் 1 வியாபாரச் செலவுகள்", "भुगतान 1 व्यापारिक व्यय", BalanceEffect.NONE),
            PostingRule("D16", "Pooja Expenses", "பூஜை செலவு", "पूजा व्यय", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D17", "Staff Uniform", "பணியாளர் சீருடை", "कर्मचारी वर्दी व्यय", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D18", "EPF Charges", "EPF நிர்வாக கட்டணங்கள்", "ई.पी.एफ. प्रशासनिक शुल्क", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D19", "Pongal Parisu", "பொங்கல் பரிசு", "त्योहार उपहार / अनुग्रह राशि", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D20", "Deepavali Karunai Thogai", "தீபாவளி கருணை தொகை", "दीपावली बोनस / अनुग्रह राशि", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D21", "Audit Fees", "தணிக்கை கட்டணம்", "लेखा परीक्षा शुल्क", "Payments Audit fee line", "செலவுகள் தணிக்கை கட்டணம்", "भुगतान लेखा परीक्षा शुल्क", BalanceEffect.NONE),
            PostingRule("D22", "Xerox Expenses", "நகல் செலவு", "छायाप्रति (ज़ीरॉक्स) व्यय", "Payments 2 Establishment expenses", "செலவுகள் 2 நிர்வாகச் செலவுகள்", "भुगतान 2 संस्थापन व्यय", BalanceEffect.NONE),
            PostingRule("D23", "BMC Honourarium", "குளிர்விப்பு மைய மதிப்பூதியம்", "बी.एम.सी. मानदेय भुगतान", "Payments 5a வரவேண்டிய இனங்கள்", "செலவுகள் 5a வரவேண்டிய இனங்கள்", "भुगतान 5a विविध देनदार वृद्धि", BalanceEffect.INCREASES_DEBTOR, isDebtorOrCreditorLink = true),
            PostingRule("D24", "FBF Paid", "FBF செலுத்தியது", "एफ.बी.एफ. भुगतान", "Payments 5b கொடுபட வேண்டியது", "செலவுகள் 5b கொடுபட வேண்டியது", "भुगतान 5b विविध लेनदार भुगतान", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("D25", "EPF Paid", "EPF செலுத்தியது", "ई.पी.एफ. भुगतान", "Payments 5b கொடுபட வேண்டியது", "செலவுகள் 5b கொடுபட வேண்டியது", "भुगतान 5b विविध लेनदार भुगतान", BalanceEffect.REDUCES_CREDITOR, isDebtorOrCreditorLink = true),
            PostingRule("D26", "Investments Made in Bank (Bank Credit)", "செய்யப்பட்ட முதலீடுகள் (வங்கி வரவு)", "बैंक में किए गए निवेश (बैंक जमा)", "Payments 7 செய்யப்பட்ட முதலீடுகள்", "செலவுகள் 7 செய்யப்பட்ட முதலீடுகள்", "भुगतान 7 बैंक में किए गए निवेश", BalanceEffect.NONE),

            // Union Deduction Classes
            PostingRule("UD_FEED", "Union Deduction: Cattle Feed", "ஒன்றிய மாட்டுத் தீவனம்", "संघ कटौती: पशु आहार", "Payments 3b / Receipts 2d", "செலவுகள் 3b / வரவுகள் 2d", "भुगतान 3b / प्राप्तियां 2d", BalanceEffect.NONE),
            PostingRule("UD_BYPROD", "Union Deduction: By-Products", "ஒன்றிய உப பொருட்கள்", "संघ कटौती: उप-उत्पाद", "Payments 3c / Receipts 2e", "செலவுகள் 3c / வரவுகள் 2e", "भुगतान 3c / प्राप्तियां 2e", BalanceEffect.NONE),
            PostingRule("UD_SEMEN", "Union Deduction: Semen / FSS", "ஒன்றிய விந்து உறை", "संघ कटौती: कृत्रिम गर्भाधान", "Payments 3d Purchases", "செலவுகள் 3d கொள்முதல்", "भुगतान 3d क्रय", BalanceEffect.NONE),
            PostingRule("UD_MED", "Union Deduction: Vetfen 600", "ஒன்றிய கால்நடை மருந்து", "संघ कटौती: पशु औषधि", "Payments 3d Purchases", "செலவுகள் 3d கொள்முதல்", "भुगतान 3d क्रय", BalanceEffect.NONE),
            PostingRule("UD_ANNA", "Union Deduction: Anna Fund", "ஒன்றிய அண்ணா நிதி", "संघ कटौती: अन्ना कोष", "Payments 5a (Recoverable)", "செலவுகள் 5a (வரவேண்டியது)", "भुगतान 5a (प्राप्य)", BalanceEffect.INCREASES_DEBTOR),
            PostingRule("UD_NLM", "Union Deduction: NLM Insurance", "ஒன்றிய NLM காப்பீடு", "संघ कटौती: NLM बीमा", "Payments 5a (Recoverable)", "செலவுகள் 5a (வரவேண்டியது)", "भुगतान 5a (प्राप्य)", BalanceEffect.INCREASES_DEBTOR),
            PostingRule("UD_ADV", "Union Deduction: Advance", "ஒன்றிய முன்பணம் கழிவு", "संघ कटौती: अग्रिम वसूली", "Payments 5b (Reduces Creditor)", "செலவுகள் 5b (கொடுபட வேண்டியது)", "भुगतान 5b (लेनदार कमी)", BalanceEffect.REDUCES_CREDITOR),
            PostingRule("UD_TDS", "Union Deduction: TDS Q", "வருமான வரி பிடித்தம் TDS", "संघ कटौती: टी.डी.एस. (TDS)", "Payments 5a (TDS Receivable)", "செலவுகள் 5a (TDS வரவேண்டியது)", "भुगतान 5a (TDS प्राप्य)", BalanceEffect.INCREASES_DEBTOR)
        )
    }
}
