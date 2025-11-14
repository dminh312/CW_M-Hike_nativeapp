package com.example.m_hiker.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.m_hiker.R
import com.example.m_hiker.database.AppDatabase
import com.example.m_hiker.model.Hike
import kotlinx.coroutines.launch

class ConfirmHikeActivity : AppCompatActivity() {

    // Views
    private lateinit var tvConfirmName: TextView
    private lateinit var tvConfirmLocation: TextView
    private lateinit var tvConfirmDate: TextView
    private lateinit var tvConfirmParking: TextView
    private lateinit var tvConfirmLength: TextView
    private lateinit var tvConfirmDifficulty: TextView
    private lateinit var tvConfirmDescription: TextView
    private lateinit var btnBack: Button
    private lateinit var btnSave: Button

    // Database
    private lateinit var database: AppDatabase

    // Data from AddHikeActivity
    private var hikeId: Long = -1
    private lateinit var hikeName: String
    private lateinit var location: String
    private lateinit var date: String
    private var parkingAvailable: Boolean = false
    private var length: Double = 0.0
    private lateinit var difficulty: String
    private var description: String? = null
    private var equipment: String? = null
    private var duration: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm_hike)

        database = AppDatabase.getDatabase(this)

        initViews()
        getDataFromIntent()
        displayData()
        setupClickListeners()
    }

    private fun initViews() {
        tvConfirmName = findViewById(R.id.tvConfirmName)
        tvConfirmLocation = findViewById(R.id.tvConfirmLocation)
        tvConfirmDate = findViewById(R.id.tvConfirmDate)
        tvConfirmParking = findViewById(R.id.tvConfirmParking)
        tvConfirmLength = findViewById(R.id.tvConfirmLength)
        tvConfirmDifficulty = findViewById(R.id.tvConfirmDifficulty)
        tvConfirmDescription = findViewById(R.id.tvConfirmDescription)
        btnBack = findViewById(R.id.btnBack)
        btnSave = findViewById(R.id.btnSave)
    }

    private fun getDataFromIntent() {
        hikeId = intent.getLongExtra("hikeId", -1)
        hikeName = intent.getStringExtra("name") ?: ""
        location = intent.getStringExtra("location") ?: ""
        date = intent.getStringExtra("date") ?: ""
        parkingAvailable = intent.getBooleanExtra("parking", false)
        length = intent.getDoubleExtra("length", 0.0)
        difficulty = intent.getStringExtra("difficulty") ?: "Medium"
        description = intent.getStringExtra("description")
        equipment = intent.getStringExtra("equipment")
        duration = intent.getStringExtra("duration")
    }

    private fun displayData() {
        tvConfirmName.text = "Name: $hikeName"
        tvConfirmLocation.text = "Location: $location"
        tvConfirmDate.text = "Date: $date"
        tvConfirmParking.text = "Parking: ${if (parkingAvailable) "Available" else "Not Available"}"
        tvConfirmLength.text = if (length > 0) "Length: $length km" else "Length: (Not provided)"
        tvConfirmDifficulty.text = "Difficulty: $difficulty"

        if (!description.isNullOrEmpty()) {
            tvConfirmDescription.text = "Description: $description"
        } else {
            tvConfirmDescription.text = "Description: (No description)"
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnSave.setOnClickListener {
            saveHikeToDatabase()
        }
    }

    private fun saveHikeToDatabase() {
        val isEditMode = hikeId != -1L

        val hike = Hike(
            id = if (isEditMode) hikeId else 0,
            name = hikeName,
            location = location,
            date = date,
            parkingAvailable = parkingAvailable,
            length = length,
            difficulty = difficulty,
            description = description,
            equipmentNeeded = equipment,
            estimatedDuration = duration
        )

        lifecycleScope.launch {
            try {
                if (isEditMode) {
                    database.hikeDao().update(hike)
                } else {
                    database.hikeDao().insert(hike)
                }

                val message = if (isEditMode) "Hike updated successfully!" else "Hike saved successfully!"
                Toast.makeText(this@ConfirmHikeActivity, message, Toast.LENGTH_LONG).show()

                // Finish this and the previous activity (AddHikeActivity)
                finishAffinity()
                // Go back to the main list
                val intent = Intent(this@ConfirmHikeActivity, HikeListActivity::class.java)
                startActivity(intent)

            } catch (e: Exception) {
                Toast.makeText(this@ConfirmHikeActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}