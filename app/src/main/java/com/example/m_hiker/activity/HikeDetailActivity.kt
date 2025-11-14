package com.example.m_hiker.activity

import android.app.AlertDialog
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

class HikeDetailActivity : AppCompatActivity() {

    // Views
    private lateinit var tvDetailName: TextView
    private lateinit var tvDetailLocation: TextView
    private lateinit var tvDetailDate: TextView
    private lateinit var tvDetailParking: TextView
    private lateinit var tvDetailLength: TextView
    private lateinit var tvDetailDifficulty: TextView
    private lateinit var tvDetailDescription: TextView
    private lateinit var btnEdit: Button
    private lateinit var btnDelete: Button
    private lateinit var btnManageObservations: Button

    // Database
    private lateinit var database: AppDatabase
    private var currentHike: Hike? = null
    private var hikeId: Long = -1

    companion object {
        private const val HIKE_ID_KEY = "hikeId"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hike_detail)

        database = AppDatabase.getDatabase(this)

        // Restore hikeId from saved state, otherwise get from intent
        hikeId = savedInstanceState?.getLong(HIKE_ID_KEY) ?: intent.getLongExtra(HIKE_ID_KEY, -1)

        if (hikeId == -1L) {
            Toast.makeText(this, "Error: Invalid hike ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        // Load (or reload) details every time the screen is shown
        loadHikeDetails()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Save the hikeId to handle activity recreation
        outState.putLong(HIKE_ID_KEY, hikeId)
    }

    private fun initViews() {
        tvDetailName = findViewById(R.id.tvDetailName)
        tvDetailLocation = findViewById(R.id.tvDetailLocation)
        tvDetailDate = findViewById(R.id.tvDetailDate)
        tvDetailParking = findViewById(R.id.tvDetailParking)
        tvDetailLength = findViewById(R.id.tvDetailLength)
        tvDetailDifficulty = findViewById(R.id.tvDetailDifficulty)
        tvDetailDescription = findViewById(R.id.tvDetailDescription)
        btnEdit = findViewById(R.id.btnEdit)
        btnDelete = findViewById(R.id.btnDelete)
        btnManageObservations = findViewById(R.id.btnManageObservations)
    }

    private fun setupClickListeners() {
        // Nút Edit - chỉnh sửa hike
        btnEdit.setOnClickListener {
            val intent = Intent(this, AddHikeActivity::class.java)
            // Pass the ID of the hike to be edited
            intent.putExtra(HIKE_ID_KEY, hikeId)
            startActivity(intent)
        }

        // Nút Delete - xóa hike (Feature b - Delete)
        btnDelete.setOnClickListener {
            showDeleteConfirmDialog()
        }

        // Nút Manage Observations - quản lý quan sát (Feature c)
        btnManageObservations.setOnClickListener {
            val intent = Intent(this, ObservationActivity::class.java)
            intent.putExtra(HIKE_ID_KEY, hikeId)
            intent.putExtra("hikeName", currentHike?.name)
            startActivity(intent)
        }
    }

    /**
     * Load chi tiết hike từ database
     */
    private fun loadHikeDetails() {
        lifecycleScope.launch {
            try {
                currentHike = database.hikeDao().getHikeById(hikeId)

                if (currentHike != null) {
                    displayHikeDetails(currentHike!!)
                } else {
                    Toast.makeText(
                        this@HikeDetailActivity,
                        "Hike not found",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@HikeDetailActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }

    /**
     * Hiển thị chi tiết hike
     */
    private fun displayHikeDetails(hike: Hike) {
        tvDetailName.text = hike.name
        tvDetailLocation.text = "Location: ${hike.location}"
        tvDetailDate.text = "Date: ${hike.date}"
        tvDetailParking.text = "Parking: ${if (hike.parkingAvailable) "Available" else "Not Available"}"
        tvDetailLength.text = "Length: ${hike.length} km"
        tvDetailDifficulty.text = "Difficulty: ${hike.difficulty}"

        if (!hike.description.isNullOrEmpty()) {
            tvDetailDescription.text = "Description: ${hike.description}"
        } else {
            tvDetailDescription.text = "Description: (No description)"
        }
    }

    /**
     * Xóa hike (Feature b - Delete)
     */
    private fun showDeleteConfirmDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete Hike")
            .setMessage("Are you sure you want to delete \"${currentHike?.name}\"? All observations will also be deleted.")
            .setPositiveButton("Delete") { _, _ ->
                deleteHike()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteHike() {
        lifecycleScope.launch {
            try {
                currentHike?.let {
                    database.hikeDao().delete(it)
                    Toast.makeText(
                        this@HikeDetailActivity,
                        "Hike deleted",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish() // Quay về màn hình trước
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@HikeDetailActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}