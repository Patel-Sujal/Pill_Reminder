package com.example.iot_demo_software_test_21625.model

data class ReminderRequest(
    val medicine: String,
    val icon: String,
    val time: String,
    val dosage: String,
    val repeat: Boolean,
    val days: List<String>,
    val note: String
)