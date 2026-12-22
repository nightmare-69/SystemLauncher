package com.example.nexsora

import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Locale

// Reads the next upcoming calendar event, or null if there is none
data class NextEvent(val title: String, val time: String)

object CalendarReader {

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CALENDAR) ==
                PackageManager.PERMISSION_GRANTED

    fun nextEvent(context: Context): NextEvent? {
        if (!hasPermission(context)) return null

        val now = System.currentTimeMillis()
        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN
        )
        val cursor = context.contentResolver.query(
            CalendarContract.Instances.CONTENT_URI.buildUpon()
                .appendPath(now.toString())
                .appendPath((now + 7L * 24 * 60 * 60 * 1000).toString())
                .build(),
            projection,
            null,
            null,
            "${CalendarContract.Instances.BEGIN} ASC"
        ) ?: return null

        cursor.use {
            if (it.moveToFirst()) {
                val title = it.getString(0) ?: "Untitled event"
                val begin = it.getLong(1)
                val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(begin)
                return NextEvent(title, time)
            }
        }
        return null
    }
}