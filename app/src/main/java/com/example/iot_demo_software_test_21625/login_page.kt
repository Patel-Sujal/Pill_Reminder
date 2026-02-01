package com.example.iot_demo_software_test_21625

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.MotionEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.auth0.android.jwt.JWT
import com.example.iot_demo_software_test_21625.model.LoginRequest
import com.example.iot_demo_software_test_21625.model.LoginResponse
import com.example.iot_demo_software_test_21625.network.RetrofitClient
import com.example.iot_demo_software_test_21625.pages.robot_connection
import com.example.iot_demo_software_test_21625.protection.forgotPassword_activity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class login_page : AppCompatActivity() {

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_page)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnRegister)
        val errorEmail = findViewById<TextView>(R.id.errorEmail)
        val errorPassword = findViewById<TextView>(R.id.errorPassword)
        val tvFooter = findViewById<TextView>(R.id.tvFooter)
        val forgotpasslink=findViewById<TextView>(R.id.forgotPasslink)

        forgotpasslink.setOnClickListener{
            val intent=Intent(this,forgotPassword_activity::class.java)
            startActivity(intent)
        }
        val fullText = "Don’t have an account? Register here!"
        val clickableText = "Register here!"
        val spannable = SpannableString(fullText)
        val start = fullText.indexOf(clickableText)
        val end = start + clickableText.length
        val clickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                startActivity(Intent(this@login_page, Register_Page::class.java))
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = false
                ds.color = Color.parseColor("#4D4D4D")
                ds.typeface = Typeface.DEFAULT_BOLD
            }
        }
        spannable.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        tvFooter.text = spannable
        tvFooter.movementMethod = LinkMovementMethod.getInstance()
        tvFooter.highlightColor = Color.TRANSPARENT

        // 👁 Password visibility toggle
        var isPasswordVisible = false
        etPassword.setOnTouchListener { _, event ->
            val drawableEnd = 2
            if (event.action == MotionEvent.ACTION_UP &&
                event.rawX >= (etPassword.right - etPassword.compoundDrawables[drawableEnd].bounds.width())
            ) {
                isPasswordVisible = !isPasswordVisible
                etPassword.inputType = if (isPasswordVisible)
                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                else
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

                etPassword.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.password_register, 0,
                    if (isPasswordVisible) R.drawable.eyeclose_register else R.drawable.eyeopen_register, 0
                )
                etPassword.setSelection(etPassword.text.length)
                true
            } else false
        }

        // 🚀 Login button click
        btnLogin.setOnClickListener {
            errorEmail.visibility = View.GONE
            errorPassword.visibility = View.GONE

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty()) {
                errorEmail.text = "Email is required"
                errorEmail.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                errorPassword.text = "Password is required"
                errorPassword.visibility = View.VISIBLE
                return@setOnClickListener
            }

            val loginRequest = LoginRequest(email, password)

            RetrofitClient.instance.loginUser(loginRequest).enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val loginResponse = response.body()
                        val user = loginResponse?.user

                        if (user != null) {
                            val editor = getSharedPreferences("auth", MODE_PRIVATE).edit()
                            editor.putString("token", loginResponse.token)
                            editor.putString("name", user.name)
                            editor.putString("email", user.email)
                            editor.putString("phone", user.phone)
                            editor.putString("dob", user.dob)
                            editor.putString("image", user.image ?: "")
                            editor.apply()

                            startActivity(Intent(this@login_page, robot_connection::class.java))
                            finish()
                        } else {
                            Toast.makeText(this@login_page, "Login successful but user data missing", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        when (response.code()) {
                            404 -> {
                                errorEmail.text = "Email not registered. Please sign up first."
                                errorEmail.visibility = View.VISIBLE
                            }
                            401 -> {
                                errorPassword.text = "Incorrect password"
                                errorPassword.visibility = View.VISIBLE
                            }
                            else -> {
                                Toast.makeText(
                                    this@login_page,
                                    "Login failed: ${response.message()}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    Toast.makeText(this@login_page, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}
