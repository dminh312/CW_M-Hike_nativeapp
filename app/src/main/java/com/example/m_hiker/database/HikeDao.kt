package com.example.m_hiker.database

import androidx.room.*
import com.example.m_hiker.model.Hike

@Dao
interface HikeDao {

    // CREATE - Thêm chuyến đi mới
    @Insert
    suspend fun insert(hike: Hike): Long

    // READ - Lấy tất cả chuyến đi
    @Query("SELECT * FROM hikes ORDER BY date DESC")
    suspend fun getAllHikes(): List<Hike>

    // READ - Lấy 1 chuyến đi theo ID
    @Query("SELECT * FROM hikes WHERE id = :hikeId")
    suspend fun getHikeById(hikeId: Long): Hike?

    // UPDATE - Cập nhật chuyến đi
    @Update
    suspend fun update(hike: Hike)

    // DELETE - Xóa 1 chuyến đi
    @Delete
    suspend fun delete(hike: Hike)

    // DELETE - Xóa tất cả chuyến đi
    @Query("DELETE FROM hikes")
    suspend fun deleteAll()

    // SEARCH - Tìm kiếm theo tên (Basic Search)
    @Query("SELECT * FROM hikes WHERE name LIKE :query ORDER BY date DESC")
    suspend fun searchByName(query: String): List<Hike>

    // SEARCH - Tìm kiếm nâng cao (Advanced Search)
    @Query("""
        SELECT * FROM hikes 
        WHERE (:name IS NULL OR name LIKE '%' || :name || '%')
        AND (:location IS NULL OR location LIKE '%' || :location || '%')
        AND (:length IS NULL OR length = :length)
        AND (:date IS NULL OR date = :date)
        ORDER BY date DESC
    """)
    suspend fun advancedSearch(
        name: String?,
        location: String?,
        length: Double?,
        date: String?
    ): List<Hike>
}