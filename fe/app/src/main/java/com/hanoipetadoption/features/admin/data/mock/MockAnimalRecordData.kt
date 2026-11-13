package com.hanoipetadoption.features.admin.data.mock

import com.hanoipetadoption.core.data.model.DongVat
import com.hanoipetadoption.features.admin.model.RecordPetItem

internal fun sampleAnimalRecords(baseList: List<DongVat>): List<RecordPetItem> =
listOf(
            RecordPetItem(
                code = "HDV-2026-0001",
                pet = baseList.find { it.maDongVat == "DV002" } ?: baseList[1],
                daysAtStation = "Lưu trạm 12 ngày",
                statusTag = "Sẵn sàng nhận nuôi",
                medicalNote = "💉 Vắc-xin 4 bệnh & tẩy giun",
                ratingText = "5/5",
                rescueLocationNote = "Ca cứu hộ #CS1-2024-0428 [Cầu..."
            ),
            RecordPetItem(
                code = "HDV-2026-0002",
                pet = baseList.find { it.maDongVat == "DV001" } ?: baseList[0],
                daysAtStation = "Lưu trạm 5 ngày",
                statusTag = "Đang điều trị",
                medicalNote = "🏥 Hạ thân nhiệt nhẹ, theo dõi 24h",
                ratingText = "3/5",
                rescueLocationNote = "Cứu hộ kẹt cống Cầu Giấy (02/0..."
            ),
            RecordPetItem(
                code = "HDV-2026-0003",
                pet = baseList.find { it.maDongVat == "DV003" } ?: baseList[2],
                daysAtStation = "Lưu trạm 21 ngày",
                statusTag = "Chờ xét duyệt đơn",
                medicalNote = "✅ Đã triệt sản & ổn định",
                ratingText = "4/5",
                rescueLocationNote = "Người dân giao nộp Kim Mã (28/..."
            ),
            RecordPetItem(
                code = "HDV-2026-0004",
                pet = baseList.find { it.maDongVat == "DV004" } ?: baseList[3],
                daysAtStation = "Lưu trạm 35 ngày",
                statusTag = "Chờ bàn giao",
                medicalNote = "✅ Khỏe mạnh, thân thiện",
                ratingText = "5/5",
                rescueLocationNote = "Trạm cứu hộ HPA tiếp nhận"
            ),
            RecordPetItem(
                code = "HDV-2026-0005",
                pet = baseList.find { it.maDongVat == "DV005" } ?: baseList[4],
                daysAtStation = "Lưu trạm 8 ngày",
                statusTag = "Sẵn sàng nhận nuôi",
                medicalNote = "💉 Đã tiêm phòng dại & tẩy giun",
                ratingText = "5/5",
                rescueLocationNote = "Người dân tự nguyện đưa đến"
            )
        )
