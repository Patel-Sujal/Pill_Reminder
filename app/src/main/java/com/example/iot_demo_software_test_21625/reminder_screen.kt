package com.example.iot_demo_software_test_21625

import android.content.*
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.iot_demo_software_test_21625.model.ReminderResponse
import com.example.iot_demo_software_test_21625.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class reminder_screen : Fragment() {

    private lateinit var reminderContainer: LinearLayout
    private var dayButtons: MutableMap<String, TextView> = mutableMapOf()
    private var selectedDayFull: String = ""

    private val shortToFullDay = mapOf(
        "Mon" to "Monday", "Tue" to "Tuesday", "Wed" to "Wednesday",
        "Thu" to "Thursday", "Fri" to "Friday", "Sat" to "Saturday", "Sun" to "Sunday"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_reminder_screen, container, false)

        reminderContainer = view.findViewById(R.id.reminderContainer)

        view.findViewById<ImageButton>(R.id.addReminderBtn).setOnClickListener {
            startActivity(Intent(requireContext(), schedule_page::class.java))
        }

        for ((shortDay, fullDay) in shortToFullDay) {
            val resId = resources.getIdentifier("day_$shortDay", "id", requireContext().packageName)
            val dayView = view.findViewById<TextView?>(resId)
            if (dayView != null) {
                dayButtons[fullDay] = dayView
                dayView.setOnClickListener { updateSelectedDay(fullDay) }
            }
        }

        val todayFull = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date())
        updateSelectedDay(todayFull)

        return view
    }

    private fun showEmptyView() {
        val noDataLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, 100, 0, 0)
        }

        val image = ImageView(requireContext()).apply {
            setImageResource(R.drawable.default_reminder)
            layoutParams = LinearLayout.LayoutParams(300, 300).apply { gravity = Gravity.CENTER }
        }

        val text = TextView(requireContext()).apply {
            text = "No reminders set for $selectedDayFull"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(resources.getColor(android.R.color.darker_gray, null))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
        }

        noDataLayout.addView(image)
        noDataLayout.addView(text)
        reminderContainer.addView(noDataLayout)
    }


    private fun updateSelectedDay(dayFull: String) {
        selectedDayFull = dayFull
        dayButtons.forEach { (fullDay, button) ->
            button.setBackgroundResource(
                if (fullDay == dayFull) R.drawable.outline_button else android.R.color.transparent
            )
        }
        fetchReminders()
    }

    private fun fetchReminders() {
        val token = requireActivity()
            .getSharedPreferences("auth", Context.MODE_PRIVATE)
            .getString("token", null) ?: return

        RetrofitClient.instance.getReminders("Bearer $token")
            .enqueue(object : Callback<List<ReminderResponse>> {
                override fun onResponse(
                    call: Call<List<ReminderResponse>>,
                    response: Response<List<ReminderResponse>>
                ) {
                    reminderContainer.removeAllViews()

                    val remindersForDay = mutableListOf<ReminderResponse>()
                    response.body()?.forEach { reminder ->
                        if (reminder.days.contains(selectedDayFull)) {
                            if (!reminder.repeat && hasAlreadyTriggered(reminder.time, selectedDayFull)) {
                                // auto delete triggered one-time reminders
                                deleteReminderDay(reminder.id, selectedDayFull)
                            } else {
                                remindersForDay.add(reminder)
                            }
                        }
                    }

                    if (remindersForDay.isEmpty()) {
                        showEmptyView()
                        return
                    }

                    remindersForDay.forEach { reminder ->
                        addReminderView(reminder)
                    }
                }

                override fun onFailure(call: Call<List<ReminderResponse>>, t: Throwable) {
                    showEmptyView()
                }
            })
    }

    private fun hasAlreadyTriggered(time: String, day: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            val now = Calendar.getInstance()
            val reminderCal = Calendar.getInstance()

            val parsedTime = sdf.parse(time)
            reminderCal.time = parsedTime!!
            reminderCal.set(Calendar.YEAR, now.get(Calendar.YEAR))
            reminderCal.set(Calendar.MONTH, now.get(Calendar.MONTH))
            reminderCal.set(Calendar.DAY_OF_MONTH, now.get(Calendar.DAY_OF_MONTH))

            val todayFull = SimpleDateFormat("EEEE", Locale.getDefault()).format(now.time)
            (todayFull == day && reminderCal.before(now))
        } catch (e: Exception) {
            false
        }
    }

    private fun addReminderView(reminder: ReminderResponse) {
        val reminderView = layoutInflater.inflate(R.layout.item_reminder, reminderContainer, false)

        val time12 = try {
            val sdf24 = SimpleDateFormat("HH:mm", Locale.getDefault())
            val sdf12 = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val dateObj = sdf24.parse(reminder.time)
            sdf12.format(dateObj ?: reminder.time)
        } catch (e: Exception) {
            reminder.time
        }

        reminderView.findViewById<TextView>(R.id.medicineName).text = reminder.medicineName
        reminderView.findViewById<TextView>(R.id.medicineTime).text = "Time: $time12"
        reminderView.findViewById<TextView>(R.id.medicineDosage).text = "Dosage: ${reminder.dosage}"
        reminderView.findViewById<TextView>(R.id.medicineNote).text =
            "Note: ${reminder.note.ifEmpty { "None" }}"
        reminderView.findViewById<TextView>(R.id.medicineDays)?.text =
            "Days: ${reminder.days.joinToString(", ")}"
        reminderView.findViewById<TextView>(R.id.medicineUpcoming)?.text =
            calculateUpcomingTime(reminder.time, reminder.repeat, reminder.days)

        val iconResId = resources.getIdentifier(
            reminder.icon.replace(".png", ""), "drawable", requireContext().packageName
        )
        reminderView.findViewById<ImageView>(R.id.medicineIcon).apply {
            if (iconResId != 0) setImageResource(iconResId)
        }

        reminderView.findViewById<ImageView>(R.id.editButton).setOnClickListener {
            val intent = Intent(requireContext(), schedule_page::class.java).apply {
                putExtra("reminderId", reminder.id)
                putExtra("medicineName", reminder.medicineName)
                putExtra("time", reminder.time)
                putExtra("dosage", reminder.dosage)
                putExtra("note", reminder.note)
                putExtra("icon", reminder.icon)
                putStringArrayListExtra("days", ArrayList(reminder.days))
            }
            startActivity(intent)
        }

        reminderView.findViewById<ImageView>(R.id.deleteButton).setOnClickListener {
            deleteReminderDay(reminder.id, selectedDayFull)
        }

        val detailLayout = reminderView.findViewById<LinearLayout>(R.id.reminderDetails)
        reminderView.setOnClickListener {
            detailLayout.visibility =
                if (detailLayout.visibility == View.GONE) View.VISIBLE else View.GONE
        }

        reminderContainer.addView(reminderView)
    }

    private fun deleteReminderDay(reminderId: String, day: String) {
        val token = requireActivity()
            .getSharedPreferences("auth", Context.MODE_PRIVATE)
            .getString("token", null) ?: return

        RetrofitClient.instance.removeDayFromReminder("Bearer $token", reminderId, selectedDayFull)
            .enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    fetchReminders()
                }
                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(requireContext(), "Failed to remove day", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun calculateUpcomingTime(reminderTime: String, isRepeating: Boolean, days: List<String>): String {
        return try {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            val now = Calendar.getInstance()
            val reminderCal = Calendar.getInstance()

            val time = sdf.parse(reminderTime)
            reminderCal.time = time!!
            reminderCal.set(Calendar.SECOND, 0)
            reminderCal.set(Calendar.MILLISECOND, 0)

            var minDiff = Long.MAX_VALUE

            for (day in days) {
                val tempCal = Calendar.getInstance()
                tempCal.set(Calendar.HOUR_OF_DAY, reminderCal.get(Calendar.HOUR_OF_DAY))
                tempCal.set(Calendar.MINUTE, reminderCal.get(Calendar.MINUTE))
                tempCal.set(Calendar.SECOND, 0)
                tempCal.set(Calendar.MILLISECOND, 0)

                val targetDay = when (day) {
                    "Sunday" -> Calendar.SUNDAY
                    "Monday" -> Calendar.MONDAY
                    "Tuesday" -> Calendar.TUESDAY
                    "Wednesday" -> Calendar.WEDNESDAY
                    "Thursday" -> Calendar.THURSDAY
                    "Friday" -> Calendar.FRIDAY
                    "Saturday" -> Calendar.SATURDAY
                    else -> now.get(Calendar.DAY_OF_WEEK)
                }

                val dayOffset = (targetDay - now.get(Calendar.DAY_OF_WEEK) + 7) % 7
                tempCal.add(Calendar.DATE, dayOffset)

                if (dayOffset == 0 && tempCal.before(now)) {
                    tempCal.add(Calendar.DATE, 7)
                }

                val diff = tempCal.timeInMillis - now.timeInMillis
                if (diff < minDiff) minDiff = diff
            }

            val daysLeft = minDiff / (1000*60*60*24)
            val hours = (minDiff / (1000*60*60)) % 24
            val mins = (minDiff / (1000*60)) % 60
            val secs = (minDiff / 1000) % 60
            "Upcoming in ${daysLeft}d ${hours}h ${mins}m ${secs}s"
        } catch (e: Exception) {
            "Time unknown"
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter("com.example.iot_demo_software_test_21625.REMINDER_UPDATED")
        ContextCompat.registerReceiver(
            requireContext(), updateReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED
        )
        fetchReminders()
    }

    override fun onPause() {
        super.onPause()
        try {
            requireContext().unregisterReceiver(updateReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            fetchReminders()
        }
    }
}
