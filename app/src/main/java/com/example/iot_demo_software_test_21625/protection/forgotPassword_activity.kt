package com.example.iot_demo_software_test_21625.protection

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.iot_demo_software_test_21625.R
import com.example.iot_demo_software_test_21625.model.OtpRequest
import com.example.iot_demo_software_test_21625.model.OtpVerificationRequest
import com.example.iot_demo_software_test_21625.network.RetrofitClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class forgotPassword_activity : AppCompatActivity() {

    private lateinit var emailBox: EditText
    private lateinit var otpBox: EditText
    private lateinit var sendOtpBtn: Button
    private lateinit var verifyBtn: Button
    private lateinit var timerText: TextView
    private var countDownTimer: CountDownTimer? = null
    private val duration = 60000L // 60 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        emailBox = findViewById(R.id.forgotpassEmailbox)
        otpBox = findViewById(R.id.forgotpassOTPbox)
        sendOtpBtn = findViewById(R.id.forgotpassSendOtpBtn)
        verifyBtn = findViewById(R.id.forgotpassVerifybtn)
        timerText = findViewById(R.id.timerText)

        verifyBtn.isEnabled = false

        sendOtpBtn.setOnClickListener {
            val email = emailBox.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Enter Email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            RetrofitClient.instance.sendOtp(OtpRequest(email))
                .enqueue(object : Callback<ResponseBody> {
                    override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@forgotPassword_activity, "OTP Sent", Toast.LENGTH_SHORT).show()
                            startCountdown()
                            verifyBtn.isEnabled = true
                            sendOtpBtn.isEnabled = false
                        } else {
                            Toast.makeText(this@forgotPassword_activity, "Email not registered", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                        Toast.makeText(this@forgotPassword_activity, "Failed: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }

        verifyBtn.setOnClickListener {
            val email = emailBox.text.toString().trim()
            val otp = otpBox.text.toString().trim()

            if (email.isEmpty() || otp.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            RetrofitClient.instance.verifyOtp(OtpVerificationRequest(email, otp))
                .enqueue(object : Callback<ResponseBody> {
                    override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@forgotPassword_activity, "OTP Verified", Toast.LENGTH_SHORT).show()
                            countDownTimer?.cancel()
                            timerText.text = ""

                            val intent = Intent(this@forgotPassword_activity, ResetPasswordActivity::class.java)
                            intent.putExtra("email", email)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@forgotPassword_activity, "Invalid OTP", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                        Toast.makeText(this@forgotPassword_activity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }

    private fun startCountdown() {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(duration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = millisUntilFinished / 1000
                timerText.text = "OTP expires in $secondsLeft seconds"
            }

            override fun onFinish() {
                timerText.text = "OTP expired. Please resend."
                sendOtpBtn.isEnabled = true
                verifyBtn.isEnabled = false
            }
        }.start()
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }
}