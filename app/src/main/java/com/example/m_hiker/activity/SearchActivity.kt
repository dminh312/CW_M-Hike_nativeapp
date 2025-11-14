package com.example.m_hiker.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hiker.R
import com.example.m_hiker.adapter.HikeAdapter
import com.example.m_hiker.database.AppDatabase
import com.example.m_hiker.model.Hike
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity() {

    // Views - Basic Search
    private lateinit var etSearchName: EditText
    private lateinit var btnBasicSearch: Button

    // Views - Advanced Search
    private lateinit var etAdvName: EditText
    private lateinit var etAdvLocation: EditText
    private lateinit var etAdvLength: EditText
    private lateinit var etAdvDate: EditText
    private lateinit var btnAdvancedSearch: Button

    // RecyclerView
    private lateinit var rvSearchResults: RecyclerView

    // Database & Adapter
    private lateinit var database: AppDatabase
    private lateinit var hikeAdapter: HikeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        database = AppDatabase.getDatabase(this)

        initViews()
        setupRecyclerView()
        setupClickListeners()
    }

    private fun initViews() {
        // Basic Search
        etSearchName = findViewById(R.id.etSearchName)
        btnBasicSearch = findViewById(R.id.btnBasicSearch)

        // Advanced Search
        etAdvName = findViewById(R.id.etAdvName)
        etAdvLocation = findViewById(R.id.etAdvLocation)
        etAdvLength = findViewById(R.id.etAdvLength)
        etAdvDate = findViewById(R.id.etAdvDate)
        btnAdvancedSearch = findViewById(R.id.btnAdvancedSearch)

        // Results
        rvSearchResults = findViewById(R.id.rvSearchResults)
    }

    private fun setupRecyclerView() {
        hikeAdapter = HikeAdapter(
            onItemClick = { hike ->
                // Click vào kết quả -> mở chi tiết
                val intent = Intent(this, HikeDetailActivity::class.java)
                intent.putExtra("hikeId", hike.id)
                startActivity(intent)
            },
            onDeleteClick = { hike ->
                // Không cho delete từ màn hình search
                Toast.makeText(
                    this,
                    "Please go to hike details to delete",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        rvSearchResults.apply {
            layoutManager = LinearLayoutManager(this@SearchActivity)
            adapter = hikeAdapter
        }
    }

    private fun setupClickListeners() {
        // Basic Search Button
        btnBasicSearch.setOnClickListener {
            performBasicSearch()
        }

        // Advanced Search Button
        btnAdvancedSearch.setOnClickListener {
            performAdvancedSearch()
        }
    }

    /**
     * FEATURE D - Basic Search (tìm theo tên)
     */
    private fun performBasicSearch() {
        val searchQuery = etSearchName.text.toString().trim()

        if (searchQuery.isEmpty()) {
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val searchResults = database.hikeDao().searchByName(searchQuery)
                hikeAdapter.submitList(searchResults)

                if (searchResults.isEmpty()) {
                    Toast.makeText(
                        this@SearchActivity,
                        "No results found for \"$searchQuery\"",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@SearchActivity,
                        "Found ${searchResults.size} result(s)",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                // Scroll to results
                rvSearchResults.visibility = View.VISIBLE
            } catch (e: Exception) {
                Toast.makeText(
                    this@SearchActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * FEATURE D - Advanced Search (tìm theo nhiều tiêu chí)
     */
    private fun performAdvancedSearch() {
        val name = etAdvName.text.toString().trim().ifEmpty { null }
        val location = etAdvLocation.text.toString().trim().ifEmpty { null }
        val lengthStr = etAdvLength.text.toString().trim()
        val date = etAdvDate.text.toString().trim().ifEmpty { null }

        // Kiểm tra ít nhất 1 trường được điền
        if (name == null && location == null && lengthStr.isEmpty() && date == null) {
            Toast.makeText(
                this,
                "Please enter at least one search criteria",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Convert length string to Double (nếu có)
        val length: Double? = try {
            if (lengthStr.isNotEmpty()) lengthStr.toDouble() else null
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Invalid length value", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val searchResults = database.hikeDao().advancedSearch(
                    name = name,
                    location = location,
                    length = length,
                    date = date
                )

                hikeAdapter.submitList(searchResults)

                if (searchResults.isEmpty()) {
                    Toast.makeText(
                        this@SearchActivity,
                        "No results found",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@SearchActivity,
                        "Found ${searchResults.size} result(s)",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                // Scroll to results
                rvSearchResults.visibility = View.VISIBLE
            } catch (e: Exception) {
                Toast.makeText(
                    this@SearchActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}