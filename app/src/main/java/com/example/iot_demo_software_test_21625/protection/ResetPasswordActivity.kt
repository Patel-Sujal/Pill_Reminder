package com.example.iot_demo_software_test_21625.protection

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.iot_demo_software_test_21625.R
import com.example.iot_demo_software_test_21625.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var newPasswordBox: EditText
    private lateinit var confirmPasswordBox: EditText
    private lateinit var resetPasswordBtn: Button
    private lateinit var email: String // From Intent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        newPasswordBox = findViewById(R.id.newPasswordBox)
        confirmPasswordBox = findViewById(R.id.confirmPasswordBox)
        resetPasswordBtn = findViewById(R.id.resetPasswordBtn)

        email = intent.getStringExtra("email") ?: ""

        resetPasswordBtn.setOnClickListener {
            val newPass = newPasswordBox.text.toString().trim()
            val confirmPass = confirmPasswordBox.text.toString().trim()

            if (!isPasswordValid(newPass)) {
                newPasswordBox.error = "Weak password!"
                return@setOnClickListener
            }

            if (newPass != confirmPass) {
                confirmPasswordBox.error = "Passwords don't match"
                return@setOnClickListener
            }

            resetPassword(email, newPass)
        }
    }

    private fun isPasswordValid(password: String): Boolean {
        val regex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{8,20}$")
        return password.matches(regex)
    }

    private fun resetPassword(email: String, newPassword: String) {
        val request = mapOf("email" to email, "newPassword" to newPassword)

        RetrofitClient.instance.resetPassword(request).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ResetPasswordActivity, "Password reset!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@ResetPasswordActivity, "Error resetting password", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@ResetPasswordActivity, "Server error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}