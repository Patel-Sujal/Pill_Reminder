package com.example.iot_demo_software_test_21625

import android.app.*
import android.content.*
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.iot_demo_software_test_21625.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import org.json.JSONArray
import org.json.JSONObject

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Reminder"
        val message = intent.getStringExtra("message") ?: "Time to take your medicine"
        val repeat = intent.getBooleanExtra("isRepeating", false)
        val requestCode = intent.getIntExtra("requestCode", -1)
        val reminderId = intent.getStringExtra("reminderId")


        val notificationId = System.currentTimeMillis().toInt()
        showNotification(context, title, message, notificationId)
        saveNotificationToPrefs(context, title, message)

        // Cancel the alarm
        if (!repeat && requestCode != -1) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val cancelIntent = Intent(context, ReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, cancelIntent,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                else
                    PendingIntent.FLAG_UPDATE_CURRENT
            )
            alarmManager.cancel(pendingIntent)
        }


        // Delete from backend + refresh UI
        if (!repeat && !reminderId.isNullOrEmpty()) {
            val token = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
                .getString("token", null)
            if (token != null) {
                RetrofitClient.instance.deleteReminder("Bearer $token", reminderId)
                    .enqueue(object : Callback<Void> {
                        override fun onResponse(call: Call<Void>, response: Response<Void>) {
                            context.sendBroadcast(Intent("com.example.iot_demo_software_test_21625.REMINDER_UPDATED"))
                        }
                        override fun onFailure(call: Call<Void>, t: Throwable) {}
                    })
            } else {
                context.sendBroadcast(Intent("com.example.iot_demo_software_test_21625.REMINDER_UPDATED"))
            }
        }
    }

    private fun showNotification(context: Context, title: String, message: String, notificationId: Int) {
        val channelId = "reminder_channel"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val soundUri = Uri.parse("android.resource://${context.packageName}/raw/notification_sound")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            val channel = NotificationChannel(channelId, "Reminder Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(soundUri, audioAttributes)
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500)
            }
            manager.createNotificationChannel(channel)
        }

        // 🔘 Dismiss button intent
        val dismissIntent = Intent(context, DismissReceiver::class.java).apply {
            putExtra("notification_id", notificationId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            dismissIntent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.navigation_bell)
            .setContentTitle(title)
            .setContentText(message)
            .setSound(soundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .setLights(android.graphics.Color.GREEN, 1000, 1000)
            .addAction(R.drawable.x, "Dismiss", dismissPendingIntent)

        manager.notify(notificationId, builder.build())
    }


    private fun saveNotificationToPrefs(context: Context, title: String, message: String) {
        val sharedPref = context.getSharedPreferences("notifications", Context.MODE_PRIVATE)
        val existing = sharedPref.getString("list", "[]") ?: "[]"
        val array = JSONArray(existing)
        val formattedTime = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        val newObj = JSONObject().apply {
            put("id", System.currentTimeMillis())
            put("title", title)
            put("message", message)
            put("time", formattedTime)
            put("type", "upcoming")
        }
        array.put(newObj)
        sharedPref.edit().putString("list", array.toString()).apply()
    }

}
