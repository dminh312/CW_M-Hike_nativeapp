package com.example.m_hiker

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.m_hiker.database.AppDatabase
import com.example.m_hiker.model.Hike
import kotlinx.coroutines.launch

class ItemHikeActivity : AppCompatActivity() {

    private lateinit var tvHikeName: TextView
    private lateinit var tvHikeLocation: TextView
    private lateinit var tvHikeDate: TextView
    private lateinit var btnDeleteHike: Button
    private lateinit var database: AppDatabase
    private var hikeId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.item_hike)

        database = AppDatabase.getDatabase(this)
        hikeId = intent.getLongExtra("hikeId", -1)

        if (hikeId == -1L) {
            Toast.makeText(this, "Invalid Hike ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        loadHikeDetails()
    }

    private fun initViews() {
        tvHikeName = findViewById(R.id.tvHikeName)
        tvHikeLocation = findViewById(R.id.tvHikeLocation)
        tvHikeDate = findViewById(R.id.tvHikeDate)
        btnDeleteHike = findViewById(R.id.btnDeleteHike)

        btnDeleteHike.setOnClickListener {
            // We'll add delete functionality later
        }
    }

    private fun loadHikeDetails() {
        lifecycleScope.launch {
            val hike = database.hikeDao().getHikeById(hikeId)
            if (hike != null) {
                displayHikeDetails(hike)
            } else {
                Toast.makeText(this@ItemHikeActivity, "Hike not found", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun displayHikeDetails(hike: Hike) {
        tvHikeName.text = hike.name
        tvHikeLocation.text = hike.location
        tvHikeDate.text = hike.date
    }
}