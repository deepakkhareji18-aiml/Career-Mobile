package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.database.JobFinderDao
import com.example.data.model.JobMatch
import com.example.data.model.UserProfile
import com.example.data.network.*
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class JobRepository(private val dao: JobFinderDao) {

    val userProfile: Flow<UserProfile?> = dao.getUserProfile()
    val jobMatches: Flow<List<JobMatch>> = dao.getAllJobMatches()
    val bookmarkedJobs: Flow<List<JobMatch>> = dao.getBookmarkedJobMatches()

    suspend fun saveUserProfile(skills: String, education: String) = withContext(Dispatchers.IO) {
        dao.insertUserProfile(UserProfile(skills = skills, education = education))
    }

    suspend fun toggleBookmark(jobId: Int, isBookmarked: Boolean) = withContext(Dispatchers.IO) {
        dao.updateBookmarkStatus(jobId, isBookmarked)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        dao.clearAllJobs()
    }

    suspend fun fetchAndSuggestJobs(skills: String, education: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.failure(IllegalStateException("Gemini API Key is model's default placeholder or empty. Please set your key in the AI Studio Secrets panel."))
            }

            val promptText = """
                Candidate Skills: $skills
                Candidate Education: $education
                
                Please recommend exactly 5 jobs, internships, or work-from-home positions that align with my qualifications.
            """.trimIndent()

            val systemInstructionText = """
                You are an elite career development advisor and recruiter. Your job is to analyze the candidate's skills and education and recommend 5 highly relevant positions.
                Each position must be either a "Full-time" role, an "Internship", or a "Remote / WFH" (Work-from-home) role.
                
                You MUST return a JSON array containing exactly 5 objects. Do not write any preamble, introduction, or conversational text. Return ONLY the JSON text.
                
                The schema of each object in the array must match this:
                {
                  "title": "Job Title",
                  "company": "Plausible tech or industry company name",
                  "type": "Full-time" or "Internship" or "Remote / WFH",
                  "description": "An engaging 2-3 sentence description of the responsibilities and opportunity.",
                  "skills_required": ["Skill A", "Skill B", "Skill C"],
                  "match_strength": 85, // An integer score between 40 and 100 based on candidate matching.
                  "strategy": "A custom actionable job-seeking tip advising the user on how they can tailor their application for this job."
                }
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(
                    Content(parts = listOf(Part(text = promptText)))
                ),
                generationConfig = GenerationConfig(
                    responseMimeType = "application/json",
                    temperature = 0.6f
                ),
                systemInstruction = Content(
                    parts = listOf(Part(text = systemInstructionText))
                )
            )

            val apiResponse = RetrofitClient.service.generateContent(apiKey, request)
            val responseText = apiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: return@withContext Result.failure(Exception("AI returned an empty response. Please try again."))

            Log.d("JobRepository", "Gemini response text: $responseText")

            // Clean the response markdown ticks if any are present
            var cleanedJson = responseText.trim()
            if (cleanedJson.startsWith("```json")) {
                cleanedJson = cleanedJson.removePrefix("```json")
            } else if (cleanedJson.startsWith("```")) {
                cleanedJson = cleanedJson.removePrefix("```")
            }
            if (cleanedJson.endsWith("```")) {
                cleanedJson = cleanedJson.removeSuffix("```")
            }
            cleanedJson = cleanedJson.trim()

            // Parse suggested jobs
            val listType = Types.newParameterizedType(List::class.java, GeminiJobResponse::class.java)
            val adapter = RetrofitClient.moshi.adapter<List<GeminiJobResponse>>(listType)
            val suggestedJobsList = adapter.fromJson(cleanedJson)
                ?: return@withContext Result.failure(Exception("Failed to parse the job list structure from AI."))

            // Map network response to database models
            val mappedJobs = suggestedJobsList.map { netJob ->
                JobMatch(
                    title = netJob.title,
                    company = netJob.company,
                    type = netJob.type,
                    description = netJob.description,
                    skillsRequired = netJob.skillsRequired?.joinToString(", ") ?: "",
                    matchingScore = netJob.matchStrength ?: 70,
                    howToApply = netJob.strategy ?: "Highlight your relevant experience in your covering letter.",
                    isBookmarked = false,
                    timestamp = System.currentTimeMillis()
                )
            }

            // Database Sync: Delete old non-bookmarked jobs so they don't clutter the main feed,
            // then insert new ones.
            dao.clearNonBookmarkedJobs()
            dao.insertJobMatches(mappedJobs)

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("JobRepository", "Error fetching job suggestions", e)
            Result.failure(e)
        }
    }
}
