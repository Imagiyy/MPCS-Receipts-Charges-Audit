package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SocietyProfile(
    val id: String = "default",
    val societyNameEn: String = "Primary Milk Producers Cooperative Society",
    val societyNameTa: String = "தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம்",
    val societyNameHi: String = "प्राथमिक दुग्ध उत्पादक सहकारी समिति",
    val societyCode: String = "TPD 728",
    val villageEn: String = "Vellore",
    val villageTa: String = "வேலூர்",
    val villageHi: String = "वेल्लूर",
    val unionEn: String = "Tiruchirappalli District Milk Union",
    val unionTa: String = "திருச்சிராப்பள்ளி மாவட்ட பால் உற்பத்தியாளர்கள் ஒன்றியம்",
    val unionHi: String = "तिरुचिरापल्ली जिला दुग्ध उत्पादक संघ",
    val financialYear: String = "2024-2025",
    val previousFinancialYear: String = "2023-2024",
    val auditorName: String = "K. Ramanathan",
    val auditorDesignationEn: String = "Cooperative Audit Officer",
    val auditorDesignationTa: String = "கூட்டுறவு தணிக்கை அலுவலர்",
    val auditorDesignationHi: String = "सहकारी लेखा परीक्षा अधिकारी",
    val auditDate: String = "14-11-2026",
    val notes: String = ""
) {
    fun societyName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> societyNameEn
        AppLanguage.TAMIL -> societyNameTa.ifBlank { societyNameEn }
        AppLanguage.HINDI -> societyNameHi.ifBlank { societyNameEn }
    }

    fun village(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> villageEn
        AppLanguage.TAMIL -> villageTa.ifBlank { villageEn }
        AppLanguage.HINDI -> villageHi.ifBlank { villageEn }
    }

    fun union(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> unionEn
        AppLanguage.TAMIL -> unionTa.ifBlank { unionEn }
        AppLanguage.HINDI -> unionHi.ifBlank { unionEn }
    }

    fun auditorDesignation(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> auditorDesignationEn
        AppLanguage.TAMIL -> auditorDesignationTa.ifBlank { auditorDesignationEn }
        AppLanguage.HINDI -> auditorDesignationHi.ifBlank { auditorDesignationEn }
    }
}
