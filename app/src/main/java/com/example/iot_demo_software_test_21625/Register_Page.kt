package com.example.iot_demo_software_test_21625

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Patterns
import android.view.MotionEvent
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.iot_demo_software_test_21625.model.User
import com.example.iot_demo_software_test_21625.network.RetrofitClient
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar

class Register_Page : AppCompatActivity() {
    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register_page)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.register)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etDob = findViewById<EditText>(R.id.etDob)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        val errorName = findViewById<TextView>(R.id.errorName)
        val errorEmail = findViewById<TextView>(R.id.errorEmail)
        val errorPhone = findViewById<TextView>(R.id.errorPhone)
        val errorDob = findViewById<TextView>(R.id.errorDob)
        val errorPassword = findViewById<TextView>(R.id.errorPassword)
        val errorConfirmPassword = findViewById<TextView>(R.id.errorConfirmPassword)
        val tvFooter = findViewById<TextView>(R.id.tvFooter)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        tvFooter.setOnClickListener {
            startActivity(Intent(this, login_page::class.java))
        }

        fun validateInputs(): Boolean {
            var isValid = true
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val dob = etDob.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            errorName.visibility = View.GONE
            errorEmail.visibility = View.GONE
            errorPhone.visibility = View.GONE
            errorDob.visibility = View.GONE
            errorPassword.visibility = View.GONE
            errorConfirmPassword.visibility = View.GONE

            if (name.isEmpty()) {
                errorName.text = "Name is required"
                errorName.visibility = View.VISIBLE
                isValid = false
            }

            if (email.isEmpty()) {
                errorEmail.text = "Email is required"
                errorEmail.visibility = View.VISIBLE
                isValid = false
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                errorEmail.text = "Invalid email format"
                errorEmail.visibility = View.VISIBLE
                isValid = false
            }

            if (phone.length != 10) {
                errorPhone.text = "Enter a valid 10-digit number"
                errorPhone.visibility = View.VISIBLE
                isValid = false
            }

            if (dob.isEmpty()) {
                errorDob.text = "Select date of birth"
                errorDob.visibility = View.VISIBLE
                isValid = false
            }

            if (password.length < 6) {
                errorPassword.text = "Minimum 6 characters"
                errorPassword.visibility = View.VISIBLE
                isValid = false
            }

            if (confirmPassword != password) {
                errorConfirmPassword.text = "Passwords do not match"
                errorConfirmPassword.visibility = View.VISIBLE
                isValid = false
            }

            return isValid
        }

        fun EditText.watchForValidation(validator: () -> Unit) {
            this.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) = validator()
            })
        }

        etName.watchForValidation { validateInputs() }
        etEmail.watchForValidation { validateInputs() }
        etPhone.watchForValidation { validateInputs() }
        etPassword.watchForValidation { validateInputs() }
        etConfirmPassword.watchForValidation { validateInputs() }

        var isPasswordVisible = false
        var isConfirmPasswordVisible = false

        etPassword.setOnTouchListener { _, event ->
            val DRAWABLE_END = 2
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (etPassword.right - etPassword.compoundDrawables[DRAWABLE_END].bounds.width())) {
                    isPasswordVisible = !isPasswordVisible
                    if (isPasswordVisible) {
                        etPassword.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        etPassword.setCompoundDrawablesWithIntrinsicBounds(R.drawable.password_register, 0, R.drawable.eyeclose_register, 0)
                    } else {
                        etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        etPassword.setCompoundDrawablesWithIntrinsicBounds(R.drawable.password_register, 0, R.drawable.eyeopen_register, 0)
                    }
                    etPassword.setSelection(etPassword.text.length)
                    return@setOnTouchListener true
                }
            }
            false
        }

        etConfirmPassword.setOnTouchListener { _, event ->
            val DRAWABLE_END = 2
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (etConfirmPassword.right - etConfirmPassword.compoundDrawables[DRAWABLE_END].bounds.width())) {
                    isConfirmPasswordVisible = !isConfirmPasswordVisible
                    if (isConfirmPasswordVisible) {
                        etConfirmPassword.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        etConfirmPassword.setCompoundDrawablesWithIntrinsicBounds(R.drawable.key_register, 0, R.drawable.eyeclose_register, 0)
                    } else {
                        etConfirmPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        etConfirmPassword.setCompoundDrawablesWithIntrinsicBounds(R.drawable.key_register, 0, R.drawable.eyeopen_register, 0)
                    }
                    etConfirmPassword.setSelection(etConfirmPassword.text.length)
                    return@setOnTouchListener true
                }
            }
            false
        }

        etDob.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val dob = "${selectedDay.toString().padStart(2, '0')}/${(selectedMonth + 1).toString().padStart(2, '0')}/$selectedYear"
                etDob.setText(dob)
                validateInputs()
            }, year, month, day)

            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }

        etEmail.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val email = s.toString().trim()
                if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    RetrofitClient.instance.checkEmail(email).enqueue(object : Callback<Map<String, Boolean>> {
                        override fun onResponse(call: Call<Map<String, Boolean>>, response: Response<Map<String, Boolean>>) {
                            if (response.isSuccessful && response.body()?.get("exists") == true) {
                                errorEmail.text = "Email already registered. Try logging in."
                                errorEmail.visibility = View.VISIBLE
                            } else {
                                errorEmail.visibility = View.GONE
                            }
                        }

                        override fun onFailure(call: Call<Map<String, Boolean>>, t: Throwable) {}
                    })
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnRegister.setOnClickListener {
            if (validateInputs()) {
                val user = User(
                    etName.text.toString(),
                    etEmail.text.toString(),
                    etPhone.text.toString(),
                    etDob.text.toString(),
                    etPassword.text.toString(),
                    image = ""
                )

                btnRegister.isEnabled = false
                btnRegister.text = ""
                progressBar.visibility = View.VISIBLE

                RetrofitClient.instance.registerUser(user).enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        progressBar.visibility = View.GONE
                        btnRegister.isEnabled = true
                        btnRegister.text = "Register"

                        when (response.code()) {
                            200, 201 -> {
                                Snackbar.make(btnRegister, "Registered successfully", Snackbar.LENGTH_LONG).show()
                                finish()
                            }
                            409 -> {
                                errorEmail.text = "Email already registered. Try logging in."
                                errorEmail.visibility = View.VISIBLE
                            }
                            else -> {
                                Snackbar.make(btnRegister, "Something went wrong: ${response.code()}", Snackbar.LENGTH_LONG).show()
                            }
                        }
                    }

                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        progressBar.visibility = View.GONE
                        btnRegister.isEnabled = true
                        btnRegister.text = "Register"
                        Snackbar.make(btnRegister, "Failed: ${t.message}", Snackbar.LENGTH_LONG).show()
                    }
                })
            }
        }
    }
}
