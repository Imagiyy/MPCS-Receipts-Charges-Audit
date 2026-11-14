package com.audit.rcgenerator.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SocietyProfile(
    val id: String = "default",
    val societyNameEn: String = "Primary Milk Producers Cooperative Society",
    val societyNameTa: String = "தொடக்க பால் உற்பத்தியாளர்கள் கூட்டுறவு சங்கம்",
    val societyCode: String = "TPD 728",
    val villageEn: String = "Thottiyam",
    val villageTa: String = "தொட்டியம்",
    val unionEn: String = "Tiruchirappalli District Milk Union",
    val unionTa: String = "திருச்சிராப்பள்ளி மாவட்ட பால் உற்பத்தியாளர்கள் ஒன்றியம்",
    val financialYear: String = "2024-2025",
    val previousFinancialYear: String = "2023-2024",
    val auditorName: String = "K. Ramanathan",
    val auditorDesignationEn: String = "Cooperative Audit Officer",
    val auditorDesignationTa: String = "கூட்டுறவு தணிக்கை அலுவலர்",
    val auditDate: String = "14-11-2026",
    val notes: String = ""
)

