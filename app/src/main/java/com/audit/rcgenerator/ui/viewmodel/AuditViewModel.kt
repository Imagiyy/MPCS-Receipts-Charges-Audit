package com.audit.rcgenerator.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.audit.rcgenerator.data.repository.AuditProjectData
import com.audit.rcgenerator.data.repository.AuditRepository
import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.*
import com.audit.rcgenerator.export.ExcelExportGenerator
import com.audit.rcgenerator.export.PdfReportGenerator
import com.audit.rcgenerator.export.ShareHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

class AuditViewModel(private val repository: AuditRepository) : ViewModel() {

    val projectData: StateFlow<AuditProjectData> = repository.projectData
    val societiesList: StateFlow<List<AuditProjectData>> = repository.societiesList
    val appLanguage: StateFlow<AppLanguage> = repository.appLanguage

    private val _calculationResult = MutableStateFlow<CalculationEngine.CalculationResult?>(null)
    val calculationResult: StateFlow<CalculationEngine.CalculationResult?> = _calculationResult.asStateFlow()

    private val _validationSummary = MutableStateFlow<ValidationEngine.ValidationSummary?>(null)
    val validationSummary: StateFlow<ValidationEngine.ValidationSummary?> = _validationSummary.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.projectData.collect {
                recalculate()
            }
        }
    }

    fun clearMessage() {
        _uiMessage.value = null
    }

    fun toggleLanguage() {
        val current = appLanguage.value
        val next = if (current == AppLanguage.TAMIL) AppLanguage.ENGLISH else AppLanguage.TAMIL
        repository.setAppLanguage(next)
    }

    fun setLanguage(lang: AppLanguage) {
        repository.setAppLanguage(lang)
    }

    fun switchSociety(id: String) {
        repository.switchSociety(id)
        _uiMessage.value = "Switched Society"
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
    ) {
        repository.addNewSociety(
            code = code,
            nameEn = nameEn,
            nameTa = nameTa,
            villageEn = villageEn,
            villageTa = villageTa,
            unionEn = unionEn,
            unionTa = unionTa,
            financialYear = financialYear
        )
        _uiMessage.value = "Created New Society: $code"
    }

    fun deleteSociety(id: String) {
        repository.deleteSociety(id)
        _uiMessage.value = "Society deleted"
    }

    fun recalculate() {
        viewModelScope.launch {
            val calc = repository.calculateCurrent()
            val valid = repository.validateCurrent(calc)
            _calculationResult.value = calc
            _validationSummary.value = valid
        }
    }

    fun updateProfile(profile: SocietyProfile) {
        val curr = projectData.value
        repository.updateProjectData(curr.copy(profile = profile))
        recalculate()
    }

    fun updateMilkData(milkData: MilkData) {
        val curr = projectData.value
        repository.updateProjectData(curr.copy(milkData = milkData))
        recalculate()
    }

    fun updateDayBookCredit(credit: DayBookCreditPart) {
        val curr = projectData.value
        repository.updateProjectData(curr.copy(dayBookCredit = credit))
        recalculate()
    }

    fun updateDayBookDebit(debit: DayBookDebitPart) {
        val curr = projectData.value
        repository.updateProjectData(curr.copy(dayBookDebit = debit))
        recalculate()
    }

    fun updateUnionData(unionData: UnionAccountData) {
        val curr = projectData.value
        repository.updateProjectData(curr.copy(unionData = unionData))
        recalculate()
    }

    fun updateBankData(bankData: BankAccountData) {
        val curr = projectData.value
        repository.updateProjectData(curr.copy(bankData = bankData))
        recalculate()
    }

    fun updatePreviousYearData(prev: PreviousYearData) {
        val curr = projectData.value
        // Bring closing balance entry from previous year data into opening balance of current year
        val updatedBank = if (curr.bankData.totalOpeningBalanceBD().compareTo(java.math.BigDecimal.ZERO) == 0 ||
            curr.bankData.bankOpeningBalance == curr.previousYearData.closingBalance) {
            curr.bankData.copy(bankOpeningBalance = prev.closingBalance)
        } else {
            curr.bankData
        }
        repository.updateProjectData(curr.copy(previousYearData = prev, bankData = updatedBank))
        recalculate()
    }

    fun bringPreviousClosingIntoOpening() {
        val curr = projectData.value
        val prevClosing = curr.previousYearData.closingBalance
        val updatedBank = curr.bankData.copy(bankOpeningBalance = prevClosing)
        repository.updateProjectData(curr.copy(bankData = updatedBank))
        recalculate()
        _uiMessage.value = "✓ Brought Previous Year Closing (₹ $prevClosing) into Opening Balance"
    }

    fun showMessage(msg: String) {
        _uiMessage.value = msg
    }

    fun addManualLine(line: ManualRcLine) {
        val curr = projectData.value
        val list = curr.manualLines.toMutableList()
        list.add(line)
        repository.updateProjectData(curr.copy(manualLines = list))
        recalculate()
    }

    fun removeManualLine(id: String) {
        val curr = projectData.value
        val list = curr.manualLines.filter { it.id != id }
        repository.updateProjectData(curr.copy(manualLines = list))
        recalculate()
    }

    fun addObservation(obs: AuditObservation) {
        val curr = projectData.value
        val list = curr.observations.toMutableList()
        list.add(obs)
        repository.updateProjectData(curr.copy(observations = list))
        recalculate()
    }

    fun updatePostingRule(rule: PostingRule) {
        val curr = projectData.value
        val updatedRules = curr.postingRules.map {
            if (it.headCode == rule.headCode) rule else it
        }
        repository.updateProjectData(curr.copy(postingRules = updatedRules))
        recalculate()
    }

    fun loadTPD728Sample() {
        repository.loadSampleTPD728ForCurrent()
        recalculate()
        _uiMessage.value = "TPD 728 Sample Data Loaded"
    }

    fun exportAndSharePdf(context: Context) {
        viewModelScope.launch {
            try {
                val calc = _calculationResult.value ?: repository.calculateCurrent()
                val valid = _validationSummary.value ?: repository.validateCurrent(calc)
                val pdfGenerator = PdfReportGenerator(context)
                val file = pdfGenerator.generatePdf(calc, valid, projectData.value.observations, appLanguage.value)
                ShareHelper.shareFile(context, file, "application/pdf", "Share R&C PDF Report")
                _uiMessage.value = "PDF Exported: ${file.name}"
            } catch (e: Exception) {
                _uiMessage.value = "PDF Export Failed: ${e.message}"
            }
        }
    }

    fun exportAndShareExcel(context: Context) {
        viewModelScope.launch {
            try {
                val calc = _calculationResult.value ?: repository.calculateCurrent()
                val valid = _validationSummary.value ?: repository.validateCurrent(calc)
                val excelGenerator = ExcelExportGenerator(context)
                val file = excelGenerator.generateExcelXml(calc, valid, projectData.value.observations, appLanguage.value)
                ShareHelper.shareFile(context, file, "application/vnd.ms-excel", "Share R&C Excel Sheet")
                _uiMessage.value = "Excel Exported: ${file.name}"
            } catch (e: Exception) {
                _uiMessage.value = "Excel Export Failed: ${e.message}"
            }
        }
    }

    class Factory(private val repository: AuditRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuditViewModel::class.java)) {
                return AuditViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
