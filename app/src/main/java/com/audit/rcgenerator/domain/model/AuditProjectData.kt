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
            nameHi: String = "प्राथमिक दुग्ध उत्पादक सहकारी समिति",
            villageEn: String = "",
            villageTa: String = "",
            villageHi: String = "",
            unionEn: String = "",
            unionTa: String = "",
            unionHi: String = "",
            financialYear: String = "2024-2025",
            prevYear: String = "2023-2024"
        ): AuditProjectData {
            return AuditProjectData(
                profile = SocietyProfile(
                    id = id,
                    societyNameEn = nameEn,
                    societyNameTa = nameTa,
                    societyNameHi = nameHi,
                    societyCode = code,
                    villageEn = villageEn,
                    villageTa = villageTa,
                    villageHi = villageHi,
                    unionEn = unionEn,
                    unionTa = unionTa,
                    unionHi = unionHi,
                    financialYear = financialYear,
                    previousFinancialYear = prevYear,
                    auditorName = "",
                    auditorDesignationEn = "Cooperative Audit Officer",
                    auditorDesignationTa = "கூட்டுறவு தணிக்கை அலுவலர்",
                    auditorDesignationHi = "सहकारी लेखा परीक्षा अधिकारी",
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
                        PreviousYearLine("1", "Miscellaneous Income", "இதர வரவுகள்", "0.00", "विविध आय"),
                        PreviousYearLine("2a", "Union Milk Gross Sales", "ஒன்றிய பால் விற்பனை", "0.00", "संघ दुग्ध सकल बिक्री"),
                        PreviousYearLine("2b", "Local Milk Sales", "உள்ளூர் பால் விற்பனை", "0.00", "स्थानीय दुग्ध बिक्री"),
                        PreviousYearLine("2c", "Free Milk to Employees", "ஊழியர் இலவச பால் மதிப்பு", "0.00", "कर्मचारियों को निःशुल्क दूध"),
                        PreviousYearLine("2d", "Cattle Feed Resale", "மாட்டுத் தீவன விற்பனை", "0.00", "पशु आहार पुनः बिक्री"),
                        PreviousYearLine("2e", "By-Products Resale", "உப பொருட்கள் விற்பனை", "0.00", "उप-उत्पाद पुनः बिक्री"),
                        PreviousYearLine("3", "Milk Shortage Recoverable", "பால் பற்றாக்குறை மதிப்பு", "0.00", "वसूली योग्य दुग्ध कमी"),
                        PreviousYearLine("4a", "Sundry Debtors Collection", "வரவேண்டிய இனங்கள் வசூல்", "0.00", "विविध देनदार वसूली"),
                        PreviousYearLine("4b", "Sundry Creditors Receipts", "கொடுபட வேண்டியது வரவு", "0.00", "विविध लेनदार प्राप्तियाँ"),
                        PreviousYearLine("5", "Capital Returned from Union", "பங்குத் தொகை திரும்பப் பெற்றது", "0.00", "संघ से वापस प्राप्त अंशपूंजी")
                    ),
                    paymentLines = listOf(
                        PreviousYearLine("1", "Trade Expenses", "வியாபாரச் செலவுகள்", "0.00", "व्यापार व्यय"),
                        PreviousYearLine("2", "Establishment & Contingencies", "நிர்வாக மற்றும் இதர செலவுகள்", "0.00", "स्थापना एवं आकस्मिक व्यय"),
                        PreviousYearLine("2b", "Audit Fees", "தணிக்கைக் கட்டணம்", "0.00", "लेखा परीक्षा शुल्क"),
                        PreviousYearLine("3a", "Milk Purchase Amount", "பால் கொள்முதல் பட்டுவாடா", "0.00", "दुग्ध खरीद भुगतान"),
                        PreviousYearLine("3b", "Cattle Feed Purchase", "மாட்டுத் தீவனம் கொள்முதல்", "0.00", "पशु आहार खरीद"),
                        PreviousYearLine("3c", "By-Products Purchase", "உப பொருட்கள் கொள்முதல்", "0.00", "उप-उत्पाद खरीद"),
                        PreviousYearLine("3d", "A-Centre & Other Purchases", "A சென்டர் மற்றும் இதர கொள்முதல்", "0.00", "ए-केंद्र व अन्य खरीद"),
                        PreviousYearLine("4", "Deposits Paid & Implements", "வைப்புத் தொகை / கருவிகள்", "0.00", "जमा राशि एवं उपकरण"),
                        PreviousYearLine("5a", "Sundry Debtors Additions", "வரவேண்டிய இனங்கள் அதிகரிப்பு", "0.00", "विविध देनदार वृद्धि"),
                        PreviousYearLine("5b", "Sundry Creditors Payments", "கொடுபட வேண்டியது வழங்கல்", "0.00", "विविध लेनदार भुगतान"),
                        PreviousYearLine("6", "Capital Invested in Union", "பங்குத் தொகை செலுத்தியது", "0.00", "संघ में विनियोजित अंशपूंजी")
                    )
                ),
                milkData = MilkData(),
                dayBookCredit = DayBookCreditPart(
                    paisaVaravu = "0.00",
                    bankWithdrawalsContra = "0.00",
                    debtorReceipts = listOf(
                        HeadEntry("C02", "Cattle Feed Sales", "மாட்டுத் தீவன விற்பனை", "0.00", nameHi = "पशु आहार बिक्री"),
                        HeadEntry("C03", "By Products Sales", "உப பொருட்கள் விற்பனை", "0.00", nameHi = "उप-उत्पाद बिक्री"),
                        HeadEntry("C04", "Semen Sales", "விந்து உறை விற்பனை", "0.00", nameHi = "वीर्य स्ट्रा बिक्री"),
                        HeadEntry("C07", "Mineral Mix Sales", "தாது உப்பு கலவை விற்பனை", "0.00", nameHi = "खनिज मिश्रण बिक्री"),
                        HeadEntry("C13", "Anna Insurance", "அண்ணா காப்பீடு பிடித்தம்", "0.00", nameHi = "अन्ना बीमा कटौती"),
                        HeadEntry("C08", "Milk Deficit Collection", "பால் பற்றாக்குறை வசூல்", "0.00", nameHi = "दुग्ध घाटा वसूली"),
                        HeadEntry("C14", "Member Advance", "உறுப்பினர் முன்பணம் வரவு", "0.00", nameHi = "सदस्य अग्रिम वसूली"),
                        HeadEntry("C15", "Staff Festival Advance", "பணியாளர் பண்டிகை முன்பணம்", "0.00", nameHi = "कर्मचारी त्योहार अग्रिम वसूली")
                    ),
                    creditorReceipts = listOf(
                        HeadEntry("C05", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் வரவு", "0.00", nameHi = "सचिव अग्रिम (देय)"),
                        HeadEntry("C10", "Excess", "உபரி வரவு", "0.00", nameHi = "आधिक्य प्राप्ति"),
                        HeadEntry("C11", "EPF Member Deduction", "EPF உறுப்பினர் பிடித்தம்", "0.00", nameHi = "ईपीएफ सदस्य कटौती"),
                        HeadEntry("C12", "FBF Member Deduction", "FBF உறுப்பினர் பிடித்தம்", "0.00", nameHi = "एफबीएफ सदस्य कटौती"),
                        HeadEntry("C09", "VCCB Loan", "வி.சி.சி.பி கடன் வரவு", "0.00", nameHi = "वीसीसीबी ऋण प्राप्ति")
                    )
                ),
                dayBookDebit = DayBookDebitPart(
                    tradeExpenses = listOf(
                        HeadEntry("D15", "Can Welding", "பால் கேன் வெல்டிங் செலவு", "0.00", nameHi = "कैन वेल्डिंग व्यय"),
                        HeadEntry("D02", "DR / Cleaning Materials", "சுத்தம் செய்யும் பொருட்கள்", "0.00", nameHi = "डीआर / सफाई सामग्री")
                    ),
                    ecExpenses = listOf(
                        HeadEntry("D03", "Leave Salary", "விடுப்பு ஊதியம்", "0.00", nameHi = "अवकाश वेतन"),
                        HeadEntry("D04", "Bicycle Allowance", "மிதிவண்டி படி", "0.00", nameHi = "साइकिल भत्ता"),
                        HeadEntry("D05", "Staff Salary", "பணியாளர்கள் சம்பளம்", "0.00", nameHi = "कर्मचारी वेतन"),
                        HeadEntry("D06", "Travelling Allowance (TA)", "பயணப்படி", "0.00", nameHi = "यात्रा भत्ता"),
                        HeadEntry("D08", "Daily Wage Worker", "தினக்கூலி பணியாளர் கூலி", "0.00", nameHi = "दैनिक वेतन भोगी श्रमिक"),
                        HeadEntry("D09", "Typing and Print", "தட்டச்சு / அச்சு செலவு", "0.00", nameHi = "टाइपिंग एवं छपाई"),
                        HeadEntry("D11", "Stationery", "எழுதுபொருள் செலவு", "0.00", nameHi = "लेखन सामग्री"),
                        HeadEntry("D12", "Books and Forms", "பதிவேடுகள் & படிவங்கள்", "0.00", nameHi = "पुस्तकें एवं प्रपत्र"),
                        HeadEntry("D13", "Electricity (EB Bill)", "மின்சார கட்டணம்", "0.00", nameHi = "बिजली बिल"),
                        HeadEntry("D16", "Pooja Expenses", "பூஜை செலவு", "0.00", nameHi = "पूजा व्यय"),
                        HeadEntry("D17", "Staff Uniform", "பணியாளர் சீருடை", "0.00", nameHi = "कर्मचारी वर्दी"),
                        HeadEntry("D18", "EPF Charges", "EPF நிர்வாக கட்டணங்கள்", "0.00", nameHi = "ईपीएफ प्रभार"),
                        HeadEntry("D19", "Pongal Parisu", "பொங்கல் பரிசு", "0.00", nameHi = "पोंगल उपहार"),
                        HeadEntry("D20", "Deepavali Karunai Thogai", "தீபாவளி கருணை தொகை", "0.00", nameHi = "दीपावली अनुग्रह राशि"),
                        HeadEntry("D22", "Xerox Expenses", "நகல் செலவு", "0.00", nameHi = "फोटोकॉपी व्यय")
                    ),
                    auditFees = "0.00",
                    debtorPayments = listOf(
                        HeadEntry("D01", "Disbursement of Milk", "பால் பட்டுவாடா வழங்கல்", "0.00", nameHi = "दुग्ध मूल्य वितरण"),
                        HeadEntry("D10", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் பற்று", "0.00", nameHi = "सचिव अग्रिम (प्राप्य)"),
                        HeadEntry("D14", "Member Advance Disbursed", "உறுப்பினர் முன்பணம் பட்டுவாடா", "0.00", nameHi = "सदस्य अग्रिम वितरण"),
                        HeadEntry("D23", "BMC Honourarium", "குளிர்விப்பு மைய மதிப்பூதியம்", "0.00", nameHi = "बीएमसी मानदेय")
                    ),
                    creditorPayments = listOf(
                        HeadEntry("D07", "Omission Paid", "விடுபட்டவை செலுத்தியது", "0.00", nameHi = "छूटी हुई राशि भुगतान"),
                        HeadEntry("D24", "FBF Paid", "FBF செலுத்தியது", "0.00", nameHi = "एफबीएफ भुगतान"),
                        HeadEntry("D25", "EPF Paid", "EPF செலுத்தியது", "0.00", nameHi = "ईपीएफ भुगतान")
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
                    HeadEntry("D_FEED", "Cattle Feed Debtor", "மாட்டுத் தீவனம் நிலுவை", "0.00", nameHi = "पशु आहार देनदार"),
                    HeadEntry("D_BYPROD", "By-Products Debtor", "உப பொருட்கள் நிலுவை", "0.00", nameHi = "उप-उत्पाद देनदार"),
                    HeadEntry("D_SEMEN", "Semen Debtor", "விந்து உறை நிலுவை", "0.00", nameHi = "वीर्य स्ट्रा देनदार"),
                    HeadEntry("D_MINERAL", "Mineral Mix Debtor", "தாது உப்பு கலவை நிலுவை", "0.00", nameHi = "खनिज मिश्रण देनदार"),
                    HeadEntry("D_INSURANCE", "Anna Insurance Debtor", "அண்ணா காப்பீடு நிலுவை", "0.00", nameHi = "अन्ना बीमा देनदार"),
                    HeadEntry("D_DEFICIT", "Milk Deficit Debtor", "பால் பற்றாக்குறை நிலுவை", "0.00", nameHi = "दुग्ध घाटा देनदार"),
                    HeadEntry("D_MEM_ADV", "Member Advance Debtor", "உறுப்பினர் முன்பணம் நிலுவை", "0.00", nameHi = "सदस्य अग्रिम देनदार"),
                    HeadEntry("D_FEST_ADV", "Staff Festival Advance Debtor", "பணியாளர் பண்டிகை முன்பணம் நிலுவை", "0.00", nameHi = "कर्मचारी त्योहार अग्रिम देनदार"),
                    HeadEntry("D_SEC_REC", "Secretary Advance (Receivable)", "செயலாளர் முன்பணம் (வரவேண்டியது)", "0.00", nameHi = "सचिव अग्रिम (प्राप्य) देनदार"),
                    HeadEntry("D_TDS", "TDS Receivable", "வருமான வரி பிடித்தம் (TDS நிலுவை)", "0.00", nameHi = "टीडीएस प्राप्य देनदार")
                ),
                creditorOpeningHeads = listOf(
                    HeadEntry("C_SEC_PAY", "Secretary Advance (Payable)", "செயலாளர் முன்பணம் (கொடுபட வேண்டியது)", "0.00", nameHi = "सचिव अग्रिम (देय) लेनदार"),
                    HeadEntry("C_EXCESS", "Excess Creditor", "உபரி நிலுவை", "0.00", nameHi = "आधिक्य लेनदार"),
                    HeadEntry("C_EPF", "EPF Member Deduction Creditor", "EPF உறுப்பினர் பிடித்தம் நிலுவை", "0.00", nameHi = "ईपीएफ सदस्य कटौती लेनदार"),
                    HeadEntry("C_FBF", "FBF Member Deduction Creditor", "FBF உறுப்பினர் பிடித்தம் நிலுவை", "0.00", nameHi = "एफबीएफ सदस्य कटौती लेनदार"),
                    HeadEntry("C_VCCB", "VCCB Loan Creditor", "வி.சி.சி.பி கடன் நிலுவை", "0.00", nameHi = "वीसीसीबी ऋण लेनदार")
                ),
                observations = emptyList(),
                postingRules = DefaultPostingRules.getDefaultRules()
            )
        }
    }
}

@Serializable
data class MultiSocietyContainer(
    val activeSocietyId: String,
    val societies: List<AuditProjectData>,
    val appLanguage: String = "TAMIL"
)
