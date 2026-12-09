package com.hanoipetadoption.features.admin.ui

import androidx.compose.runtime.Composable
import com.hanoipetadoption.features.admin.components.AnimalRecordForm
import com.hanoipetadoption.features.admin.model.RecordPetItem

@Composable
fun AddAnimalRecordScreen(
    onBack: () -> Unit,
    newRecordNumber: Int = 1,
    onCreate: ((RecordPetItem) -> Unit)? = null,
) {
    AnimalRecordForm(
        onBack = onBack,
        newRecordNumber = newRecordNumber,
        onCreate = onCreate,
    )
}
