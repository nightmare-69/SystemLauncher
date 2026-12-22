package com.example.nexsora

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Turns full-colour app icons into black and white to match the theme
fun greyscaleFilter(): ColorMatrixColorFilter =
    ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })

// A row in the grid is either a section header ("A-F") or an app
sealed class ListItem {
    data class Header(val title: String) : ListItem()
    data class App(val info: AppInfo) : ListItem()
}

class AppAdapter(
    private val items: List<ListItem>,
    private val onClick: (AppInfo) -> Unit,
    private val onLongClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_APP = 1
    }

    class AppViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.appIcon)
        val label: TextView = view.findViewById(R.id.appLabel)
    }

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.sectionTitle)
    }

    override fun getItemViewType(position: Int): Int =
        when (items[position]) {
            is ListItem.Header -> TYPE_HEADER
            is ListItem.App -> TYPE_APP
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(inflater.inflate(R.layout.item_header, parent, false))
        } else {
            AppViewHolder(inflater.inflate(R.layout.item_app, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ListItem.Header -> {
                (holder as HeaderViewHolder).title.text = item.title
            }
            is ListItem.App -> {
                val vh = holder as AppViewHolder
                vh.icon.setImageDrawable(item.info.icon)
                vh.icon.colorFilter = greyscaleFilter()
                vh.label.text = item.info.label
                vh.itemView.setOnClickListener { onClick(item.info) }
                vh.itemView.setOnLongClickListener {
                    onLongClick(item.info)
                    true
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size
}