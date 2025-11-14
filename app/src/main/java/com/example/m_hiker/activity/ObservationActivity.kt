package com.example.m_hiker.activity

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hiker.R
import com.example.m_hiker.adapter.ObservationAdapter
import com.example.m_hiker.database.AppDatabase
import com.example.m_hiker.model.Observation
import com.example.m_hiker.util.DateHelper
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class ObservationActivity : AppCompatActivity() {

    // Views
    private lateinit var etObservation: TextInputEditText
    private lateinit var etTime: TextInputEditText
    private lateinit var etComment: TextInputEditText
    private lateinit var btnAddObservation: Button
    private lateinit var rvObservations: RecyclerView

    // Database & Adapter
    private lateinit var database: AppDatabase
    private lateinit var observationAdapter: ObservationAdapter
    private var observationList = listOf<Observation>()

    private var hikeId: Long = -1
    private var hikeName: String = ""

    // Biến để lưu observation đang edit (null nếu đang add mới)
    private var editingObservation: Observation? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_observation)

        database = AppDatabase.getDatabase(this)

        // Lấy hikeId từ Intent
        hikeId = intent.getLongExtra("hikeId", -1)
        hikeName = intent.getStringExtra("hikeName") ?: "Unknown Hike"

        if (hikeId == -1L) {
            Toast.makeText(this, "Error: Invalid hike ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Set title
        title = "Observations for $hikeName"

        initViews()
        setupRecyclerView() // Phải setup recycler view trước
        loadObservations()    // Rồi mới load data
        setupClickListeners()

        // Tự động điền thời gian hiện tại
        etTime.setText(DateHelper.getCurrentDateTime())
    }

    private fun initViews() {
        etObservation = findViewById(R.id.etObservation)
        etTime = findViewById(R.id.etTime)
        etComment = findViewById(R.id.etComment)
        btnAddObservation = findViewById(R.id.btnAddObservation)
        rvObservations = findViewById(R.id.rvObservations)
    }

    private fun setupRecyclerView() {
        observationAdapter = ObservationAdapter(
            observations = observationList,
            onEditClick = { observation ->
                // Click Edit -> load data vào form
                loadObservationToForm(observation)
            },
            onDeleteClick = { observation ->
                // Click Delete -> confirm rồi xóa
                showDeleteConfirmDialog(observation)
            }
        )

        rvObservations.apply {
            layoutManager = LinearLayoutManager(this@ObservationActivity)
            adapter = observationAdapter
        }
    }

    private fun setupClickListeners() {
        btnAddObservation.setOnClickListener {
            if (editingObservation == null) {
                // Đang ở chế độ Add
                addObservation()
            } else {
                // Đang ở chế độ Edit
                updateObservation()
            }
        }
    }

    /**
     * Load tất cả observations của hike này (Feature c - View)
     */
    private fun loadObservations() {
        lifecycleScope.launch {
            try {
                val newObservations = database.observationDao().getObservationsForHike(hikeId)
                observationAdapter.updateObservations(newObservations)

                if (newObservations.isEmpty()) {
                    Toast.makeText(
                        this@ObservationActivity,
                        "No observations yet. Add your first one!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@ObservationActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Thêm observation mới (Feature c - Add)
     */
    private fun addObservation() {
        val observationText = etObservation.text.toString().trim()
        val time = etTime.text.toString().trim()
        val comment = etComment.text.toString().trim()

        // Validate
        if (observationText.isEmpty()) {
            etObservation.error = "Observation is required"
            return
        }

        if (time.isEmpty()) {
            etTime.error = "Time is required"
            return
        }

        // Tạo object Observation
        val newObservation = Observation(
            hikeId = hikeId,
            text = observationText,
            time = time,
            comment = comment
        )

        // Lưu vào database
        lifecycleScope.launch {
            try {
                database.observationDao().insert(newObservation)
                Toast.makeText(
                    this@ObservationActivity,
                    "Observation added",
                    Toast.LENGTH_SHORT
                ).show()

                clearForm()
                loadObservations() // Reload danh sách
            } catch (e: Exception) {
                Toast.makeText(
                    this@ObservationActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Load observation vào form để edit (Feature c - Edit)
     */
    private fun loadObservationToForm(observation: Observation) {
        editingObservation = observation

        etObservation.setText(observation.text)
        etTime.setText(observation.time)
        etComment.setText(observation.comment)

        // Đổi text button
        btnAddObservation.text = "Update Observation"

        Toast.makeText(this, "Editing observation...", Toast.LENGTH_SHORT).show()
    }

    /**
     * Update observation (Feature c - Edit)
     */
    private fun updateObservation() {
        val observationText = etObservation.text.toString().trim()
        val time = etTime.text.toString().trim()
        val comment = etComment.text.toString().trim()

        // Validate
        if (observationText.isEmpty()) {
            etObservation.error = "Observation is required"
            return
        }

        if (time.isEmpty()) {
            etTime.error = "Time is required"
            return
        }

        // Tạo object mới với cùng ID
        val updatedObservation = editingObservation!!.copy(
            text = observationText,
            time = time,
            comment = comment
        )

        // Update trong database
        lifecycleScope.launch {
            try {
                database.observationDao().update(updatedObservation)
                Toast.makeText(
                    this@ObservationActivity,
                    "Observation updated",
                    Toast.LENGTH_SHORT
                ).show()

                clearForm()
                editingObservation = null
                btnAddObservation.text = "Add Observation"
                loadObservations()
            } catch (e: Exception) {
                Toast.makeText(
                    this@ObservationActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Xóa observation (Feature c - Delete)
     */
    private fun showDeleteConfirmDialog(observation: Observation) {
        AlertDialog.Builder(this)
            .setTitle("Delete Observation")
            .setMessage("Are you sure you want to delete this observation?")
            .setPositiveButton("Delete") { _, _ ->
                deleteObservation(observation)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteObservation(observation: Observation) {
        lifecycleScope.launch {
            try {
                database.observationDao().delete(observation)
                Toast.makeText(
                    this@ObservationActivity,
                    "Observation deleted",
                    Toast.LENGTH_SHORT
                ).show()
                loadObservations()
            } catch (e: Exception) {
                Toast.makeText(
                    this@ObservationActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Clear form inputs
     */
    private fun clearForm() {
        etObservation.text?.clear()
        etTime.setText(DateHelper.getCurrentDateTime())
        etComment.text?.clear()
    }
}