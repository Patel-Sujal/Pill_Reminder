package com.example.iot_demo_software_test_21625

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.example.iot_demo_software_test_21625.pages.CameraAccessActivity
import com.example.iot_demo_software_test_21625.pages.robot_connection

class robot_screen : Fragment() {

    private lateinit var connectionStatusText: TextView
    private lateinit var reconnectButton:Button


    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                if (state == BluetoothAdapter.STATE_OFF || state == BluetoothAdapter.STATE_TURNING_OFF) {
                    BluetoothConnectionManager.isConnected = false
                    BluetoothConnectionManager.connectedDevice = null
                    updateStatusUI()
                } else if (state == BluetoothAdapter.STATE_ON) {
                    updateStatusUI()
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_robot_screen, container, false)
        reconnectButton = rootView.findViewById(R.id.reconnect_btn)
        connectionStatusText = rootView.findViewById(R.id.statusConnectivity)
        updateStatusUI()
        return rootView

    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        requireContext().registerReceiver(bluetoothReceiver, filter)
    }

    override fun onStop() {
        super.onStop()
        requireContext().unregisterReceiver(bluetoothReceiver)
    }

    private fun updateStatusUI() {
        val connected = BluetoothConnectionManager.isConnected

        val name = if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        } else {
            BluetoothConnectionManager.connectedDevice?.name ?: "No Device"
        }

        connectionStatusText.text = if (connected) {
            "Connected"
        } else {
            "Disconnected"
        }

        connectionStatusText.setTextColor(
            if (connected) Color.parseColor("#4CAF50") else Color.parseColor("#6FFF0000")
        )

        if (!connected) {
            reconnectButton.visibility = View.VISIBLE
            reconnectButton.text = "Reconnect"
            reconnectButton.setOnClickListener {
                val intent = Intent(requireContext(), robot_connection::class.java)
                startActivity(intent)
            }
        } else {
            reconnectButton.visibility = View.GONE
            reconnectButton.setOnClickListener(null)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateStatusUI()

        val robotcontrol=view.findViewById<Button>(R.id.robotcontroller)

        robotcontrol.setOnClickListener{
            val intent=Intent(requireContext(),CameraAccessActivity::class.java)
            startActivity(intent)
        }
    }
}
