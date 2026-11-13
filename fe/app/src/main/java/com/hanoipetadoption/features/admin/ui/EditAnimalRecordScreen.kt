package com.hanoipetadoption.features.admin.ui

import androidx.compose.runtime.Composable
import com.hanoipetadoption.features.admin.components.AnimalRecordForm
import com.hanoipetadoption.features.admin.model.RecordPetItem

@Composable
fun EditAnimalRecordScreen(
    record: RecordPetItem,
    onBack: () -> Unit,
    onUpdate: (RecordPetItem) -> Unit
) {
    AnimalRecordForm(onBack = onBack, initialRecord = record, onUpdate = onUpdate)
}
