package com.example.iot_demo_software_test_21625.utils

import android.content.Context
import com.example.iot_demo_software_test_21625.model.AppNotification
import org.json.JSONArray
import org.json.JSONObject

object NotificationManager {

    private const val PREFS_NAME = "notifications"
    private const val LIST_KEY = "list"

    fun getNotifications(context: Context): List<AppNotification> {
        val shared = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = shared.getString(LIST_KEY, "[]") ?: "[]"
        val array = JSONArray(jsonStr)
        val list = mutableListOf<AppNotification>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                AppNotification(
                    id = obj.getLong("id"),
                    title = obj.getString("title"),
                    message = obj.getString("message"),
                    time = obj.getString("time"),
                    type = obj.getString("type"),
                    isRead = obj.optBoolean("isRead", false)
                )
            )
        }
        return list
    }

    fun deleteNotification(context: Context, id: Long) {
        val shared = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = shared.getString(LIST_KEY, "[]") ?: "[]"
        val array = JSONArray(jsonStr)
        val newArray = JSONArray()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            if (obj.getLong("id") != id) {
                newArray.put(obj)
            }
        }
        shared.edit().putString(LIST_KEY, newArray.toString()).apply()
    }

    fun markAllAsRead(context: Context) {
        val shared = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = shared.getString(LIST_KEY, "[]") ?: "[]"
        val array = JSONArray(jsonStr)
        for (i in 0 until array.length()) {
            array.getJSONObject(i).put("isRead", true)
        }
        shared.edit().putString(LIST_KEY, array.toString()).apply()
    }

    fun markNotificationAsRead(context: Context, id: Long) {
        val shared = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = shared.getString(LIST_KEY, "[]") ?: "[]"
        val array = JSONArray(jsonStr)
        val newArray = JSONArray()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            if (obj.getLong("id") == id) {
                obj.put("isRead", true)
            }
            newArray.put(obj)
        }
        shared.edit().putString(LIST_KEY, newArray.toString()).apply()
    }
}
