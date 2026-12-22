package com.example.nexsora

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var eventTitle: TextView
    private lateinit var eventTime: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val oneHour = 60L * 60L * 1000L

    // Checks the calendar again every hour while the home screen is open
    private val hourlyRefresh = object : Runnable {
        override fun run() {
            refreshCalendar()
            handler.postDelayed(this, oneHour)
        }
    }

    private val permissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            refreshCalendar()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Load the app list in the background so the drawer opens fast
        AppCache.preload(this)

        eventTitle = findViewById(R.id.eventTitle)
        eventTime = findViewById(R.id.eventTime)

        findViewById<ImageView>(R.id.allAppsButton).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Intentionally empty
            }
        })

        if (CalendarReader.hasPermission(this)) {
            refreshCalendar()
        } else {
            permissionRequest.launch(Manifest.permission.READ_CALENDAR)
        }
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(hourlyRefresh)
        handler.post(hourlyRefresh)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(hourlyRefresh)
    }

    private fun refreshCalendar() {
        val next = CalendarReader.nextEvent(this)
        if (next == null) {
            eventTitle.text = "No upcoming events"
            eventTime.text = ""
        } else {
            eventTitle.text = next.title
            eventTime.text = next.time
        }
    }
}