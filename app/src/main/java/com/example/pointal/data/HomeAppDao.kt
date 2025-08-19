package com.example.pointal.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface HomeAppDao {
    @Query("SELECT * FROM home_apps ORDER BY position")
    suspend fun getAllHomeApps(): List<HomeAppEntity>

    @Query("SELECT * FROM home_apps WHERE packageName = :packageName AND userSerialNumber = :userSerialNumber")
    suspend fun getHomeApp(
        packageName: String,
        userSerialNumber: Long,
    ): HomeAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addHomeApp(app: HomeAppEntity)

    @Query("DELETE FROM home_apps WHERE packageName = :packageName AND userSerialNumber = :userSerialNumber")
    suspend fun removeHomeAppByPackage(
        packageName: String,
        userSerialNumber: Long,
    )

    @Query("UPDATE home_apps SET position = position - 1 WHERE position > :position")
    suspend fun decrementPositionsAfter(position: Int)

    @Query("SELECT MAX(position) FROM home_apps")
    suspend fun getMaxPosition(): Int?
}
