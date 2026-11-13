package com.hanoipetadoption.features.admin.model

import com.hanoipetadoption.core.data.model.DongVat

data class RecordPetItem(
    val code: String,
    val pet: DongVat,
    val daysAtStation: String,
    val statusTag: String, // "Sẵn sàng nhận nuôi", "Đang điều trị", "Chờ xét duyệt đơn", "Chờ bàn giao"
    val medicalNote: String,
    val ratingText: String,
    val rescueLocationNote: String,
    val personalityNote: String = "",
    val healthFlags: List<String> = emptyList()
)
