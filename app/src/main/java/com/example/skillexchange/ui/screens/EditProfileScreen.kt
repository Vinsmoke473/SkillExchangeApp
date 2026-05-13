package com.example.skillexchange.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skillexchange.ui.viewmodel.AIViewModel
import com.example.skillexchange.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    userId: String,
    onBack: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
    aiViewModel: AIViewModel? = null
) {
    val user by viewModel.user.collectAsState()
    var name by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var currentSkill by remember { mutableStateOf("") }
    val skills = remember { mutableStateListOf<String>() }
    
    val aiBioState = aiViewModel?.aiBio?.collectAsState()
    val aiBio = aiBioState?.value ?: ""
    val isLoadingAiState = aiViewModel?.isLoading?.collectAsState()
    val isLoadingAi = isLoadingAiState?.value ?: false

    // Sync initial values
    LaunchedEffect(user) {
        user?.let {
            if (name.isEmpty()) name = it.name
            if (village.isEmpty()) village = it.village
            if (experience.isEmpty()) experience = it.experience
            if (bio.isEmpty()) bio = it.bio
            if (skills.isEmpty()) {
                skills.clear()
                skills.addAll(it.skills)
            }
        }
    }
    
    // Auto-fill bio when AI returns
    LaunchedEffect(aiBio) {
        if (aiBio.isNotBlank()) {
            bio = aiBio
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile Details") },
                actions = {
                    IconButton(onClick = {
                        viewModel.saveUser(com.example.skillexchange.data.model.User(
                            id = userId,
                            name = name,
                            skills = skills.toList(),
                            village = village,
                            experience = experience,
                            bio = bio,
                            skillPoints = user?.skillPoints ?: 5,
                            trustScore = user?.trustScore ?: 0
                        ))
                        onBack()
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village / Town") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Years of Experience") }, modifier = Modifier.fillMaxWidth())
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Bio / Description", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.weight(1f))
                    if (isLoadingAi) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    } else {
                        TextButton(onClick = { 
                            if (skills.isNotEmpty()) aiViewModel?.generateBio(skills.first()) 
                        }) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Assist")
                        }
                    }
                }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    placeholder = { Text("Tell the community about your work...") }
                )
            }
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Your Skills", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = currentSkill,
                            onValueChange = { currentSkill = it },
                            label = { Text("Add a skill") },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium
                        )
                        IconButton(onClick = {
                            if (currentSkill.isNotBlank()) {
                                skills.add(currentSkill)
                                currentSkill = ""
                            }
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        skills.forEach { skill ->
                            InputChip(
                                selected = true,
                                onClick = { skills.remove(skill) },
                                label = { Text(skill) },
                                trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
            }
            
            Button(
                onClick = {
                    viewModel.saveUser(com.example.skillexchange.data.model.User(
                        id = userId,
                        name = name,
                        skills = skills.toList(),
                        village = village,
                        experience = experience,
                        bio = bio,
                        skillPoints = user?.skillPoints ?: 5,
                        trustScore = user?.trustScore ?: 0
                    ))
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Update Profile")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable FlowRowScope.() -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        content = content
    )
}
