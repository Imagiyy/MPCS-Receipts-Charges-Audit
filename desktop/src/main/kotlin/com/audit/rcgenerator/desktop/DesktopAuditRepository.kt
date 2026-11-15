package com.audit.rcgenerator.desktop

import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.SampleData
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.*
import kotlinx.serialization.json.Json
import java.io.File

class DesktopAuditRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val storageDir: File = File(System.getProperty("user.home"), ".rcgenerator").apply {
        if (!exists()) mkdirs()
    }

    private val storageFile: File = File(storageDir, "societies.json")

    private var container: MultiSocietyContainer

    init {
        container = loadContainer()
    }

    private fun loadContainer(): MultiSocietyContainer {
        if (storageFile.exists()) {
            try {
                val text = storageFile.readText()
                if (text.isNotBlank()) {
                    val parsed = json.decodeFromString<MultiSocietyContainer>(text)
                    if (parsed.societies.isNotEmpty()) {
                        return parsed
                    }
                }
            } catch (e: Exception) {
                System.err.println("Failed to read storage file: ${e.message}")
            }
        }
        val defaultProject = SampleData.getSampleProjectData()
        val initContainer = MultiSocietyContainer(
            activeSocietyId = defaultProject.profile.id,
            societies = listOf(defaultProject),
            appLanguage = "TAMIL"
        )
        saveContainer(initContainer)
        return initContainer
    }

    private fun saveContainer(data: MultiSocietyContainer = container) {
        try {
            storageFile.writeText(json.encodeToString(MultiSocietyContainer.serializer(), data))
        } catch (e: Exception) {
            System.err.println("Failed to save storage file: ${e.message}")
        }
    }

    fun getActiveProject(): AuditProjectData {
        return container.societies.find { it.profile.id == container.activeSocietyId }
            ?: container.societies.firstOrNull()
            ?: SampleData.getSampleProjectData()
    }

    fun getAllSocieties(): List<AuditProjectData> = container.societies

    fun updateActiveProject(updated: AuditProjectData) {
        val updatedList = container.societies.map {
            if (it.profile.id == updated.profile.id) updated else it
        }
        container = container.copy(societies = updatedList)
        saveContainer()
    }

    fun switchSociety(id: String) {
        if (container.societies.any { it.profile.id == id }) {
            container = container.copy(activeSocietyId = id)
            saveContainer()
        }
    }

    fun addSociety(nameTa: String, nameEn: String, nameHi: String, code: String, fy: String): AuditProjectData {
        val newProj = AuditProjectData.createCleanEmpty(
            id = "soc_${System.currentTimeMillis()}",
            code = code,
            nameTa = nameTa,
            nameEn = nameEn,
            nameHi = nameHi,
            financialYear = fy
        )
        val updatedList = container.societies + newProj
        container = container.copy(
            activeSocietyId = newProj.profile.id,
            societies = updatedList
        )
        saveContainer()
        return newProj
    }

    fun resetActiveToDemo(): AuditProjectData {
        val sample = SampleData.getSampleProjectData()
        updateActiveProject(sample)
        return sample
    }

    fun getLanguage(): AppLanguage {
        return when (container.appLanguage) {
            "ENGLISH" -> AppLanguage.ENGLISH
            "HINDI" -> AppLanguage.HINDI
            else -> AppLanguage.TAMIL
        }
    }

    fun setLanguage(lang: AppLanguage) {
        container = container.copy(appLanguage = lang.name)
        saveContainer()
    }

    private val calculationEngine = CalculationEngine()
    private val validationEngine = ValidationEngine()

    fun calculate(project: AuditProjectData = getActiveProject()): CalculationEngine.CalculationResult {
        return calculationEngine.calculate(
            profile = project.profile,
            milkData = project.milkData,
            dayBookCredit = project.dayBookCredit,
            dayBookDebit = project.dayBookDebit,
            unionData = project.unionData,
            bankData = project.bankData,
            manualLines = project.manualLines,
            previousYearData = project.previousYearData,
            debtorOpeningHeads = project.debtorOpeningHeads,
            creditorOpeningHeads = project.creditorOpeningHeads,
            postingRules = project.postingRules
        )
    }

    fun validate(
        project: AuditProjectData = getActiveProject(),
        calcResult: CalculationEngine.CalculationResult = calculate(project)
    ): ValidationEngine.ValidationSummary {
        val allCustomHeads = mutableListOf<HeadEntry>()
        allCustomHeads.addAll(project.debtorOpeningHeads.filter { it.isCustom })
        allCustomHeads.addAll(project.creditorOpeningHeads.filter { it.isCustom })
        allCustomHeads.addAll(project.dayBookCredit.otherDirectIncomes.filter { it.isCustom })
        allCustomHeads.addAll(project.dayBookCredit.debtorReceipts.filter { it.isCustom })
        allCustomHeads.addAll(project.dayBookCredit.creditorReceipts.filter { it.isCustom })
        allCustomHeads.addAll(project.dayBookDebit.tradeExpenses.filter { it.isCustom })
        allCustomHeads.addAll(project.dayBookDebit.ecExpenses.filter { it.isCustom })
        allCustomHeads.addAll(project.dayBookDebit.debtorPayments.filter { it.isCustom })
        allCustomHeads.addAll(project.dayBookDebit.creditorPayments.filter { it.isCustom })

        return validationEngine.validate(
            calcResult = calcResult,
            previousYearData = project.previousYearData,
            customHeads = allCustomHeads,
            postingRules = project.postingRules
        )
    }
}
