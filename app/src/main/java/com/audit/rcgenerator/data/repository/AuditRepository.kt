package com.audit.rcgenerator.data.repository

import android.content.Context
import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.DefaultPostingRules
import com.audit.rcgenerator.domain.engine.SampleData
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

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
                    openingReceivable = "0.00",
                    deductions = listOf(
                        UnionDeductionItem("UD1", "Cattle Feed", "மாட்டுத் தீவனம்", "0.00", DeductionClass.A_GOODS, resoldToMembersAtCost = true),
                        UnionDeductionItem("UD2", "By-Product", "உப பொருட்கள்", "0.00", DeductionClass.A_GOODS, resoldToMembersAtCost = true),
                        UnionDeductionItem("UD3", "Advance", "முன்பணம் கழிவு", "0.00", DeductionClass.C_ADVANCE),
                        UnionDeductionItem("UD4", "TDS Q", "வருமான வரி பிடித்தம் TDS", "0.00", DeductionClass.D_TAX),
                        UnionDeductionItem("UD5", "Vetfen 600 Medicine", "கால்நடை மருந்து Vetfen 600", "0.00", DeductionClass.A_GOODS),
                        UnionDeductionItem("UD6", "NLM Insurance", "NLM காப்பீடு", "0.00", DeductionClass.B_RECOVERIES),
                        UnionDeductionItem("UD7", "Ex Gratia", "கருணைத் தொகை", "0.00", DeductionClass.B_RECOVERIES),
                        UnionDeductionItem("UD8", "Kalaignar Fund", "கலைஞர் நிதி", "0.00", DeductionClass.B_RECOVERIES),
                        UnionDeductionItem("UD9", "Flag Day", "கொடி நாள் நிதி", "0.00", DeductionClass.B_RECOVERIES),
                        UnionDeductionItem("UD10", "Mineral Mixture", "தாது உப்பு கலவை", "0.00", DeductionClass.A_GOODS),
                        UnionDeductionItem("UD11", "MPCS Incentive", "ஊக்கத்தொகை வரவு", "0.00", DeductionClass.E_UNCLASSIFIED, isAddition = true),
                        UnionDeductionItem("UD12", "Semen FSS", "விந்து உறை / தீவன விதை", "0.00", DeductionClass.A_GOODS),
                        UnionDeductionItem("UD13", "N2 (Liquid Nitrogen)", "திரவ நைட்ரஜன் N2", "0.00", DeductionClass.E_UNCLASSIFIED)
                    ),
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
}

@Serializable
data class MultiSocietyContainer(
    val activeSocietyId: String,
    val societies: List<AuditProjectData>,
    val appLanguage: String = "TAMIL"
)

