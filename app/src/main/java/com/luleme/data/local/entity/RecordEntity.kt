package com.luleme.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.luleme.domain.model.RecordType

@Entity(
    tableName = "records",
    indices = [Index(value = ["uuid"], unique = true)]
)
data class RecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "uuid")
    val uuid: String,
    
    @ColumnInfo(name = "timestamp")
    val timestamp: Long,           // Unix Timestamp
    
    @ColumnInfo(name = "date")
    val date: String,              // yyyy-MM-dd
    
    @ColumnInfo(name = "note")
    val note: String? = null,      // Optional note (encrypted)
    
    @ColumnInfo(name = "type")
    val type: String = RecordType.TAKEOFF, // takeoff | rest
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
