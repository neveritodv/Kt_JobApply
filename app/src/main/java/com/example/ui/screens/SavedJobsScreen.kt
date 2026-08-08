package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.JobEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedJobsScreen(
    savedJobs: List<JobEntity>,
    onBackClick: () -> Unit,
    onJobClick: (String) -> Unit,
    onApplyClick: (JobEntity) -> Unit,
    onSaveToggle: (String, Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Saved Opportunities", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (savedJobs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text("No saved jobs yet. Bookmark opportunities from Home or Search!")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(savedJobs, key = { it.id }) { job ->
                    JobCardItem(
                        job = job,
                        onJobClick = { onJobClick(job.id) },
                        onApplyClick = { onApplyClick(job) },
                        onSaveToggle = { onSaveToggle(job.id, job.isSaved) }
                    )
                }
            }
        }
    }
}
