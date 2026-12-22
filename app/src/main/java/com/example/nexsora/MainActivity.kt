package com.example.nexsora

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var grid: GridLayoutManager
    private lateinit var appList: RecyclerView
    private lateinit var pinnedRow: LinearLayout
    private lateinit var searchBox: EditText
    private var allApps: List<AppInfo> = emptyList()
    private var filterQuery: String = ""

    private val maxPinned = 4
    private val prefsName = "nexsora_prefs"
    private val prefsKey = "pinned_packages"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        appList = findViewById(R.id.appList)
        pinnedRow = findViewById(R.id.pinnedRow)
        searchBox = findViewById(R.id.searchBox)

        grid = GridLayoutManager(this, 4)
        appList.layoutManager = grid
        appList.isNestedScrollingEnabled = true

        allApps = loadInstalledApps()

        // Re-filter the list every time the user types
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterQuery = s?.toString()?.trim()?.lowercase() ?: ""
                buildDrawer()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        buildDrawer()
        buildPinnedRow()
    }

    // Builds the grouped list, showing only apps that match the search text
    private fun buildDrawer() {
        val shown = if (filterQuery.isEmpty()) {
            allApps
        } else {
            allApps.filter { it.label.lowercase().contains(filterQuery) }
        }
        val items = buildGroupedItems(shown)

        grid.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int =
                if (items[position] is ListItem.Header) 4 else 1
        }

        appList.adapter = AppAdapter(
            items,
            { app -> openApp(app) },
            { app -> togglePin(app) }
        )
    }

    // Long-press handler: pin or unpin an app
    private fun togglePin(app: AppInfo) {
        val pinned = getPinnedPackages().toMutableList()

        if (pinned.contains(app.packageName)) {
            pinned.remove(app.packageName)
            Toast.makeText(this, "Unpinned ${app.label}", Toast.LENGTH_SHORT).show()
        } else {
            if (pinned.size >= maxPinned) {
                Toast.makeText(this, "You can pin up to $maxPinned apps", Toast.LENGTH_SHORT).show()
                return
            }
            pinned.add(app.packageName)
            Toast.makeText(this, "Pinned ${app.label}", Toast.LENGTH_SHORT).show()
        }

        savePinnedPackages(pinned)
        buildPinnedRow()
    }

    // Shows the pinned row with only the apps the user chose
    private fun buildPinnedRow() {
        pinnedRow.removeAllViews()

        val pinnedApps = getPinnedPackages().mapNotNull { pkg ->
            allApps.firstOrNull { it.packageName == pkg }
        }

        if (pinnedApps.isEmpty()) {
            pinnedRow.visibility = View.GONE
            return
        }
        pinnedRow.visibility = View.VISIBLE

        for (app in pinnedApps) {
            val tile = LayoutInflater.from(this)
                .inflate(R.layout.item_pinned, pinnedRow, false)
            val icon = tile.findViewById<ImageView>(R.id.pinnedIcon)
            icon.setImageDrawable(app.icon)
            icon.colorFilter = greyscaleFilter()
            tile.findViewById<TextView>(R.id.pinnedLabel).text = app.label
            tile.setOnClickListener { openApp(app) }
            tile.setOnLongClickListener {
                togglePin(app)
                true
            }
            pinnedRow.addView(tile)
        }
    }

    // Saved pinned packages, in the order they were pinned
    private fun getPinnedPackages(): List<String> {
        val raw = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .getString(prefsKey, "") ?: ""
        return if (raw.isEmpty()) emptyList() else raw.split(",")
    }

    private fun savePinnedPackages(list: List<String>) {
        getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(prefsKey, list.joinToString(","))
            .apply()
    }

    private fun loadInstalledApps(): List<AppInfo> {
        val pm = packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        return pm.queryIntentActivities(mainIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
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

    private fun buildGroupedItems(apps: List<AppInfo>): List<ListItem> {
        val items = mutableListOf<ListItem>()
        val groups = listOf("A-F", "G-M", "N-P", "S-Y")

        for (group in groups) {
            val inGroup = apps.filter { app ->
                val first = app.label.firstOrNull()?.uppercaseChar() ?: '#'
                groupFor(first) == group
            }
            if (inGroup.isNotEmpty()) {
                items.add(ListItem.Header(group))
                inGroup.forEach { items.add(ListItem.App(it)) }
            }
        }
        return items
    }

    private fun groupFor(letter: Char): String = when (letter) {
        in 'A'..'F' -> "A-F"
        in 'G'..'M' -> "G-M"
        in 'N'..'P' -> "N-P"
        else -> "S-Y"
    }

    private fun openApp(app: AppInfo) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setClassName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }
}