class AuditRepository(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val storageFile: File
        get() = File(context.filesDir, "multi_society_audit.json")

    private val _container = MutableStateFlow(loadContainer())

    private val _projectData = MutableStateFlow(resolveActiveProject(_container.value))
    val projectData: StateFlow<AuditProjectData> = _projectData.asStateFlow()

    private val _societiesList = MutableStateFlow(_container.value.societies)
    val societiesList: StateFlow<List<AuditProjectData>> = _societiesList.asStateFlow()

    private val _appLanguage = MutableStateFlow(
        if (_container.value.appLanguage == "ENGLISH") AppLanguage.ENGLISH else AppLanguage.TAMIL
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val calculationEngine = CalculationEngine()
    private val validationEngine = ValidationEngine()

    fun setAppLanguage(lang: AppLanguage) {
        _appLanguage.value = lang
        val updated = _container.value.copy(appLanguage = lang.name)
        _container.value = updated
        saveContainer(updated)
    }

    fun switchSociety(societyId: String) {
        val container = _container.value
        val target = container.societies.find { it.profile.id == societyId } ?: return
        val updated = container.copy(activeSocietyId = societyId)
        _container.value = updated
        _projectData.value = target
        saveContainer(updated)
    }

    fun addNewSociety(
        code: String,
        nameEn: String,
        nameTa: String,
        villageEn: String = "",
        villageTa: String = "",
        unionEn: String = "",
        unionTa: String = "",
        financialYear: String = "2024-2025"
    ): String {
        val newId = "soc_${System.currentTimeMillis()}"
        val newProject = AuditProjectData.createCleanEmpty(
            id = newId,
            code = code,
            nameEn = nameEn,
            nameTa = nameTa,
            villageEn = villageEn,
            villageTa = villageTa,
            unionEn = unionEn,
            unionTa = unionTa,
            financialYear = financialYear
        )

        val container = _container.value
        val updatedList = container.societies.toMutableList().apply { add(newProject) }
        val updatedContainer = container.copy(
            activeSocietyId = newId,
            societies = updatedList
        )
        _container.value = updatedContainer
        _societiesList.value = updatedList
        _projectData.value = newProject
        saveContainer(updatedContainer)
        return newId
    }

    fun deleteSociety(societyId: String) {
        val container = _container.value
        if (container.societies.size <= 1) return // Keep at least one society

        val updatedList = container.societies.filter { it.profile.id != societyId }
        val newActiveId = if (container.activeSocietyId == societyId) {
            updatedList.first().profile.id
        } else {
            container.activeSocietyId
        }

        val updatedContainer = container.copy(
            activeSocietyId = newActiveId,
            societies = updatedList
        )
        _container.value = updatedContainer
        _societiesList.value = updatedList
        _projectData.value = updatedList.first { it.profile.id == newActiveId }
        saveContainer(updatedContainer)
    }

    fun updateProjectData(data: AuditProjectData) {
        val container = _container.value
        val updatedSocieties = container.societies.map {
            if (it.profile.id == data.profile.id) data else it
        }
        val updatedContainer = container.copy(societies = updatedSocieties)
        _container.value = updatedContainer
        _societiesList.value = updatedSocieties
        _projectData.value = data
        saveContainer(updatedContainer)
    }

    fun loadSampleTPD728ForCurrent() {
        val currentId = _projectData.value.profile.id
        val sample = AuditProjectData(
            profile = SampleData.getTPD728Profile().copy(id = currentId),
            previousYearData = SampleData.getTPD728PreviousYearData(),
            milkData = SampleData.getTPD728MilkData(),
            dayBookCredit = SampleData.getTPD728DayBookCredit(),
            dayBookDebit = SampleData.getTPD728DayBookDebit(),
            unionData = SampleData.getTPD728UnionAccountData(),
            bankData = SampleData.getTPD728BankAccountData(),
            manualLines = SampleData.getTPD728ManualLines(),
            debtorOpeningHeads = SampleData.getTPD728DebtorOpeningHeads(),
            creditorOpeningHeads = SampleData.getTPD728CreditorOpeningHeads(),
            observations = SampleData.getTPD728Observations(),
            postingRules = DefaultPostingRules.getDefaultRules()
        )
        updateProjectData(sample)
    }

    fun calculateCurrent(): CalculationEngine.CalculationResult {
        val d = _projectData.value
        return calculationEngine.calculate(
            profile = d.profile,
            milkData = d.milkData,
            dayBookCredit = d.dayBookCredit,
            dayBookDebit = d.dayBookDebit,
            unionData = d.unionData,
            bankData = d.bankData,
            manualLines = d.manualLines,
            previousYearData = d.previousYearData,
            debtorOpeningHeads = d.debtorOpeningHeads,
            creditorOpeningHeads = d.creditorOpeningHeads
        )
    }

    fun validateCurrent(calcResult: CalculationEngine.CalculationResult): ValidationEngine.ValidationSummary {
        val d = _projectData.value
        val allCustomHeads = mutableListOf<HeadEntry>()
        allCustomHeads.addAll(d.debtorOpeningHeads.filter { it.isCustom })
        allCustomHeads.addAll(d.creditorOpeningHeads.filter { it.isCustom })
        allCustomHeads.addAll(d.dayBookCredit.debtorReceipts.filter { it.isCustom })
        allCustomHeads.addAll(d.dayBookCredit.creditorReceipts.filter { it.isCustom })
        allCustomHeads.addAll(d.dayBookDebit.tradeExpenses.filter { it.isCustom })
        allCustomHeads.addAll(d.dayBookDebit.ecExpenses.filter { it.isCustom })
        allCustomHeads.addAll(d.dayBookDebit.debtorPayments.filter { it.isCustom })
        allCustomHeads.addAll(d.dayBookDebit.creditorPayments.filter { it.isCustom })

        return validationEngine.validate(
            calcResult = calcResult,
            previousYearData = d.previousYearData,
            customHeads = allCustomHeads,
            postingRules = d.postingRules
        )
    }

    private fun saveContainer(container: MultiSocietyContainer) {
        try {
            val str = json.encodeToString(MultiSocietyContainer.serializer(), container)
            storageFile.writeText(str)
        } catch (_: Exception) {}
    }

    private fun loadContainer(): MultiSocietyContainer {
        return try {
            if (storageFile.exists()) {
                val str = storageFile.readText()
                json.decodeFromString(MultiSocietyContainer.serializer(), str)
            } else {
                // Initial clean society with no dummy filler figures
                val initialSociety = AuditProjectData.createCleanEmpty(
                    id = "soc_default",
                    code = "SOC 001",
                    nameEn = "Primary Milk Producers Cooperative Society",
                    nameTa = "தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம்"
                )
                MultiSocietyContainer(
                    activeSocietyId = initialSociety.profile.id,
                    societies = listOf(initialSociety),
                    appLanguage = "TAMIL"
                )
            }
        } catch (_: Exception) {
            val initial = AuditProjectData.createCleanEmpty()
            MultiSocietyContainer(activeSocietyId = initial.profile.id, societies = listOf(initial))
        }
    }

    private fun resolveActiveProject(container: MultiSocietyContainer): AuditProjectData {
        return container.societies.find { it.profile.id == container.activeSocietyId }
            ?: container.societies.firstOrNull()
            ?: AuditProjectData.createCleanEmpty()
    }
}
