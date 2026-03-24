package com.laddu.paging3example

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Random

class SimpleAnimatedAdapter(val items: MutableList<String>) :
    RecyclerView.Adapter<SimpleAnimatedAdapter.AnimatedViewHolder>() {

    var onItemRemovedListener: ((String) -> Unit)? = null
    var onItemAddedListener: ((String) -> Unit)? = null

    private val random = Random()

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
        // Set random background color
        val color = Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256))
        holder.itemView.setBackgroundColor(color)
        // Set text color to white for better contrast
        holder.textView.setTextColor(Color.WHITE)
        holder.button.setTextColor(Color.WHITE)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun addNewItemAtPosition(position: Int, item: String) {
        items.add(position, item)
        notifyItemInserted(position)
        onItemAddedListener?.invoke(item)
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