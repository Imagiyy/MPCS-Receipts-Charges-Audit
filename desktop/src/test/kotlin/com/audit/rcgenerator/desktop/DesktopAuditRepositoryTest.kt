package com.audit.rcgenerator.desktop

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

class DesktopAuditRepositoryTest {

    @Test
    fun testInitialCreation(@TempDir tempDir: Path) {
        val storageDir = tempDir.toFile()
        val repo = DesktopAuditRepository(customStorageDir = storageDir)

        val active = repo.getActiveProject()
        assertNotNull(active)
        assertEquals("TPD 728", active.profile.societyCode)

        val storageFile = File(storageDir, "societies.json")
        assertTrue(storageFile.exists(), "Storage file must be created on initialization")
        assertTrue(storageFile.length() > 0, "Storage file must not be empty")
    }

    @Test
    fun testAddAndSwitchSociety(@TempDir tempDir: Path) {
        val storageDir = tempDir.toFile()
        val repo = DesktopAuditRepository(customStorageDir = storageDir)

        val newSoc = repo.addSociety(
            nameTa = "சோதனை சங்கம்",
            nameEn = "Test Society",
            code = "TST 001",
            fy = "2024-2025"
        )

        assertEquals("TST 001", repo.getActiveProject().profile.societyCode)
        assertEquals(2, repo.getAllSocieties().size)

        // Switch back to initial
        val firstSocId = repo.getAllSocieties().first { it.profile.societyCode == "TPD 728" }.profile.id
        repo.switchSociety(firstSocId)
        assertEquals("TPD 728", repo.getActiveProject().profile.societyCode)

        // Verify newly created repository from disk loads the saved state
        val reloadedRepo = DesktopAuditRepository(customStorageDir = storageDir)
        assertEquals(2, reloadedRepo.getAllSocieties().size)
    }

    @Test
    fun testDeleteSocietySafely(@TempDir tempDir: Path) {
        val storageDir = tempDir.toFile()
        val repo = DesktopAuditRepository(customStorageDir = storageDir)

        val newSoc = repo.addSociety(
            nameTa = "நீக்கப்படும் சங்கம்",
            nameEn = "To Delete Society",
            code = "DEL 999",
            fy = "2024-2025"
        )
        assertEquals(2, repo.getAllSocieties().size)
        assertEquals("DEL 999", repo.getActiveProject().profile.societyCode)

        val deleted = repo.deleteSociety(newSoc.profile.id)
        assertTrue(deleted, "Should successfully delete non-sole society")
        assertEquals(1, repo.getAllSocieties().size)
        assertNotEquals("DEL 999", repo.getActiveProject().profile.societyCode)

        // Deleting the last remaining society should be rejected to protect data
        val remainingId = repo.getActiveProject().profile.id
        val deletedLast = repo.deleteSociety(remainingId)
        assertFalse(deletedLast, "Deleting the only remaining society must be prevented")
        assertEquals(1, repo.getAllSocieties().size)
    }

    @Test
    fun testAtomicPersistenceAndBackup(@TempDir tempDir: Path) {
        val storageDir = tempDir.toFile()
        val repo = DesktopAuditRepository(customStorageDir = storageDir)

        val storageFile = File(storageDir, "societies.json")
        val backupFile = File(storageDir, "societies.json.bak")

        // First modification triggers backup of the original state
        repo.addSociety("இரண்டாவது சங்கம்", "Second Society", "SEC 002", "2024-2025")

        assertTrue(storageFile.exists())
        assertTrue(backupFile.exists(), "Backup file (.bak) must be created on update")
        assertTrue(storageFile.length() > 0)
        assertTrue(backupFile.length() > 0)
    }

    @Test
    fun testRecoveryFromBackupWhenPrimaryCorrupted(@TempDir tempDir: Path) {
        val storageDir = tempDir.toFile()
        val repo = DesktopAuditRepository(customStorageDir = storageDir)

        repo.addSociety("முக்கிய சங்கம்", "Important Society", "IMP 100", "2024-2025")
        // Subsequent update moves the 2-society state into backupFile
        val active = repo.getActiveProject()
        repo.updateActiveProject(active.copy(profile = active.profile.copy(villageEn = "Village A")))

        val storageFile = File(storageDir, "societies.json")
        val backupFile = File(storageDir, "societies.json.bak")
        assertTrue(backupFile.exists(), "Backup file must exist")

        // Simulate file truncation / crash during write on primary file
        storageFile.writeText("{\"brokenJson\": [ incomplete")

        // New repository load should automatically recover from backupFile
        val recoveredRepo = DesktopAuditRepository(customStorageDir = storageDir)
        val recoveredSocieties = recoveredRepo.getAllSocieties()
        assertEquals(2, recoveredSocieties.size, "Should recover societies from backup file")
        assertTrue(recoveredSocieties.any { it.profile.societyCode == "IMP 100" })
    }

    @Test
    fun testArchiveWhenBothCorrupted(@TempDir tempDir: Path) {
        val storageDir = tempDir.toFile()
        val storageFile = File(storageDir, "societies.json")
        val backupFile = File(storageDir, "societies.json.bak")

        storageDir.mkdirs()
        storageFile.writeText("corrupted primary")
        backupFile.writeText("corrupted backup")

        val repo = DesktopAuditRepository(customStorageDir = storageDir)
        assertNotNull(repo.getActiveProject(), "Must gracefully fallback to default")

        // Must have preserved corrupted primary to an archive file
        val archiveFiles = storageDir.listFiles { _, name -> name.startsWith("societies.corrupt.") }
        assertNotNull(archiveFiles)
        assertTrue(archiveFiles!!.isNotEmpty(), "Must archive corrupted file to prevent silent data destruction")
    }
}
