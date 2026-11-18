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
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.file.Files
import java.nio.file.StandardCopyOption

class AuditRepository(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val storageFile: File
        get() = File(context.filesDir, "multi_society_audit.json")

    private val backupFile: File
        get() = File(context.filesDir, "multi_society_audit.json.bak")

    private val _container = MutableStateFlow(loadContainer())

    private val _projectData = MutableStateFlow(resolveActiveProject(_container.value))
    val projectData: StateFlow<AuditProjectData> = _projectData.asStateFlow()

    private val _societiesList = MutableStateFlow(_container.value.societies)
    val societiesList: StateFlow<List<AuditProjectData>> = _societiesList.asStateFlow()

    private val _appLanguage = MutableStateFlow(
        when (_container.value.appLanguage) {
            "ENGLISH" -> AppLanguage.ENGLISH
            else -> AppLanguage.TAMIL
        }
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

        val fallbackActive = updatedList.firstOrNull { it.profile.id == newActiveId } ?: updatedList.first()

        val updatedContainer = container.copy(
            activeSocietyId = fallbackActive.profile.id,
            societies = updatedList
        )
        _container.value = updatedContainer
        _societiesList.value = updatedList
        _projectData.value = fallbackActive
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
            creditorOpeningHeads = d.creditorOpeningHeads,
            postingRules = d.postingRules
        )
    }

    fun validateCurrent(calcResult: CalculationEngine.CalculationResult): ValidationEngine.ValidationSummary {
        val d = _projectData.value
        val allCustomHeads = mutableListOf<HeadEntry>()
        allCustomHeads.addAll(d.debtorOpeningHeads.filter { it.isCustom })
        allCustomHeads.addAll(d.creditorOpeningHeads.filter { it.isCustom })
        allCustomHeads.addAll(d.dayBookCredit.otherDirectIncomes.filter { it.isCustom })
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
        synchronized(this) {
            try {
                val str = json.encodeToString(MultiSocietyContainer.serializer(), container)
                val tempFile = File(context.filesDir, "multi_society_audit.json.tmp")

                FileOutputStream(tempFile).use { fos ->
                    OutputStreamWriter(fos, Charsets.UTF_8).use { writer ->
                        writer.write(str)
                        writer.flush()
                    }
                    try {
                        fos.fd.sync()
                    } catch (_: Exception) {}
                }

                if (storageFile.exists() && storageFile.length() > 0) {
                    try {
                        Files.copy(storageFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
                    } catch (_: Exception) {}
                }

                try {
                    Files.move(tempFile.toPath(), storageFile.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                } catch (_: Exception) {
                    Files.move(tempFile.toPath(), storageFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
                }
            } catch (_: Exception) {}
        }
    }

    private fun loadContainer(): MultiSocietyContainer {
        synchronized(this) {
            // 1. Try primary storage file
            if (storageFile.exists()) {
                try {
                    val str = storageFile.readText()
                    if (str.isNotBlank()) {
                        val parsed = json.decodeFromString(MultiSocietyContainer.serializer(), str)
                        if (parsed.societies.isNotEmpty()) {
                            return parsed
                        }
                    }
                } catch (_: Exception) {}
            }

            // 2. Try recovering from backup file
            if (backupFile.exists()) {
                try {
                    val str = backupFile.readText()
                    if (str.isNotBlank()) {
                        val parsed = json.decodeFromString(MultiSocietyContainer.serializer(), str)
                        if (parsed.societies.isNotEmpty()) {
                            saveContainer(parsed)
                            return parsed
                        }
                    }
                } catch (_: Exception) {}
            }

            // 3. Archive corrupted file if it exists and has content
            if (storageFile.exists() && storageFile.length() > 0) {
                try {
                    val corruptArchive = File(context.filesDir, "multi_society_audit.corrupt.${System.currentTimeMillis()}.json")
                    Files.copy(storageFile.toPath(), corruptArchive.toPath(), StandardCopyOption.REPLACE_EXISTING)
                } catch (_: Exception) {}
            }

            // 4. Initial clean society with no dummy filler figures
            val initialSociety = AuditProjectData.createCleanEmpty(
                id = "soc_default",
                code = "SOC 001",
                nameEn = "Primary Milk Producers Cooperative Society",
                nameTa = "தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம்"
            )
            val initialContainer = MultiSocietyContainer(
                activeSocietyId = initialSociety.profile.id,
                societies = listOf(initialSociety),
                appLanguage = "TAMIL"
            )
            saveContainer(initialContainer)
            return initialContainer
        }
    }

    private fun resolveActiveProject(container: MultiSocietyContainer): AuditProjectData {
        return container.societies.find { it.profile.id == container.activeSocietyId }
            ?: container.societies.firstOrNull()
            ?: AuditProjectData.createCleanEmpty()
    }
}
