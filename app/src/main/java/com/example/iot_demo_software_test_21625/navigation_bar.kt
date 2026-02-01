package com.example.iot_demo_software_test_21625

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.AlarmManager
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.auth0.android.jwt.JWT
import com.example.iot_demo_software_test_21625.utils.NotificationManager

class navigation_bar : AppCompatActivity() {

    private lateinit var iconViews: List<Pair<ImageButton, View>>
    private lateinit var badge: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ✅ request POST_NOTIFICATIONS permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
            != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }

        //if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        //    val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        //    if (!alarmManager.canScheduleExactAlarms()) {
        //        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        //        startActivity(intent)
        //    }
        //}

        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", null)
        if (token.isNullOrEmpty() || JWT(token).isExpired(0)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_navigation_bar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.navigation)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val user_icon = findViewById<ImageButton>(R.id.nav_profile)
        val user_robot = findViewById<ImageButton>(R.id.nav_robot)
        val user_home = findViewById<ImageButton>(R.id.nav_home)
        val user_notification = findViewById<ImageButton>(R.id.nav_notify)
        val user_reminder = findViewById<ImageButton>(R.id.nav_history)

        val underline_profile = findViewById<View>(R.id.nav_profile_indicator)
        val underline_robot = findViewById<View>(R.id.nav_robot_indicator)
        val underline_home = findViewById<View>(R.id.nav_home_indicator)
        val underline_notify = findViewById<View>(R.id.nav_notify_indicator)
        val underline_history = findViewById<View>(R.id.nav_history_indicator)

        badge = findViewById(R.id.nav_notify_badge)

        iconViews = listOf(
            user_icon to underline_profile,
            user_robot to underline_robot,
            user_home to underline_home,
            user_notification to underline_notify,
            user_reminder to underline_history
        )

        user_icon.setOnClickListener {
            setActive(user_icon, underline_profile)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, user_screen())
                .commit()
        }

        user_robot.setOnClickListener {
            setActive(user_robot, underline_robot)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, robot_screen())
                .commit()
        }

        user_home.setOnClickListener {
            setActive(user_home, underline_home)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, home_screen())
                .commit()
        }

        user_notification.setOnClickListener {
            setActive(user_notification, underline_notify)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, notification_screen())
                .commit()
        }

        user_reminder.setOnClickListener {
            setActive(user_reminder, underline_history)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, reminder_screen())
                .commit()
        }

        if (savedInstanceState == null) {
            setActive(user_home, underline_home)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, home_screen())
                .commit()
        }
    }

    override fun onResume() {
        super.onResume()
        updateNotificationBadge()
    }

    private fun updateNotificationBadge() {
        val notifications = NotificationManager.getNotifications(this)
        val unreadCount = notifications.count { !it.isRead }

        badge.visibility = if (unreadCount > 0) View.VISIBLE else View.GONE
        badge.text = if (unreadCount > 9) "9+" else unreadCount.toString()
    }

    private fun setActive(selectedIcon: ImageButton, selectedUnderline: View) {
        iconViews.forEach { (icon, underline) ->
            if (icon == selectedIcon) {
                underline.visibility = View.VISIBLE
                animateBounceBack(icon)
                icon.setColorFilter(Color.parseColor("#4D4D4D"))
            } else {
                underline.visibility = View.INVISIBLE
                icon.scaleX = 1.0f
                icon.scaleY = 1.0f
                icon.setColorFilter(Color.parseColor("#797775"))
            }
        }
        updateNotificationBadge()
    }

    private fun animateBounceBack(view: View) {
        val scaleUpX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1.2f)
        val scaleUpY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1.2f)
        val scaleDownX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1.0f)
        val scaleDownY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1.0f)

        val scaleUp = AnimatorSet().apply {
            playTogether(scaleUpX, scaleUpY)
            duration = 200
            interpolator = OvershootInterpolator()
        }

        val scaleDown = AnimatorSet().apply {
            playTogether(scaleDownX, scaleDownY)
            duration = 200
            interpolator = OvershootInterpolator()
        }

        AnimatorSet().apply {
            playSequentially(scaleUp, scaleDown)
            start()
        }
    }







}
