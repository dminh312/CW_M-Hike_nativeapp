package com.example.m_hiker

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.m_hiker.database.AppDatabase
import com.example.m_hiker.model.Observation
import kotlinx.coroutines.launch

class ItemObservationActivity : AppCompatActivity() {

    private lateinit var tvObservationText: TextView
    private lateinit var tvObservationTime: TextView
    private lateinit var tvObservationComment: TextView
    private lateinit var btnEditObservation: Button
    private lateinit var btnDeleteObservation: Button
    private lateinit var database: AppDatabase
    private var observationId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.item_observation)

        database = AppDatabase.getDatabase(this)
        observationId = intent.getLongExtra("observationId", -1)

        if (observationId == -1L) {
            Toast.makeText(this, "Invalid Observation ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        loadObservationDetails()
    }

    private fun initViews() {
        tvObservationText = findViewById(R.id.tvObservationText)
        tvObservationTime = findViewById(R.id.tvObservationTime)
        tvObservationComment = findViewById(R.id.tvObservationComment)
        btnEditObservation = findViewById(R.id.btnEditObservation)
        btnDeleteObservation = findViewById(R.id.btnDeleteObservation)

        btnEditObservation.setOnClickListener {
            // Add edit functionality later
        }

        btnDeleteObservation.setOnClickListener {
            // Add delete functionality later
        }
    }

    private fun loadObservationDetails() {
        lifecycleScope.launch {
            val observation = database.observationDao().getObservationById(observationId)
            if (observation != null) {
                displayObservationDetails(observation)
            } else {
                Toast.makeText(this@ItemObservationActivity, "Observation not found", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun displayObservationDetails(observation: Observation) {
        tvObservationText.text = observation.text
        tvObservationTime.text = observation.time
        tvObservationComment.text = observation.comment
    }
}