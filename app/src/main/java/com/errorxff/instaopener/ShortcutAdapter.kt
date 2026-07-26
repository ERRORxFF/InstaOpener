package com.errorxff.instaopener

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ShortcutAdapter(
    private val items: MutableList<ShortcutModel>,
    private val onClick: (ShortcutModel) -> Unit,
    private val onLongClick: (ShortcutModel, Int) -> Unit
) : RecyclerView.Adapter<ShortcutAdapter.ShortcutViewHolder>() {

    class ShortcutViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        val nameView: TextView = itemView.findViewById(R.id.tvShortcutName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShortcutViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shortcut, parent, false)
        return ShortcutViewHolder(view)
    }

    override fun onBindViewHolder(holder: ShortcutViewHolder, position: Int) {
        val item = items[position]
        holder.nameView.text = item.name
        holder.itemView.setOnClickListener { onClick(item) }
        holder.itemView.setOnLongClickListener {
            onLongClick(item, holder.adapterPosition)
            true
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<ShortcutModel>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
