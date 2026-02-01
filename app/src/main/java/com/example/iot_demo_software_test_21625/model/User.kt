package com.example.iot_demo_software_test_21625.model

data class User(
    val name: String,
    val email: String,
    val phone: String,
    val dob: String,
    val password: String,
    val image: String = ""
)
