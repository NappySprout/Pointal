package com.example.pointal.data

import androidx.room.*

@Dao
interface HomeAppDao {
    
    @Query("SELECT * FROM home_apps ORDER BY position")
    suspend fun getAllHomeApps(): List<HomeAppEntity>
    
    @Query("SELECT * FROM home_apps WHERE packageName = :packageName")
    suspend fun getHomeApp(packageName: String): HomeAppEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addHomeApp(app: HomeAppEntity)
    
    @Delete
    suspend fun removeHomeApp(app: HomeAppEntity)
    
    @Query("DELETE FROM home_apps WHERE packageName = :packageName")
    suspend fun removeHomeAppByPackage(packageName: String)
    
    @Query("UPDATE home_apps SET position = position - 1 WHERE position > :position")
    suspend fun decrementPositionsAfter(position: Int)
    
    @Query("SELECT MAX(position) FROM home_apps")
    suspend fun getMaxPosition(): Int?
    
    @Query("SELECT COUNT(*) FROM home_apps")
    suspend fun getHomeAppCount(): Int
}
