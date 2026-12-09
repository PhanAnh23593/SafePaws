package com.hanoipetadoption.features.admin.validation

import com.hanoipetadoption.features.admin.model.AnimalRecordInput

internal fun parseAnimalWeight(value: String): Double? =
    value.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }

/** Keeps form validation independent of composition and edit/create modes. */
internal fun validateAnimalRecord(input: AnimalRecordInput): Map<String, String> = buildMap {
    if (input.photo.isNullOrBlank()) put("photo", "Vui lòng chọn ảnh đại diện")
    if (input.name.isBlank()) put("name", "Vui lòng nhập tên bé")
    if (input.breed.isBlank()) put("breed", "Vui lòng nhập giống loài")
    if (input.age.isBlank()) put("age", "Vui lòng nhập tuổi")
    if (input.coat.isBlank()) put("coat", "Vui lòng nhập màu sắc")
    if (input.weight.isBlank()) {
        put("weight", "Vui lòng nhập cân nặng")
    } else if (parseAnimalWeight(input.weight) == null) {
        put("weight", "Cân nặng phải là số lớn hơn 0")
    }
    if (input.date.isBlank()) put("date", "Vui lòng chọn ngày tiếp nhận")
    if (input.source == "Ca cứu hộ" && input.rescueCode.isBlank()) {
        put("rescue", "Vui lòng chọn ca cứu hộ. Hiện chưa có dữ liệu để lựa chọn.")
    }
}
