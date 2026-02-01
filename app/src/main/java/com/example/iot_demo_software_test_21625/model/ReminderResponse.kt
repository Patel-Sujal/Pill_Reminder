package com.example.iot_demo_software_test_21625.model

import com.google.gson.annotations.SerializedName

data class ReminderResponse(
    @SerializedName("_id")
    val id: String,
    val medicineName: String,
    val time: String,
    val dosage: String,
    val note: String,
    val days: List<String>,
    val icon: String,
    val repeat: Boolean
)
