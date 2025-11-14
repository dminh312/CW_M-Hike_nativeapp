package com.example.m_hiker.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hikes")
data class Hike(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Các trường BẮT BUỘC
    val name: String,
    val location: String,                // Địa điểm
    val date: String,                    // Ngày đi (format: dd/MM/yyyy)
    val parkingAvailable: Boolean,       // Có bãi đỗ xe
    val length: Double,                  // Độ dài (km)
    val difficulty: String,              // Mức độ khó: Easy/Medium/Hard

    // Trường TÙY CHỌN
    val description: String? = null,     // Mô tả

    // 2 trường TỰ CHỌN (theo yêu cầu đề bài)
    val equipmentNeeded: String? = null, // Thiết bị cần thiết
    val estimatedDuration: String? = null // Thời gian ước tính
)
