package com.laddu.paging3example

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AnimatedAdapter(val items: MutableList<String>) :
    RecyclerView.Adapter<AnimatedAdapter.AnimatedViewHolder>() {

    var onItemRemovedListener: ((String) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnimatedViewHolder {
        return AnimatedViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_view, parent, false)
        )
    }

    override fun onBindViewHolder(holder: AnimatedViewHolder, position: Int) {
        holder.textView.text = items[position]
        holder.button.setOnClickListener {
            removeItemAtPosition(position)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun addNewItemAtPosition(position: Int, item: String) {
        items.add(position, item)
        notifyItemInserted(position)
    }

    fun removeItemAtPosition(position: Int) {
        val removedItem = items[position]
        items.removeAt(position)
        notifyItemRemoved(position)
        onItemRemovedListener?.invoke(removedItem)
    }

    class AnimatedViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView = itemView.findViewById<TextView>(R.id.tv_title)
        val button = itemView.findViewById<Button>(R.id.delete_btn)
    }
}