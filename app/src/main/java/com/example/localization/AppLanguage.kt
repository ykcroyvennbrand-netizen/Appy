package com.example.localization

enum class AppLanguage(val code: String, val displayLabel: String, val shortLabel: String) {
    ENGLISH("en", "English", "EN"),
    BANGLA("bn", "বাংলা", "বাং");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}
