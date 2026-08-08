package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.JobRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object MainTabs : Screen()
    object SavedJobs : Screen()
    object Notifications : Screen()
    object Settings : Screen()
    data class JobDetail(val jobId: String) : Screen()
    data class ApplyFlow(val jobId: String) : Screen()
    object ResumeAnalyzer : Screen()
    object Chat : Screen()
    object Onboarding : Screen()
    object Login : Screen()
    object Signup : Screen()
    object ProfileSetup : Screen()
}

enum class MainTab(val label: String, val icon: String) {
    Home("Home", "home"),
    Search("Search", "search"),
    Track("Track", "assignment"),
    AiHub("AI Hub", "psychology"),
    Profile("Profile", "person")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = JobRepository(db.appDao())

    val allJobs: StateFlow<List<JobEntity>> = repository.allJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedJobs: StateFlow<List<JobEntity>> = repository.savedJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applications: StateFlow<List<JobApplicationEntity>> = repository.applications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSettings: StateFlow<UserSettingsEntity?> = repository.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // UI States
    private val _currentScreen = MutableStateFlow<Screen>(Screen.MainTabs)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.Home)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeFilters = MutableStateFlow(setOf("Remote", "Full-time", "$100k+"))
    val activeFilters: StateFlow<Set<String>> = _activeFilters.asStateFlow()

    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _profileSkills = MutableStateFlow(listOf("JavaScript", "React", "UI/UX Design", "Figma"))
    val profileSkills: StateFlow<List<String>> = _profileSkills.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun navigateToScreen(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
        _currentScreen.value = Screen.MainTabs
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFilter(filter: String) {
        val current = _activeFilters.value.toMutableSet()
        if (current.contains(filter)) {
            current.remove(filter)
        } else {
            current.add(filter)
        }
        _activeFilters.value = current
    }

    fun toggleSaveJob(jobId: String, currentSaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSaveJob(jobId, currentSaved)
        }
    }

    fun applyToJob(jobId: String, company: String, jobTitle: String) {
        viewModelScope.launch {
            repository.applyToJob(jobId, company, jobTitle)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun setChatInput(text: String) {
        _chatInput.value = text
    }

    fun sendChatMessage() {
        val text = _chatInput.value.trim()
        if (text.isEmpty()) return
        _chatInput.value = ""
        _isAiThinking.value = true

        viewModelScope.launch {
            try {
                repository.sendChatMessage(text)
            } finally {
                _isAiThinking.value = false
            }
        }
    }

    fun addSkill(skill: String) {
        val trimmed = skill.trim()
        if (trimmed.isNotEmpty() && !_profileSkills.value.contains(trimmed)) {
            _profileSkills.value = _profileSkills.value + trimmed
        }
    }

    fun removeSkill(skill: String) {
        _profileSkills.value = _profileSkills.value.filter { it != skill }
    }

    fun updatePushNotifications(enabled: Boolean) {
        viewModelScope.launch {
            val current = userSettings.value ?: UserSettingsEntity()
            repository.saveSettings(current.copy(pushNotifications = enabled))
        }
    }
}
