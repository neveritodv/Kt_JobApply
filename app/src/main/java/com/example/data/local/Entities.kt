package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey val id: String,
    val title: String,
    val company: String,
    val companyLogoUrl: String? = null,
    val location: String,
    val salary: String,
    val matchPercentage: Int,
    val tags: String, // Comma-separated or JSON list
    val isSaved: Boolean = false,
    val isApplied: Boolean = false,
    val postedTime: String,
    val description: String,
    val responsibilities: String,
    val requirements: String,
    val benefits: String,
    val aboutCompany: String,
    val whyFit: String
)

@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey val id: String,
    val jobId: String,
    val company: String,
    val jobTitle: String,
    val status: String, // "Applied", "Screening", "Interview", "Offer", "Rejected"
    val appliedDate: String,
    val nextActionSuggestion: String,
    val workType: String,
    val tags: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val type: String, // "Match", "Status", "AI", "Digest"
    val timeAgo: String,
    val isUnread: Boolean = true
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Sarah J.",
    val title: String = "Senior Software Engineer",
    val location: String = "San Francisco, CA",
    val completionPercentage: Int = 85,
    val resumeName: String = "Main_Resume_2024.pdf",
    val resumeLastUpdated: String = "Updated 2 days ago",
    val skills: String = "React, Flutter, NestJS, Postgres, TypeScript, GraphQL, Figma, UI/UX Design",
    val minSalary: String = "$150k+",
    val workTypePreference: String = "Remote",
    val employmentPreference: String = "Full-time"
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val pushNotifications: Boolean = true,
    val emailFrequency: String = "Daily",
    val jobTypes: String = "Full-time, Remote",
    val location: String = "San Francisco, CA",
    val salaryExpectations: String = "$150k+",
    val theme: String = "System (Dark)",
    val language: String = "English"
)
