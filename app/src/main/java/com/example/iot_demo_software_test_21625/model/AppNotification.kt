package com.example.iot_demo_software_test_21625.model

data class AppNotification(
    val id: Long,
    val title: String,
    val message: String,
    val time: String,
    val type: String,
    var isRead: Boolean = false
)
