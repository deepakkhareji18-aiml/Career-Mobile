package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "job_matches")
data class JobMatch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val company: String,
    val type: String,
    val description: String,
    val skillsRequired: String, // comma-separated
    val matchingScore: Int,
    val howToApply: String,
    val isBookmarked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
