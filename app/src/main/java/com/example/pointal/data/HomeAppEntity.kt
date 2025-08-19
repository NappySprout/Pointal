package com.example.pointal.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "home_apps",
    primaryKeys = ["position"],
    indices = [Index(value = ["packageName", "userSerialNumber"], unique = true)],
)
data class HomeAppEntity(
    val packageName: String,
    val position: Int,
    val userSerialNumber: Long,
    val addedTimestamp: Long = System.currentTimeMillis(),
)
