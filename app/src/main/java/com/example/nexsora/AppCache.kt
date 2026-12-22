package com.example.nexsora

import android.content.Context
import android.content.Intent

// Keeps the app list in memory so the drawer opens instantly
object AppCache {

    @Volatile
    private var apps: List<AppInfo> = emptyList()

    @Volatile
    private var loaded = false

    // Loads the list on a background thread while the home screen is showing
    fun preload(context: Context) {
        if (loaded) return
        val appContext = context.applicationContext
        Thread {
            apps = loadApps(appContext)
            loaded = true
        }.start()
    }

    // Returns the cached list, loading it now only if preload hasn't finished
    fun getApps(context: Context): List<AppInfo> {
        if (!loaded) {
            apps = loadApps(context.applicationContext)
            loaded = true
        }
        return apps
    }

    private fun loadApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        return pm.queryIntentActivities(mainIntent, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .map {
                AppInfo(
                    label = it.loadLabel(pm).toString(),
                    packageName = it.activityInfo.packageName,
                    activityName = it.activityInfo.name,
                    icon = it.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase() }
    }
}