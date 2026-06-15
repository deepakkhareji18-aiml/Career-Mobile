package com.example.data.database

import androidx.room.*
import com.example.data.model.UserProfile
import com.example.data.model.JobMatch
import kotlinx.coroutines.flow.Flow

@Dao
interface JobFinderDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("SELECT * FROM job_matches ORDER BY timestamp DESC")
    fun getAllJobMatches(): Flow<List<JobMatch>>

    @Query("SELECT * FROM job_matches WHERE isBookmarked = 1 ORDER BY timestamp DESC")
    fun getBookmarkedJobMatches(): Flow<List<JobMatch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobMatches(matches: List<JobMatch>)

    @Update
    suspend fun updateJobMatch(match: JobMatch)

    @Query("UPDATE job_matches SET isBookmarked = :isBookmarked WHERE id = :jobId")
    suspend fun updateBookmarkStatus(jobId: Int, isBookmarked: Boolean)

    @Query("DELETE FROM job_matches WHERE isBookmarked = 0")
    suspend fun clearNonBookmarkedJobs()

    @Query("DELETE FROM job_matches")
    suspend fun clearAllJobs()
}
