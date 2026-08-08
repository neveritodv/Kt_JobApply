package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.JobEntity
import com.example.ui.theme.AiAccent

@Composable
fun SearchScreen(
    jobs: List<JobEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    activeFilters: Set<String>,
    onFilterToggle: (String) -> Unit,
    onJobClick: (String) -> Unit,
    onApplyClick: (JobEntity) -> Unit,
    onSaveToggle: (String, Boolean) -> Unit
) {
    val availableFilterChips = listOf("Remote", "Full-time", "$100k+", "Hybrid", "San Francisco", "React", "Figma")

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Input Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search title, company, or tech stack...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    singleLine = true
                )
            }

            // Filter Chips Bar
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(availableFilterChips) { chip ->
                        val isSelected = activeFilters.contains(chip)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onFilterToggle(chip) },
                            label = { Text(chip, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            // Results Summary Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${jobs.size} Matches Found",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Button(
                        onClick = { /* Auto apply prompt */ },
                        colors = ButtonDefaults.buttonColors(containerColor = AiAccent),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Auto-Apply with AI", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Filtered Jobs List
            items(jobs, key = { it.id }) { job ->
                JobCardItem(
                    job = job,
                    onJobClick = { onJobClick(job.id) },
                    onApplyClick = { onApplyClick(job) },
                    onSaveToggle = { onSaveToggle(job.id, job.isSaved) }
                )
            }
        }

        // Floating Filter Action Button
        FloatingActionButton(
            onClick = { /* Open full filter modal */ },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 80.dp, end = 16.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(Icons.Default.FilterList, contentDescription = "Filter")
        }
    }
}
