package com.audit.rcgenerator.domain.model

enum class AppLanguage(val code: String, val displayName: String) {
    TAMIL("ta", "தமிழ்"),
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी");

    fun isEnglish(): Boolean = this == ENGLISH
    fun isTamil(): Boolean = this == TAMIL
    fun isHindi(): Boolean = this == HINDI
}


