package com.calmcalorie.app.ui.portion

data class PortionItemUi(
    val id: String,
    val englishName: String,
    val grams: Double,
    val oilGrams: Double,
    val totalKcal: Int,
    val isVerified: Boolean
)

data class PortionReviewUiState(
    val items: List<PortionItemUi> = emptyList(),
    val isSaving: Boolean = false
)