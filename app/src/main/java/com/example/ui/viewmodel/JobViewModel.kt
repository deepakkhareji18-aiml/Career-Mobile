package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.JobMatch
import com.example.data.model.UserProfile
import com.example.data.repository.JobRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class JobViewModel(private val repository: JobRepository) : ViewModel() {

    // Career Profile State
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Job Matching Recommendations State
    val jobMatches: StateFlow<List<JobMatch>> = repository.jobMatches
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Saved/Bookmarked Jobs State
    val bookmarkedJobs: StateFlow<List<JobMatch>> = repository.bookmarkedJobs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI Feedback States
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    fun updateProfile(skills: String, education: String) {
        viewModelScope.launch {
            repository.saveUserProfile(skills, education)
            _successMessage.value = "Profile updated successfully!"
        }
    }

    fun generateJobSuggestions() {
        val currentProfile = userProfile.value
        val skills = currentProfile?.skills.orEmpty().trim()
        val education = currentProfile?.education.orEmpty().trim()

        if (skills.isEmpty() && education.isEmpty()) {
            _errorMessage.value = "Please complete your Career Profile first to receive accurate matching recommendations."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            val result = repository.fetchAndSuggestJobs(skills, education)
            _isLoading.value = false

            result.fold(
                onSuccess = {
                    _successMessage.value = "Perfect match found! We found 5 great positions matching your profile."
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Failed to generate recommendations. Please check your internet connection."
                }
            )
        }
    }

    fun toggleBookmark(jobId: Int, isBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(jobId, isBookmarked)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun clearFeedback() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    // Factory pattern for creating VM with repository parameter
    class Factory(private val repository: JobRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(JobViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return JobViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
