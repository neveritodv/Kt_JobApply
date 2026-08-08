package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AiAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    skills: List<String>,
    onAddSkill: (String) -> Unit,
    onRemoveSkill: (String) -> Unit,
    onCompleteSetup: () -> Unit,
    onBackClick: () -> Unit
) {
    var newSkillText by remember { mutableStateOf("") }
    var targetRole by remember { mutableStateOf("Senior Software Engineer") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Candidate Setup", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Help AI match the right jobs for you", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            item {
                OutlinedTextField(
                    value = targetRole,
                    onValueChange = { targetRole = it },
                    label = { Text("Target Job Title") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            item {
                Text("Add Core Skills", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newSkillText,
                        onValueChange = { newSkillText = it },
                        placeholder = { Text("e.g. Flutter, Kotlin, GraphQL") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    IconButton(onClick = {
                        if (newSkillText.isNotBlank()) {
                            onAddSkill(newSkillText)
                            newSkillText = ""
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Skill")
                    }
                }
            }

            item {
                OptFlowRow(
                    items = skills,
                    itemContent = { skill ->
                        InputChip(
                            selected = true,
                            onClick = { onRemoveSkill(skill) },
                            label = { Text(skill) }
                        )
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onCompleteSetup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AiAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Complete & Generate Matches", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
