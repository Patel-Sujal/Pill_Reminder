package com.example.iot_demo_software_test_21625

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.iot_demo_software_test_21625.model.AppNotification
import com.example.iot_demo_software_test_21625.utils.NotificationManager

class notification_screen : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var countText: TextView
    private lateinit var adapter: NotificationAdapter
    private val notificationList = mutableListOf<AppNotification>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_notification_screen, container, false)

        recyclerView = view.findViewById(R.id.notificationRecycler)
        emptyText = view.findViewById(R.id.emptyText)
        countText = view.findViewById(R.id.allCount)  // your "All (x)" text

        adapter = NotificationAdapter(notificationList) { count ->
            updateCount(count)
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        val markText = view.findViewById<TextView>(R.id.markText)
        val markIcon = view.findViewById<ImageView>(R.id.markIcon)

        val markAllReadAction = {
            NotificationManager.markAllAsRead(requireContext())
            notificationList.forEach { it.isRead = true }
            adapter.notifyDataSetChanged()
            updateCount(notificationList.size)
        }

        markText.setOnClickListener { markAllReadAction() }
        markIcon?.setOnClickListener { markAllReadAction() }

        loadNotifications()

        return view
    }

    private fun loadNotifications() {
        notificationList.clear()
        notificationList.addAll(NotificationManager.getNotifications(requireContext()))
        adapter.notifyDataSetChanged()
        updateCount(notificationList.size)
        emptyText.visibility = if (notificationList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun updateCount(count: Int) {
        countText.text = "All ($count)"
    }
}
