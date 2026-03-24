package com.laddu.paging3example

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {
    private var nextItemNumber = 101
    private lateinit var adapter: SimpleAnimatedAdapter
    private val originalItems = mutableListOf<String>()
    private val allItems = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val recyclerView = findViewById<RecyclerView>(R.id.recycler_view)
        val items = mutableListOf<String>()
        for (i in 1..100) {
            items.add("Item $i")
        }
        originalItems.addAll(items)
        allItems.addAll(items)
        adapter = SimpleAnimatedAdapter(items)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Add border decoration
        recyclerView.addItemDecoration(BorderItemDecoration())

        // Set up swipe to delete
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.Callback() {
            override fun getMovementFlags(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Int {
                return makeMovementFlags(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT)
            }

            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                adapter.removeItemAtPosition(position)
            }
        })
        itemTouchHelper.attachToRecyclerView(recyclerView)

        adapter.onItemRemovedListener = { removedItem ->
            allItems.remove(removedItem)
            val number = removedItem.substringAfter("Item ").toIntOrNull()
            if (number != null && number == nextItemNumber - 1) {
                nextItemNumber--
            }
        }

        adapter.onItemAddedListener = { addedItem ->
            allItems.add(addedItem)
        }

        val fab = findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener {
            adapter.addNewItemAtPosition(adapter.itemCount, "Item $nextItemNumber")
            nextItemNumber++
        }

    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as SearchView
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterItems(newText ?: "")
                return true
            }
        })
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_sort_asc -> {
                allItems.sortBy { it.substringAfter("Item ").toIntOrNull() ?: 0 }
                filterItems("")
                return true
            }
            R.id.action_sort_desc -> {
                allItems.sortByDescending { it.substringAfter("Item ").toIntOrNull() ?: 0 }
                filterItems("")
                return true
            }
            R.id.action_clear_all -> {
                allItems.clear()
                allItems.addAll(originalItems)
                nextItemNumber = 101
                filterItems("")
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun filterItems(query: String) {
        val filtered = if (query.isEmpty()) allItems else allItems.filter { it.contains(query, ignoreCase = true) }
        adapter.items.clear()
        adapter.items.addAll(filtered)
        adapter.notifyDataSetChanged()
    }
}