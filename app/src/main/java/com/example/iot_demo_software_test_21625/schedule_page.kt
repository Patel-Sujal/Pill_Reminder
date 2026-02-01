package com.example.iot_demo_software_test_21625

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.iot_demo_software_test_21625.model.ReminderRequest
import com.example.iot_demo_software_test_21625.network.RetrofitClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class schedule_page : AppCompatActivity() {

    private var reminderId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_schedule_page)

        val etMedicine = findViewById<EditText>(R.id.etMedicine)
        val etDosage = findViewById<EditText>(R.id.etDosage)
        val etNote = findViewById<EditText>(R.id.etNote)
        val timePicker = findViewById<TimePicker>(R.id.timePicker)
        val cbRepeat = findViewById<CheckBox>(R.id.cbRepeat)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnCancel = findViewById<Button>(R.id.btnCancel)

        val dayCheckboxes = listOf(
            findViewById<CheckBox>(R.id.cbSun),
            findViewById<CheckBox>(R.id.cbMon),
            findViewById<CheckBox>(R.id.cbTue),
            findViewById<CheckBox>(R.id.cbWed),
            findViewById<CheckBox>(R.id.cbThu),
            findViewById<CheckBox>(R.id.cbFri),
            findViewById<CheckBox>(R.id.cbSat)
        )

        // Set time picker to current time by default
        val now = Calendar.getInstance()
        if (Build.VERSION.SDK_INT >= 23) {
            timePicker.hour = now.get(Calendar.HOUR_OF_DAY)
            timePicker.minute = now.get(Calendar.MINUTE)
        } else {
            timePicker.currentHour = now.get(Calendar.HOUR_OF_DAY)
            timePicker.currentMinute = now.get(Calendar.MINUTE)
        }

        val iconSpinner = findViewById<Spinner>(R.id.iconSpinner)
        val iconList = listOf(R.drawable.set_medicine, R.drawable.reminder_tablet, R.drawable.reminder_eyedrop, R.drawable.reminder_lquid)
        val iconNames = listOf("set_medicine.png", "reminder_tablet.png", "reminder_eyedrop.png", "reminder_lquid.png")
        iconSpinner.adapter = object : BaseAdapter() {
            override fun getCount() = iconList.size
            override fun getItem(position: Int) = iconList[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?) =
                LinearLayout(this@schedule_page).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(8, 8, 8, 8)
                    addView(ImageView(this@schedule_page).apply {
                        setImageResource(iconList[position])
                        layoutParams = LinearLayout.LayoutParams(64, 64)
                    })
                    addView(ImageView(this@schedule_page).apply {
                        setImageResource(R.drawable.down_register)
                        layoutParams = LinearLayout.LayoutParams(24, 24).apply { leftMargin = 12 }
                    })
                }
            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup?) =
                LinearLayout(this@schedule_page).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(16, 16, 16, 16)
                    addView(ImageView(this@schedule_page).apply {
                        setImageResource(iconList[position])
                        layoutParams = LinearLayout.LayoutParams(96, 96)
                    })
                }
        }

        // Prefill edit
        reminderId = intent.getStringExtra("reminderId")
        etMedicine.setText(intent.getStringExtra("medicineName") ?: "")
        etDosage.setText(intent.getStringExtra("dosage") ?: "")
        etNote.setText(intent.getStringExtra("note") ?: "")
        intent.getStringExtra("time")?.split(":")?.let {
            if (Build.VERSION.SDK_INT >= 23) {
                timePicker.hour = it.getOrNull(0)?.toIntOrNull() ?: now.get(Calendar.HOUR_OF_DAY)
                timePicker.minute = it.getOrNull(1)?.toIntOrNull() ?: now.get(Calendar.MINUTE)
            } else {
                timePicker.currentHour = it.getOrNull(0)?.toIntOrNull() ?: now.get(Calendar.HOUR_OF_DAY)
                timePicker.currentMinute = it.getOrNull(1)?.toIntOrNull() ?: now.get(Calendar.MINUTE)
            }
        }
        intent.getStringExtra("icon")?.let {
            val idx = iconNames.indexOf(it)
            if (idx >= 0) iconSpinner.setSelection(idx)
        }
        intent.getStringArrayListExtra("days")?.forEach {
            when(it){
                "Sunday" -> dayCheckboxes[0].isChecked = true
                "Monday" -> dayCheckboxes[1].isChecked = true
                "Tuesday" -> dayCheckboxes[2].isChecked = true
                "Wednesday" -> dayCheckboxes[3].isChecked = true
                "Thursday" -> dayCheckboxes[4].isChecked = true
                "Friday" -> dayCheckboxes[5].isChecked = true
                "Saturday" -> dayCheckboxes[6].isChecked = true
            }
        }
        cbRepeat.isChecked = (intent.getStringArrayListExtra("days")?.size ?: 0) > 1


        btnSave.setOnClickListener {
            try {
                val medicine = etMedicine.text.toString().trim()
                val dosageInput = etDosage.text.toString().trim()
                val dosage = dosageInput.toFloatOrNull()
                val note = etNote.text.toString().trim()

                if (medicine.isEmpty() || dosageInput.isEmpty() || dosage == null || dosage <= 0) {
                    Toast.makeText(this, "Fill all fields properly.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val selectedDays = mutableListOf<String>()
                dayCheckboxes.forEachIndexed { i, cb ->
                    if (cb.isChecked) selectedDays.add(
                        listOf("Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday")[i]
                    )
                }

                // If no day selected, auto select today
                if (selectedDays.isEmpty()) {
                    val todayIdx = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1
                    selectedDays.add(
                        listOf("Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday")[todayIdx]
                    )
                }

                // ✅ repeat logic
                val repeat = cbRepeat.isChecked || selectedDays.size > 1
                cbRepeat.isChecked = repeat // auto check if multi day

                val hour = if (Build.VERSION.SDK_INT >= 23) timePicker.hour else timePicker.currentHour
                val min = if (Build.VERSION.SDK_INT >= 23) timePicker.minute else timePicker.currentMinute
                val formattedTime = String.format("%02d:%02d", hour, min)
                val icon = iconNames[iconSpinner.selectedItemPosition]

                // Now pass repeat boolean correctly
                val reminder = ReminderRequest(medicine, icon, formattedTime, dosageInput, repeat, selectedDays, note)

                selectedDays.forEach { day ->
                    val idx = listOf("Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday").indexOf(day)
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, min)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                        val offset = (idx + 1 - get(Calendar.DAY_OF_WEEK) + 7) % 7
                        add(Calendar.DATE, offset)
                        if (offset == 0 && before(Calendar.getInstance())) add(Calendar.DATE, 7)
                    }
                    scheduleAlarm(cal, false, "$medicine$day$hour$min".hashCode(), medicine)
                }


                val token = getSharedPreferences("auth", MODE_PRIVATE).getString("token", null) ?: return@setOnClickListener
                val call = if (reminderId != null)
                    RetrofitClient.instance.updateReminder(reminderId!!, reminder, "Bearer $token")
                else
                    RetrofitClient.instance.addReminder(reminder, "Bearer $token")

                call.enqueue(object : Callback<ResponseBody> {
                    override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                        Toast.makeText(this@schedule_page, "Saved!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                        Toast.makeText(this@schedule_page, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            } catch (e: Exception) {
                Toast.makeText(this, "Crash: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }


        btnCancel.setOnClickListener { finish() }
    }

    private fun scheduleAlarm(cal: Calendar, repeat: Boolean, requestCode: Int, medicine: String) {
        val intent = Intent(this, ReminderReceiver::class.java).apply {
            putExtra("title", "Medicine Reminder")
            putExtra("message", "Time to take: $medicine")
            putExtra("isRepeating", repeat)
            putExtra("reminderId", reminderId ?: "")
            putExtra("requestCode", requestCode)
        }

        val pi = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        )

        val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi)

        try {
            if (repeat) {
                am.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    AlarmManager.INTERVAL_DAY * 7,
                    pi
                )
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
            am.set(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        }
    }

}
