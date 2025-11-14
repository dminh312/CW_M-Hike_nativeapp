package com.example.m_hiker.activity

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hiker.R
import com.example.m_hiker.adapter.HikeAdapter
import com.example.m_hiker.database.AppDatabase
import com.example.m_hiker.model.Hike
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class HikeListActivity : AppCompatActivity() {

    // Views
    private lateinit var rvHikes: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var btnClearAll: Button
    private lateinit var searchView: SearchView

    // Database & Adapter
    private lateinit var database: AppDatabase
    private lateinit var hikeAdapter: HikeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hike_list)

        database = AppDatabase.getDatabase(this)

        initViews()
        setupRecyclerView()
        setupClickListeners()
        setupSearch()
        loadHikes()
    }

    override fun onResume() {
        super.onResume()
        // Reload data whenever returning to this screen
        // and clear the search query
        searchView.setQuery("", false)
        loadHikes()
    }

    private fun initViews() {
        rvHikes = findViewById(R.id.rvHikes)
        tvEmpty = findViewById(R.id.tvEmpty)
        fabAdd = findViewById(R.id.fabAdd)
        btnClearAll = findViewById(R.id.btnClearAll)
        searchView = findViewById(R.id.searchView)
    }

    private fun setupRecyclerView() {
        hikeAdapter = HikeAdapter(
            onItemClick = { hike ->
                val intent = Intent(this, HikeDetailActivity::class.java)
                intent.putExtra("hikeId", hike.id)
                startActivity(intent)
            },
            onDeleteClick = { hike ->
                showDeleteConfirmDialog(hike)
            }
        )

        rvHikes.apply {
            layoutManager = LinearLayoutManager(this@HikeListActivity)
            adapter = hikeAdapter
        }
    }

    private fun setupClickListeners() {
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddHikeActivity::class.java)
            startActivity(intent)
        }

        btnClearAll.setOnClickListener {
            showClearAllConfirmDialog()
        }
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                performSearch(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                performSearch(newText)
                return true
            }
        })
    }

    private fun performSearch(query: String?) {
        val searchQuery = query?.trim()
        if (!searchQuery.isNullOrEmpty()) {
            searchHikes(searchQuery)
        } else {
            loadHikes()
        }
    }

    private fun searchHikes(query: String) {
        lifecycleScope.launch {
            try {
                val searchQueryWithWildcards = "%${query}%"
                val hikeList = database.hikeDao().searchByName(searchQueryWithWildcards)
                updateHikeList(hikeList)
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun loadHikes() {
        lifecycleScope.launch {
            try {
                val hikeList = database.hikeDao().getAllHikes()
                updateHikeList(hikeList)
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun updateHikeList(hikeList: List<Hike>) {
        hikeAdapter.submitList(hikeList)
        if (hikeList.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rvHikes.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rvHikes.visibility = View.VISIBLE
        }
    }

    private fun showDeleteConfirmDialog(hike: Hike) {
        AlertDialog.Builder(this)
            .setTitle("Delete Hike")
            .setMessage("Are you sure you want to delete \"${hike.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                deleteHike(hike)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteHike(hike: Hike) {
        lifecycleScope.launch {
            try {
                database.hikeDao().delete(hike)
                Toast.makeText(this@HikeListActivity, "Hike deleted", Toast.LENGTH_SHORT).show()
                // Refresh the list based on the current search query
                performSearch(searchView.query.toString())
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun showClearAllConfirmDialog() {
        AlertDialog.Builder(this)
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to delete ALL hikes? This cannot be undone!")
            .setPositiveButton("Delete All") { _, _ ->
                clearAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearAllData() {
        lifecycleScope.launch {
            try {
                database.hikeDao().deleteAll()
                Toast.makeText(this@HikeListActivity, "All data cleared", Toast.LENGTH_SHORT).show()
                loadHikes()
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun showError(e: Exception) {
        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}