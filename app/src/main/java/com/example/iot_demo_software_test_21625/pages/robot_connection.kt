package com.example.iot_demo_software_test_21625.pages

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.iot_demo_software_test_21625.BluetoothConnectionManager
import com.example.iot_demo_software_test_21625.R
import com.example.iot_demo_software_test_21625.navigation_bar
import java.io.IOException
import java.util.*

class robot_connection : AppCompatActivity() {
    private val REQUEST_CODE = 101
    private lateinit var bluetoothAdapter: BluetoothAdapter
    private val knownDeviceAddress = "00:23:09:01:87:51"
    private var bluetoothSocket: BluetoothSocket? = null

    private lateinit var buttonProgressBar: ProgressBar
    private lateinit var connectBtn: Button
    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar

    private var shouldStartConnectionOnResume = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_robot_connection)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        buttonProgressBar = findViewById(R.id.buttonProgressBar)
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        buttonProgressBar.visibility = ProgressBar.GONE
        connectBtn = findViewById(R.id.connectBtn)
        statusText = findViewById(R.id.searchingText)
        progressBar = findViewById(R.id.progressBar)

        progressBar.visibility = ProgressBar.INVISIBLE
        statusText.text = ""

        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val userName = prefs.getString("name", "User")

        val greetingText = findViewById<TextView>(R.id.greeting)
        greetingText.text = "Hey, $userName!"

        connectBtn.setOnClickListener {
            if (!hasBluetoothPermissions()) {
                requestBluetoothPermissions()
                shouldStartConnectionOnResume = true
                return@setOnClickListener
            }

            if (!isBluetoothEnabled()) {
                showBluetoothDisabledDialog()
                shouldStartConnectionOnResume = true
            } else {
                startConnectionSequence()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (shouldStartConnectionOnResume && hasBluetoothPermissions() && isBluetoothEnabled()) {
            shouldStartConnectionOnResume = false
            startConnectionSequence()
        }

    }


    private fun startConnectionSequence() {
        progressBar.visibility = ProgressBar.VISIBLE
        buttonProgressBar.visibility = ProgressBar.VISIBLE
        connectBtn.isEnabled = false
        connectBtn.text = ""

        statusText.setTextColor(Color.DKGRAY)
        statusText.text = "Searching for your robot..."

        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed({ statusText.text = "Pairing your robot..." }, 2000)
        handler.postDelayed({ connectToKnownDevice() }, 4000)
    }

    private fun hasBluetoothPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun requestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN
                ),
                REQUEST_CODE
            )
        }
    }

    private fun openBluetoothSettings() {
        startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    private fun showBluetoothDisabledDialog() {
        startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        shouldStartConnectionOnResume = true
    }

    private fun isBluetoothEnabled(): Boolean {
        val manager = getSystemService(android.bluetooth.BluetoothManager::class.java)
        return manager?.adapter?.isEnabled == true
    }

    private fun connectToKnownDevice() {
        val device: BluetoothDevice? = bluetoothAdapter.getRemoteDevice(knownDeviceAddress)

        if (device == null) {
            updateStatus("Device not found...", Color.RED,false)
            return
        }

        val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        try {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                updateStatus("Permission Denied...", Color.RED,false)
                return
            }

            bluetoothSocket = device.createRfcommSocketToServiceRecord(uuid)
            bluetoothAdapter.cancelDiscovery()
            bluetoothSocket?.connect()

            updateStatus("Successfully Connected...", Color.parseColor("#4CAF50"),true)

            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, navigation_bar::class.java))
                finish()
            }, 1000)

        } catch (e: IOException) {
            e.printStackTrace()
            updateStatus("Connection error. Make sure your Bluetooth is on and try again.", Color.RED,false)
            try {
                bluetoothSocket?.close()
            } catch (closeException: IOException) {
                closeException.printStackTrace()
            }
        }
    }

    private fun updateStatus(message: String, color: Int,connected:Boolean) {
        statusText.text = message
        statusText.setTextColor(color)
        progressBar.visibility = ProgressBar.INVISIBLE
        buttonProgressBar.visibility = ProgressBar.GONE
        connectBtn.isEnabled = true
        connectBtn.text = "Connect"

        BluetoothConnectionManager.isConnected = connected
        BluetoothConnectionManager.connectedDevice = if (connected) BluetoothConnectionManager.connectedDevice else null
    }

    private val bluetoothStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                if (state == BluetoothAdapter.STATE_OFF || state == BluetoothAdapter.STATE_TURNING_OFF) {
                    updateStatus("Bluetooth Off", Color.RED, false)
                   /* Toast.makeText(this@MainActivity, "Bluetooth turned off", Toast.LENGTH_SHORT).show()*/
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(bluetoothStateReceiver, IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED))
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(bluetoothStateReceiver)
    }


}
