package com.example.skillexchange.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skillexchange.data.model.Post
import com.example.skillexchange.data.model.SwapRequest
import com.example.skillexchange.ui.viewmodel.AIViewModel
import com.example.skillexchange.ui.viewmodel.SwapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    post: Post,
    currentUserId: String,
    currentUserName: String,
    onBackClick: () -> Unit,
    viewModel: SwapViewModel = viewModel(),
    aiViewModel: AIViewModel? = null
) {
    var showOfferDialog by remember { mutableStateOf(false) }
    val swapRequests by viewModel.swapRequests.collectAsState()
    
    val aiSuggestionsState = aiViewModel?.aiSuggestions?.collectAsState()
    val aiSuggestions = aiSuggestionsState?.value ?: ""
    val isLoadingAiState = aiViewModel?.isLoading?.collectAsState()
    val isLoadingAi = isLoadingAiState?.value ?: false

    LaunchedEffect(post.id) {
        viewModel.loadSwapRequests(post.id)
        aiViewModel?.getSuggestions(post.skillRequired)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Exchange Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    PostHeaderCard(post)
                }
                
                if (post.userId != currentUserId) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("AI Smart Suggestions", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                if (isLoadingAi) {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                } else {
                                    Text(
                                        text = if (aiSuggestions.isBlank()) "Thinking of what to trade..." else aiSuggestions,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Negotiation History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (swapRequests.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No offers yet. Be the first to help!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                } else {
                    items(swapRequests) { request ->
                        ChatBubble(
                            request = request,
                            isMe = request.requesterId == currentUserId,
                            onConfirm = { viewModel.confirmSwap(request, request.requesterId == currentUserId) }
                        )
                    }
                }
            }

            // Bottom Action Bar
            // Only show if not the owner AND haven't offered yet
            if (post.userId != currentUserId && swapRequests.none { it.requesterId == currentUserId }) {
                Surface(
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { showOfferDialog = true },
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Handshake, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Swap Offer")
                    }
                }
            }
        }
    }

    if (showOfferDialog) {
        OfferSwapDialog(
            onDismiss = { showOfferDialog = false },
            onConfirm = { offeredSkill, message ->
                viewModel.initiateSwap(post, currentUserId, currentUserName, offeredSkill, message)
                showOfferDialog = false
            }
        )
    }
}

@Composable
fun PostHeaderCard(post: Post) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(text = post.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = post.userName, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = post.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Needs: ${post.skillRequired}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ChatBubble(request: SwapRequest, isMe: Boolean, onConfirm: () -> Unit) {
    val alignment = if (isMe) Alignment.End else Alignment.Start
    val bubbleColor = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
    val textColor = if (isMe) Color.White else MaterialTheme.colorScheme.onSecondaryContainer

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isMe) 20.dp else 4.dp,
                bottomEnd = if (isMe) 4.dp else 20.dp
            ),
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (!isMe) {
                    Text(
                        text = request.requesterName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = textColor.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = "I can offer: ${request.offeredSkill}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                if (request.message.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = request.message, style = MaterialTheme.typography.bodySmall, color = textColor)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Swap Progress/Status
                if (request.status == "COMPLETED") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if (isMe) Color.White else MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Swap Completed +1 Trust", style = MaterialTheme.typography.labelSmall, color = if (isMe) Color.White else MaterialTheme.colorScheme.primary)
                    }
                } else {
                    val confirmed = if (isMe) request.requesterConfirmed else request.providerConfirmed
                    if (!confirmed) {
                        Button(
                            onClick = onConfirm,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMe) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Confirm Help Given", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    } else {
                        Text(
                            text = "Confirmed ✓ Waiting...",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMe) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OfferSwapDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var skill by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Make a Swap Offer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("How can you help this person?", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = skill,
                    onValueChange = { skill = it },
                    label = { Text("Your Skill (e.g. Electrician)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Intro Message") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(skill, message) },
                enabled = skill.isNotBlank(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Send Offer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
