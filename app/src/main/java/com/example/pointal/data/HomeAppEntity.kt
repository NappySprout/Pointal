package com.example.pointal.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "home_apps",
    primaryKeys = ["packageName", "position"],
    indices = [Index(value = ["packageName"], unique = true)]
)
data class HomeAppEntity(
    val packageName: String,
    val position: Int,
    val addedTimestamp: Long = System.currentTimeMillis()
)
