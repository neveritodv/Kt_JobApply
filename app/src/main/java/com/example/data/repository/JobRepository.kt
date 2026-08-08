package com.example.data.repository

import com.example.data.local.*
import com.example.data.remote.GeminiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class JobRepository(private val dao: AppDao) {

    val allJobs: Flow<List<JobEntity>> = dao.getAllJobs()
    val savedJobs: Flow<List<JobEntity>> = dao.getSavedJobs()
    val applications: Flow<List<JobApplicationEntity>> = dao.getAllApplications()
    val notifications: Flow<List<NotificationEntity>> = dao.getNotifications()
    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.getChatMessages()
    val userSettings: Flow<UserSettingsEntity?> = dao.getUserSettings()

    suspend fun toggleSaveJob(jobId: String, currentSaved: Boolean) {
        dao.updateSavedStatus(jobId, !currentSaved)
    }

    suspend fun applyToJob(jobId: String, company: String, jobTitle: String) {
        dao.markApplied(jobId)
        val application = JobApplicationEntity(
            id = "app_$jobId",
            jobId = jobId,
            company = company,
            jobTitle = jobTitle,
            status = "Applied",
            appliedDate = "Applied just now",
            nextActionSuggestion = "Application submitted. Expect response within 3-5 business days.",
            workType = "Remote / Hybrid",
            tags = "React, TypeScript"
        )
        dao.insertApplication(application)
    }

    suspend fun markNotificationAsRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun sendChatMessage(userText: String): String {
        dao.insertChatMessage(ChatMessageEntity(sender = "user", text = userText))
        
        // Call Gemini AI API or fallback
        val aiResponse = GeminiClient.generateAiResponse(
            prompt = userText,
            systemInstruction = "You are an expert AI Job Search & Career Assistant for the app AI Job Hunter. Provide energetic, practical, and highly strategic career, interview, and resume advice."
        )
        
        dao.insertChatMessage(ChatMessageEntity(sender = "ai", text = aiResponse))
        return aiResponse
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        dao.saveUserProfile(profile)
    }

    suspend fun saveSettings(settings: UserSettingsEntity) {
        dao.saveUserSettings(settings)
    }

    suspend fun seedInitialDataIfEmpty() {
        val jobs = dao.getAllJobs().first()
        if (jobs.isEmpty()) {
            val initialJobs = listOf(
                JobEntity(
                    id = "job_1",
                    title = "Senior Frontend Engineer",
                    company = "TechNova Corp",
                    companyLogoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCvJEdm5adMxQPqy8FLit3KuP907f_Wm8QTeUryMTE0ZzjGi9CBc_yz_-fWZIXONzfIUgN5Hu7gyC_u54B_8MsutI9HMLqNwsQ-ibGw9Dscf3Ma__pYJeuQyYDgzwHMkvHQ3uhuz8NqPiTDWh562K4EpZNwXk6psntdA8ieFvRwBVOBG3ROICiZd5BSagV721epDVoeo8J0GJYoSotH-LJH4JsMqV3xyFb1JfSfa1e4yysCtIPIvArjLA",
                    location = "San Francisco, CA (Hybrid)",
                    salary = "$150k - $180k",
                    matchPercentage = 95,
                    tags = "React, TypeScript, Tailwind CSS, GraphQL",
                    isSaved = true,
                    isApplied = false,
                    postedTime = "2 days ago",
                    description = "We are looking for a Senior Frontend Engineer to lead our dashboard redesign. You will work closely with product managers and designers to deliver high-performance, accessible, and beautiful user interfaces.",
                    responsibilities = "Architect and implement frontend solutions.\nMentor junior engineers.\nCollaborate on design system improvements.",
                    requirements = "5+ years of frontend experience.\nDeep knowledge of React ecosystem.\nStrong understanding of web performance.",
                    benefits = "Unlimited PTO, Health/Dental, Remote-first culture",
                    aboutCompany = "TechNova is a leading SaaS provider innovating in the data analytics space. We value transparency, technical excellence, and a healthy work-life balance.",
                    whyFit = "Your expertise in React and Tailwind CSS perfectly aligns with the core tech stack. You have 5/5 required skills."
                ),
                JobEntity(
                    id = "job_2",
                    title = "Product Designer",
                    company = "Elevate SaaS",
                    companyLogoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuA7FYFpiXoWhGT3UbVsFRXiO5HQhKBk0CDH03rHiqHPOWs7_D2b2KJ3-J8ou3ODrEq_ZmY1-28hM9Gx39wJBIK8QxUq6npBBxl-jX8cWWfa1k7l4v-LRu8sR5-vVXtGuvMGLVHQP0Ub0ghyfRtkC7TQ5AwIQKz94RUaDZ_NUdmk9-5rOsu58P4pPAo3cWSuJ6ouzK1ZK79nvACbNXeDTMEp5zLxA1Kkji_W_q_44j18ZrgKUaBlwTHbuQ",
                    location = "Remote (US)",
                    salary = "$120k - $140k",
                    matchPercentage = 88,
                    tags = "Figma, UI/UX, Design Systems",
                    isSaved = true,
                    isApplied = false,
                    postedTime = "3 days ago",
                    description = "Shape the future of enterprise product design. Drive user research and build accessible design systems.",
                    responsibilities = "Create wireframes and interactive prototypes.\nConduct user interviews.",
                    requirements = "3+ years product design experience.\nProficiency in Figma.",
                    benefits = "Remote stipend, 401(k) matching.",
                    aboutCompany = "Elevate SaaS is building modern productivity tools for distributed teams.",
                    whyFit = "Strong background in UI/UX systems and prototyping."
                ),
                JobEntity(
                    id = "job_3",
                    title = "Senior Product Designer",
                    company = "Nexus Tech",
                    companyLogoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAU0lxLlTo4dgTRYxdqhxH83WsK90RcA7LcACV4IR9ulV6fZsDgBUeiXW1ngrD8BttKd3Q2ysCCeS52qjPlz9CoGSNUSXJNAYEWbYlUdzP60xCPAgHcankLwiJgh19_tgQ-RnQaJbZ3Gd3h0FNJvaQZOSkrOhtxMPKdE-L94Z4wzu20CQVtQqOYz1JWwsnmEJbiqzssBInTLp7iWMoXrKohQZOO24oys2siNcuU4_h_D5eRrWULKCgdEw",
                    location = "San Francisco, CA (Remote)",
                    salary = "$130k - $160k",
                    matchPercentage = 98,
                    tags = "UI/UX, Figma, Design Systems",
                    isSaved = false,
                    isApplied = false,
                    postedTime = "1 day ago",
                    description = "Lead product design strategy for Nexus AI analytics suite.",
                    responsibilities = "Design end-to-end user journeys.",
                    requirements = "Portfolio showing complex SaaS web applications.",
                    benefits = "Stock options, Flexible hours.",
                    aboutCompany = "Nexus Tech provides AI-powered intelligence tools.",
                    whyFit = "98% match with your background in SaaS UI/UX design."
                ),
                JobEntity(
                    id = "job_4",
                    title = "Lead UX Researcher",
                    company = "Vanguard FinTech",
                    companyLogoUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBgCxAPfZFDsypdYLd8fq1v0IKqQv86fsABFO0U4D2G9eaeq9fGaUSLNEVmj6IdAMBH4NFeuJjvdyq7rgzdCQkKFMfwAFJtU3w0ueKRIXKRtxnzzZSRWFtAx3WHw_CPCGU_nOvMHOge0k3ILXqVFYh7d3ubZbVQz0vFBYf9z3bD64E9a6hET2uMLqSFgEIHtXwwXBKEvE6-sO0IH99N6RaHwASBmaqHFqkUe3AK2n1CXFYbWhAskZGXgA",
                    location = "New York, NY (Hybrid)",
                    salary = "$140k - $175k",
                    matchPercentage = 92,
                    tags = "Research, User Testing",
                    isSaved = false,
                    isApplied = false,
                    postedTime = "Posted 2d ago",
                    description = "Drive quantitative and qualitative research across mobile banking platforms.",
                    responsibilities = "Lead usability studies and deliver strategic insights.",
                    requirements = "5+ years in UX research.",
                    benefits = "Health, vision, bonus structure.",
                    aboutCompany = "Vanguard FinTech is transforming modern financial services.",
                    whyFit = "Excellent research methodology alignment."
                ),
                JobEntity(
                    id = "job_5",
                    title = "Product Designer",
                    company = "CloudScale Inc.",
                    companyLogoUrl = null,
                    location = "Remote",
                    salary = "$110k - $140k",
                    matchPercentage = 82,
                    tags = "SaaS, Prototyping",
                    isSaved = false,
                    isApplied = false,
                    postedTime = "Posted 5h ago",
                    description = "Design intuitive cloud management dashboards.",
                    responsibilities = "Iterate on user flows and high-fidelity mockups.",
                    requirements = "Experience with cloud platforms.",
                    benefits = "Full health coverage, home office budget.",
                    aboutCompany = "CloudScale simplifies infrastructure management.",
                    whyFit = "Solid fit for dashboard design experience."
                ),
                JobEntity(
                    id = "job_6",
                    title = "Flutter Engineer",
                    company = "InnovateHQ",
                    companyLogoUrl = null,
                    location = "Remote",
                    salary = "$135k - $165k",
                    matchPercentage = 85,
                    tags = "Flutter, Dart, Mobile",
                    isSaved = false,
                    isApplied = false,
                    postedTime = "Posted 1d ago",
                    description = "Build cross-platform mobile apps using Flutter and Dart.",
                    responsibilities = "Develop mobile features and manage CI/CD builds.",
                    requirements = "3+ years Flutter production experience.",
                    benefits = "Competitive pay, remote freedom.",
                    aboutCompany = "InnovateHQ builds next-gen mobile platforms.",
                    whyFit = "85% skill match based on your recent updates."
                )
            )
            dao.insertJobs(initialJobs)
        }

        val apps = dao.getAllApplications().first()
        if (apps.isEmpty()) {
            val initialApps = listOf(
                JobApplicationEntity(
                    id = "app_1",
                    jobId = "job_1",
                    company = "TechNova Corp",
                    jobTitle = "Senior Frontend Engineer",
                    status = "Interview",
                    appliedDate = "Applied 2 days ago",
                    nextActionSuggestion = "Prep for technical round. Review typical React state management questions.",
                    workType = "Hybrid",
                    tags = "React, TypeScript"
                ),
                JobApplicationEntity(
                    id = "app_2",
                    jobId = "job_2",
                    company = "DesignFlow",
                    jobTitle = "Product Designer",
                    status = "Applied",
                    appliedDate = "Applied 1 week ago",
                    nextActionSuggestion = "Application under review by hiring manager.",
                    workType = "Remote",
                    tags = "Figma"
                )
            )
            dao.insertApplications(initialApps)
        }

        val notifications = dao.getNotifications().first()
        if (notifications.isEmpty()) {
            val initialNotifications = listOf(
                NotificationEntity(
                    id = "notif_1",
                    title = "New Job Match: Flutter Engineer at InnovateHQ",
                    message = "AI identified an 85% skill match based on your recent repository updates.",
                    type = "Match",
                    timeAgo = "2 hours ago",
                    isUnread = true
                ),
                NotificationEntity(
                    id = "notif_2",
                    title = "Application Status: Interview scheduled with TechNova",
                    message = "Your initial technical screening is set for Thursday at 10:00 AM PST.",
                    type = "Status",
                    timeAgo = "5 hours ago",
                    isUnread = true
                ),
                NotificationEntity(
                    id = "notif_3",
                    title = "AI Tip: Improve your cover letter for Google",
                    message = "We noticed 'System Design' is highly requested in your target role. Add a specific project example.",
                    type = "AI",
                    timeAgo = "Yesterday",
                    isUnread = false
                ),
                NotificationEntity(
                    id = "notif_4",
                    title = "Weekly Digest: 14 New Opportunities",
                    message = "Review your tailored job matches for the week ending Oct 24.",
                    type = "Digest",
                    timeAgo = "2 days ago",
                    isUnread = false
                )
            )
            dao.insertNotifications(initialNotifications)
        }

        val profile = dao.getUserProfile().first()
        if (profile == null) {
            dao.saveUserProfile(UserProfileEntity())
        }

        val settings = dao.getUserSettings().first()
        if (settings == null) {
            dao.saveUserSettings(UserSettingsEntity())
        }

        val chat = dao.getChatMessages().first()
        if (chat.isEmpty()) {
            dao.insertChatMessage(ChatMessageEntity(sender = "ai", text = "I've analyzed your profile. Ready to prep for your TechNova interview?"))
            dao.insertChatMessage(ChatMessageEntity(sender = "user", text = "Yes, what should I focus on?"))
        }
    }
}
