package com.example.m_hiker.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.m_hiker.R

class MainActivity : AppCompatActivity() {

    private lateinit var btnAddHike: Button
    private lateinit var btnViewHikes: Button
    private lateinit var btnSearch: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        btnAddHike = findViewById(R.id.btnAddHike)
        btnViewHikes = findViewById(R.id.btnViewHikes)
        btnSearch = findViewById(R.id.btnSearch)
    }

    private fun setupClickListeners() {
        // Nút "Add New Hike"
        btnAddHike.setOnClickListener {
            val intent = Intent(this, AddHikeActivity::class.java)
            startActivity(intent)
        }

        // Nút "View All Hikes"
        btnViewHikes.setOnClickListener {
            val intent = Intent(this, HikeListActivity::class.java)
            startActivity(intent)
        }

        // Nút "Search Hikes"
        btnSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }
    }
}