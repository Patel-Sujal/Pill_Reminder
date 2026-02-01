package com.example.iot_demo_software_test_21625

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.auth0.android.jwt.JWT
import java.util.*

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", null)

        if (!token.isNullOrEmpty()) {
            val jwt = JWT(token)
            val isExpired = jwt.expiresAt?.before(Date()) ?: true

            if (!isExpired) {
                // Already logged in, go to home
                startActivity(Intent(this, navigation_bar::class.java))
                finish()
                return
            }
        }

        // else show main screen
        setContentView(R.layout.activity_main)

        val loginBtn = findViewById<Button>(R.id.robotcontroller)
        val registerBtn = findViewById<Button>(R.id.registerButton)

        loginBtn.setOnClickListener {
            startActivity(Intent(this, login_page::class.java))
        }

        registerBtn.setOnClickListener {
            startActivity(Intent(this, Register_Page::class.java))
        }
    }
}
