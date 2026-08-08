package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.components.BottomNavBar
import com.example.ui.components.TopHeader
import com.example.ui.screens.*
import com.example.ui.theme.AiJobHunterTheme
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AiJobHunterTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val allJobs by viewModel.allJobs.collectAsState()
    val savedJobs by viewModel.savedJobs.collectAsState()
    val applications by viewModel.applications.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val userSettings by viewModel.userSettings.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeFilters by viewModel.activeFilters.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val chatInput by viewModel.chatInput.collectAsState()
    val isAiThinking by viewModel.isAiThinking.collectAsState()
    val profileSkills by viewModel.profileSkills.collectAsState()

    val filteredJobs = if (searchQuery.isBlank()) {
        allJobs
    } else {
        allJobs.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.company.contains(searchQuery, ignoreCase = true) ||
            it.tags.contains(searchQuery, ignoreCase = true)
        }
    }

    when (val screen = currentScreen) {
        Screen.Onboarding -> OnboardingScreen(
            onGetStartedClick = { viewModel.navigateToScreen(Screen.Signup) },
            onLoginClick = { viewModel.navigateToScreen(Screen.Login) }
        )
        Screen.Login -> LoginScreen(
            onBackClick = { viewModel.navigateToScreen(Screen.Onboarding) },
            onLoginSuccess = { viewModel.navigateToScreen(Screen.MainTabs) },
            onSignupClick = { viewModel.navigateToScreen(Screen.Signup) }
        )
        Screen.Signup -> SignupScreen(
            onBackClick = { viewModel.navigateToScreen(Screen.Onboarding) },
            onSignupSuccess = { viewModel.navigateToScreen(Screen.ProfileSetup) },
            onLoginClick = { viewModel.navigateToScreen(Screen.Login) }
        )
        Screen.ProfileSetup -> ProfileSetupScreen(
            skills = profileSkills,
            onAddSkill = { viewModel.addSkill(it) },
            onRemoveSkill = { viewModel.removeSkill(it) },
            onCompleteSetup = { viewModel.navigateToScreen(Screen.MainTabs) },
            onBackClick = { viewModel.navigateToScreen(Screen.Signup) }
        )
        Screen.SavedJobs -> SavedJobsScreen(
            savedJobs = savedJobs,
            onBackClick = { viewModel.navigateToScreen(Screen.MainTabs) },
            onJobClick = { viewModel.navigateToScreen(Screen.JobDetail(it)) },
            onApplyClick = { viewModel.navigateToScreen(Screen.ApplyFlow(it.id)) },
            onSaveToggle = { id, saved -> viewModel.toggleSaveJob(id, saved) }
        )
        Screen.Notifications -> NotificationsScreen(
            notifications = notifications,
            onBackClick = { viewModel.navigateToScreen(Screen.MainTabs) },
            onNotificationClick = { viewModel.markNotificationRead(it) }
        )
        Screen.Settings -> SettingsScreen(
            userSettings = userSettings,
            onBackClick = { viewModel.navigateToScreen(Screen.MainTabs) },
            onPushNotificationsChanged = { viewModel.updatePushNotifications(it) },
            onLogoutClick = { viewModel.navigateToScreen(Screen.Onboarding) }
        )
        is Screen.JobDetail -> {
            val job = allJobs.find { it.id == screen.jobId }
            JobDetailScreen(
                job = job,
                onBackClick = { viewModel.navigateToScreen(Screen.MainTabs) },
                onApplyClick = { viewModel.navigateToScreen(Screen.ApplyFlow(screen.jobId)) },
                onSaveToggle = {
                    job?.let { viewModel.toggleSaveJob(it.id, it.isSaved) }
                },
                onResumeTailorClick = { viewModel.navigateToScreen(Screen.ResumeAnalyzer) }
            )
        }
        is Screen.ApplyFlow -> {
            val job = allJobs.find { it.id == screen.jobId }
            ApplyFlowScreen(
                job = job,
                onBackClick = { viewModel.navigateToScreen(Screen.MainTabs) },
                onSubmitApplication = { id, comp, title ->
                    viewModel.applyToJob(id, comp, title)
                }
            )
        }
        Screen.ResumeAnalyzer -> ResumeAnalyzerScreen(
            onBackClick = { viewModel.navigateToScreen(Screen.MainTabs) },
            onOptimizeClick = { /* Enhanced */ }
        )
        Screen.Chat -> ChatScreen(
            messages = chatMessages,
            chatInput = chatInput,
            isThinking = isAiThinking,
            onChatInputChange = { viewModel.setChatInput(it) },
            onSendMessage = { viewModel.sendChatMessage() },
            onBackClick = { viewModel.navigateToScreen(Screen.MainTabs) }
        )
        Screen.MainTabs -> {
            Scaffold(
                topBar = {
                    TopHeader(
                        title = when (currentTab) {
                            MainTab.Home -> "AI Job Hunter"
                            MainTab.Search -> "Discover Opportunities"
                            MainTab.Track -> "Application Tracker"
                            MainTab.AiHub -> "AI Career Hub"
                            MainTab.Profile -> "Candidate Profile"
                        },
                        hasUnreadNotifications = notifications.any { it.isUnread },
                        onAvatarClick = { viewModel.selectTab(MainTab.Profile) },
                        onNotificationClick = { viewModel.navigateToScreen(Screen.Notifications) }
                    )
                },
                bottomBar = {
                    BottomNavBar(
                        currentTab = currentTab,
                        onTabSelected = { viewModel.selectTab(it) }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentTab) {
                        MainTab.Home -> HomeScreen(
                            jobs = filteredJobs,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            onJobClick = { viewModel.navigateToScreen(Screen.JobDetail(it)) },
                            onApplyClick = { viewModel.navigateToScreen(Screen.ApplyFlow(it.id)) },
                            onSaveToggle = { id, saved -> viewModel.toggleSaveJob(id, saved) },
                            onFilterClick = { viewModel.selectTab(MainTab.Search) }
                        )
                        MainTab.Search -> SearchScreen(
                            jobs = filteredJobs,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            activeFilters = activeFilters,
                            onFilterToggle = { viewModel.toggleFilter(it) },
                            onJobClick = { viewModel.navigateToScreen(Screen.JobDetail(it)) },
                            onApplyClick = { viewModel.navigateToScreen(Screen.ApplyFlow(it.id)) },
                            onSaveToggle = { id, saved -> viewModel.toggleSaveJob(id, saved) }
                        )
                        MainTab.Track -> TrackScreen(
                            applications = applications,
                            onApplicationClick = { /* Detail */ }
                        )
                        MainTab.AiHub -> AiHubScreen(
                            onResumeAnalyzerClick = { viewModel.navigateToScreen(Screen.ResumeAnalyzer) },
                            onChatClick = { viewModel.navigateToScreen(Screen.Chat) },
                            onInterviewPrepClick = { viewModel.navigateToScreen(Screen.Chat) },
                            onCoverLetterClick = { viewModel.navigateToScreen(Screen.Chat) }
                        )
                        MainTab.Profile -> ProfileScreen(
                            profile = userProfile,
                            onSavedJobsClick = { viewModel.navigateToScreen(Screen.SavedJobs) },
                            onApplicationsClick = { viewModel.selectTab(MainTab.Track) },
                            onSettingsClick = { viewModel.navigateToScreen(Screen.Settings) },
                            onResumeAnalyzerClick = { viewModel.navigateToScreen(Screen.ResumeAnalyzer) }
                        )
                    }
                }
            }
        }
    }
}
