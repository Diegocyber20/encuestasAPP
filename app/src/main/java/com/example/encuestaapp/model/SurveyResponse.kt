package com.example.encuestaapp.model

data class SurveyResponse(
    val id: String = "",
    val usageHours: String = "",
    val favoriteSocialMedia: List<String> = emptyList(),
    val shoppingFrequency: String = "",
    val contentPreference: String = "",
    val comments: String = "",
    val timestamp: Long = System.currentTimeMillis()
)