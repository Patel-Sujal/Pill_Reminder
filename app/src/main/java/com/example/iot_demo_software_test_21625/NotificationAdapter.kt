package com.example.iot_demo_software_test_21625

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iot_demo_software_test_21625.model.AppNotification
import com.example.iot_demo_software_test_21625.utils.NotificationManager

class NotificationAdapter(
    private val items: MutableList<AppNotification>,
    private val updateCountCallback: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.title)
        val message: TextView = view.findViewById(R.id.message)
        val time: TextView = view.findViewById(R.id.time)
        val deleteButton: ImageView = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = items[position]
        holder.title.text = notification.title
        holder.message.text = notification.message
        holder.time.text = notification.time

        holder.itemView.alpha = if (notification.isRead) 0.8f else 1f

        // ✅ Only allow marking as read if not already
        holder.itemView.setOnClickListener {
            if (!notification.isRead) {
                NotificationManager.markNotificationAsRead(holder.itemView.context, notification.id)
                notification.isRead = true
                notifyItemChanged(position)
            }
        }

        holder.deleteButton.setOnClickListener {
            NotificationManager.deleteNotification(holder.itemView.context, notification.id)
            items.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, items.size)
            updateCountCallback?.invoke(items.size)
        }
    }
}
