package com.example.m_hiker.activity

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.m_hiker.R
import com.example.m_hiker.database.AppDatabase
import com.example.m_hiker.model.Hike
import com.example.m_hiker.util.DateHelper
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class AddHikeActivity : AppCompatActivity() {

    // Views
    private lateinit var etHikeName: TextInputEditText
    private lateinit var etLocation: TextInputEditText
    private lateinit var etDate: TextInputEditText
    private lateinit var cbParking: CheckBox
    private lateinit var etLength: TextInputEditText
    private lateinit var spDifficulty: Spinner
    private lateinit var etDescription: TextInputEditText
    private lateinit var etCustomField1: TextInputEditText  // Equipment Needed
    private lateinit var etCustomField2: TextInputEditText  // Estimated Duration
    private lateinit var btnConfirm: Button

    // Database & State
    private lateinit var database: AppDatabase
    private var hikeId: Long = -1
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_hike)

        database = AppDatabase.getDatabase(this)
        hikeId = intent.getLongExtra("hikeId", -1)
        isEditMode = hikeId != -1L

        initViews()
        setupSpinner()
        setupClickListeners()

        if (isEditMode) {
            // If editing, load the existing hike data
            loadHikeData()
        } else {
            // If adding a new hike, set the current date
            etDate.setText(DateHelper.getCurrentDate())
        }
    }

    private fun initViews() {
        etHikeName = findViewById(R.id.etHikeName)
        etLocation = findViewById(R.id.etLocation)
        etDate = findViewById(R.id.etDate)
        cbParking = findViewById(R.id.cbParking)
        etLength = findViewById(R.id.etLength)
        spDifficulty = findViewById(R.id.spDifficulty)
        etDescription = findViewById(R.id.etDescription)
        etCustomField1 = findViewById(R.id.etCustomField1)
        etCustomField2 = findViewById(R.id.etCustomField2)
        btnConfirm = findViewById(R.id.btnConfirm)

        // Change title if in edit mode
        if (isEditMode) {
            title = "Edit Hike"
        }
    }

    private fun setupSpinner() {
        ArrayAdapter.createFromResource(
            this,
            R.array.difficulty_levels,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spDifficulty.adapter = adapter
        }
    }

    private fun loadHikeData() {
        lifecycleScope.launch {
            val hike = database.hikeDao().getHikeById(hikeId)
            hike?.let { populateUI(it) }
        }
    }

    private fun populateUI(hike: Hike) {
        etHikeName.setText(hike.name)
        etLocation.setText(hike.location)
        etDate.setText(hike.date)
        cbParking.isChecked = hike.parkingAvailable
        etLength.setText(hike.length.toString())
        etDescription.setText(hike.description)
        etCustomField1.setText(hike.equipmentNeeded)
        etCustomField2.setText(hike.estimatedDuration)

        // Set spinner selection
        val difficultyLevels = resources.getStringArray(R.array.difficulty_levels)
        val position = difficultyLevels.indexOf(hike.difficulty)
        if (position >= 0) {
            spDifficulty.setSelection(position)
        }
    }

    private fun setupClickListeners() {
        btnConfirm.setOnClickListener {
            if (validateInputs()) {
                // Chuyển sang màn hình xác nhận
                val intent = Intent(this, ConfirmHikeActivity::class.java)

                // Pass the hikeId if in edit mode
                if (isEditMode) {
                    intent.putExtra("hikeId", hikeId)
                }

                // Lấy giá trị từ các trường EditText
                val description = etDescription.text.toString().trim()
                val equipment = etCustomField1.text.toString().trim()
                val duration = etCustomField2.text.toString().trim()
                val length = etLength.text.toString().trim().toDoubleOrNull()

                // Truyền dữ liệu qua Intent
                intent.putExtra("name", etHikeName.text.toString().trim())
                intent.putExtra("location", etLocation.text.toString().trim())
                intent.putExtra("date", etDate.text.toString().trim())
                intent.putExtra("parking", cbParking.isChecked)
                if (length != null) {
                    intent.putExtra("length", length)
                }
                intent.putExtra("difficulty", spDifficulty.selectedItem.toString())

                // Chỉ putExtra nếu chuỗi không trống, nếu không sẽ là null
                if (description.isNotEmpty()) {
                    intent.putExtra("description", description)
                }
                if (equipment.isNotEmpty()) {
                    intent.putExtra("equipment", equipment)
                }
                if (duration.isNotEmpty()) {
                    intent.putExtra("duration", duration)
                }


                startActivity(intent)
                // Finish this activity after proceeding to confirmation
                finish()
            }
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true

        // Kiểm tra tên chuyến đi (bắt buộc)
        if (etHikeName.text.isNullOrEmpty()) {
            etHikeName.error = "Hike name is required"
            isValid = false
        }

        // Kiểm tra địa điểm (bắt buộc)
        if (etLocation.text.isNullOrEmpty()) {
            etLocation.error = "Location is required"
            isValid = false
        }

        // Kiểm tra ngày (bắt buộc + định dạng)
        val dateStr = etDate.text.toString().trim()
        if (dateStr.isEmpty()) {
            etDate.error = "Date is required"
            isValid = false
        } else if (!DateHelper.isValidDate(dateStr)) {
            etDate.error = "Invalid date format (use dd/MM/yyyy)"
            isValid = false
        }

        // Kiểm tra độ dài (bắt buộc + phải là số)
        val lengthStr = etLength.text.toString().trim()
        if (lengthStr.isEmpty()) {
            etLength.error = "Length is required"
            isValid = false
        } else {
            try {
                val length = lengthStr.toDouble()
                if (length <= 0) {
                    etLength.error = "Length must be greater than 0"
                    isValid = false
                }
            } catch (e: NumberFormatException) {
                etLength.error = "Invalid number"
                isValid = false
            }
        }

        // Hiển thị toast nếu có lỗi
        if (!isValid) {
            Toast.makeText(this, "Please fix the errors", Toast.LENGTH_SHORT).show()
        }

        return isValid
    }
}