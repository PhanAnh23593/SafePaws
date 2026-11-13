package com.hanoipetadoption.features.admin.model

internal data class AnimalRecordInput(
    val name: String,
    val breed: String,
    val age: String,
    val weight: String,
    val coat: String,
    val photo: String?,
    val date: String,
    val source: String,
    val rescueCode: String,
)
