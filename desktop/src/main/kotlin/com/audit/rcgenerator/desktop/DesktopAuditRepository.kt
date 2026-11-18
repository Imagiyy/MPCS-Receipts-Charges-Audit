package com.audit.rcgenerator.desktop

import com.audit.rcgenerator.domain.engine.CalculationEngine
import com.audit.rcgenerator.domain.engine.SampleData
import com.audit.rcgenerator.domain.engine.ValidationEngine
import com.audit.rcgenerator.domain.model.*
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.file.Files
import java.nio.file.StandardCopyOption

class DesktopAuditRepository(customStorageDir: File? = null) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val storageDir: File = customStorageDir ?: File(System.getProperty("user.home"), ".rcgenerator").apply {
        if (!exists()) mkdirs()
    }

    private val storageFile: File = File(storageDir, "societies.json")
    private val backupFile: File = File(storageDir, "societies.json.bak")

    private var container: MultiSocietyContainer

    init {
        container = loadContainer()
    }

    private fun loadContainer(): MultiSocietyContainer {
        synchronized(this) {
            // 1. Try primary storage file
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
                    System.err.println("Primary storage file corrupted or unreadable: ${e.message}")
                }
            }

            // 2. Try recovering from backup file
            if (backupFile.exists()) {
                try {
                    val text = backupFile.readText()
                    if (text.isNotBlank()) {
                        val parsed = json.decodeFromString<MultiSocietyContainer>(text)
                        if (parsed.societies.isNotEmpty()) {
                            System.err.println("Successfully recovered societies from backup file.")
                            saveContainer(parsed)
                            return parsed
                        }
                    }
                } catch (e: Exception) {
                    System.err.println("Backup storage file unreadable: ${e.message}")
                }
            }

            // 3. Archive corrupted file if it exists and has content
            if (storageFile.exists() && storageFile.length() > 0) {
                try {
                    val corruptArchive = File(storageDir, "societies.corrupt.${System.currentTimeMillis()}.json")
                    Files.copy(storageFile.toPath(), corruptArchive.toPath(), StandardCopyOption.REPLACE_EXISTING)
                } catch (_: Exception) {}
            }

            // 4. Fallback to sample data
            val defaultProject = SampleData.getSampleProjectData()
            val initContainer = MultiSocietyContainer(
                activeSocietyId = defaultProject.profile.id,
                societies = listOf(defaultProject),
                appLanguage = "TAMIL"
            )
            saveContainer(initContainer)
            return initContainer
        }
    }

    private fun saveContainer(data: MultiSocietyContainer = container) {
        synchronized(this) {
            try {
                if (!storageDir.exists()) {
                    storageDir.mkdirs()
                }
                val encoded = json.encodeToString(MultiSocietyContainer.serializer(), data)
                val tempFile = File(storageDir, "societies.json.tmp")

                // Write completely and fsync to disk before touching main file
                FileOutputStream(tempFile).use { fos ->
                    OutputStreamWriter(fos, Charsets.UTF_8).use { writer ->
                        writer.write(encoded)
                        writer.flush()
                    }
                    try {
                        fos.fd.sync()
                    } catch (_: Exception) {}
                }

                // If primary file exists and has data, preserve it as .bak
                if (storageFile.exists() && storageFile.length() > 0) {
                    try {
                        Files.copy(storageFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
                    } catch (_: Exception) {}
                }

                // Atomic replace
                try {
                    Files.move(tempFile.toPath(), storageFile.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                } catch (_: Exception) {
                    Files.move(tempFile.toPath(), storageFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
                }
            } catch (e: Exception) {
                System.err.println("Failed to save storage file: ${e.message}")
            }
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

    fun addSociety(nameTa: String, nameEn: String, code: String, fy: String): AuditProjectData {
        val newProj = AuditProjectData.createCleanEmpty(
            id = "soc_${System.currentTimeMillis()}",
            code = code,
            nameTa = nameTa,
            nameEn = nameEn,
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

    fun deleteSociety(id: String): Boolean {
        synchronized(this) {
            if (container.societies.size <= 1) return false
            val updatedList = container.societies.filter { it.profile.id != id }
            if (updatedList.size == container.societies.size) return false
            val newActiveId = if (container.activeSocietyId == id) {
                updatedList.first().profile.id
            } else {
                container.activeSocietyId
            }
            val fallbackActive = updatedList.firstOrNull { it.profile.id == newActiveId } ?: updatedList.first()
            container = container.copy(
                activeSocietyId = fallbackActive.profile.id,
                societies = updatedList
            )
            saveContainer()
            return true
        }
    }

    fun resetActiveToDemo(): AuditProjectData {
        val sample = SampleData.getSampleProjectData()
        updateActiveProject(sample)
        return sample
    }

    fun getLanguage(): AppLanguage {
        return when (container.appLanguage) {
            "ENGLISH" -> AppLanguage.ENGLISH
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
