package com.example.skillexchange.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skillexchange.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onCreateProfile: () -> Unit,
    onPostNeed: () -> Unit,
    onViewSkills: () -> Unit,
    onSwapOffers: () -> Unit,
    onAIAssistant: () -> Unit,
    onLogout: () -> Unit,
    profileViewModel: ProfileViewModel = viewModel()
) {
    val user by profileViewModel.user.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Skill Exchange", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Welcome, ${user?.name ?: "Technician"}", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onLogout) {
                Icon(Icons.Default.Logout, contentDescription = "Logout")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Trust Score: ${user?.trustScore ?: 0} ⭐", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Text("Points: ${user?.skillPoints ?: 0}", style = MaterialTheme.typography.titleSmall)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        DashboardButton(text = "My Skill Profile", icon = Icons.Default.Person, onClick = onCreateProfile)
        DashboardButton(text = "Post a Help Request", icon = Icons.Default.AddCircle, onClick = onPostNeed)
        DashboardButton(text = "Skill Board / Feed", icon = Icons.Default.Groups, onClick = onViewSkills)
        DashboardButton(text = "Swap Negotiations", icon = Icons.Default.Handshake, onClick = onViewSkills) // For now, just go to feed
        DashboardButton(text = "AI Community Assistant", icon = Icons.Default.Psychology, onClick = onAIAssistant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = text, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}
