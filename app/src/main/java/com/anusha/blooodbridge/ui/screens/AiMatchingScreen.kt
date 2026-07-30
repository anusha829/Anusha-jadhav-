package com.anusha.blooodbridge.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

data class AIDonorMatch(
    val id: String,
    val name: String,
    val bloodGroup: String,
    val compatibilityScore: Int,
    val distance: String,
    val eta: String,
    val status: String,
    val lastDonation: String,
    val successfulDonations: Int,
    val aiReason: String,
    val isNotified: Boolean = false,
    val isDeclined: Boolean = false,
    val isAccepted: Boolean = false
)

fun getInitialAiDonors(): List<AIDonorMatch> {
    return listOf(
        AIDonorMatch(
            id = "1",
            name = "Alex Turner",
            bloodGroup = "O+",
            compatibilityScore = 99,
            distance = "1.2 km",
            eta = "5 mins",
            status = "Online",
            lastDonation = "4 months ago",
            successfulDonations = 12,
            aiReason = "Matched because of exact blood compatibility, 1.2 km distance, donor available now, and excellent health eligibility."
        ),
        AIDonorMatch(
            id = "2",
            name = "Samantha Lee",
            bloodGroup = "O+",
            compatibilityScore = 95,
            distance = "3.4 km",
            eta = "12 mins",
            status = "Online",
            lastDonation = "6 months ago",
            successfulDonations = 8,
            aiReason = "Matched because of exact blood compatibility, high response rate, and eligible to donate."
        ),
        AIDonorMatch(
            id = "3",
            name = "Michael Scott",
            bloodGroup = "O+",
            compatibilityScore = 88,
            distance = "6.1 km",
            eta = "20 mins",
            status = "Offline",
            lastDonation = "8 months ago",
            successfulDonations = 3,
            aiReason = "Matched due to blood compatibility. Distance is further and currently offline."
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiMatchingScreen(navController: NavController) {
    val aiGradient = Brush.horizontalGradient(listOf(Color(0xFF7B1FA2), Color(0xFF1976D2)))
    val backgroundWhite = Color(0xFFF8F9FA)

    var isSearching by remember { mutableStateOf(true) }
    var donors by remember { mutableStateOf(getInitialAiDonors()) }
    var allDeclined by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(2500) // AI Searching time
        isSearching = false
        
        // Auto-notify first donor
        donors = donors.mapIndexed { index, donor -> if (index == 0) donor.copy(isNotified = true) else donor }
        
        delay(4000)
        // First donor declines
        donors = donors.mapIndexed { index, donor -> if (index == 0) donor.copy(isDeclined = true, status = "Busy") else donor }
        
        delay(1500)
        // Auto-notify second donor
        donors = donors.mapIndexed { index, donor -> if (index == 1) donor.copy(isNotified = true) else donor }
        
        delay(3500)
        // Second donor accepts
        donors = donors.mapIndexed { index, donor -> if (index == 1) donor.copy(isAccepted = true, status = "On the way") else donor }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Smart Match", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(aiGradient)
            )
        },
        containerColor = backgroundWhite
    ) { innerPadding ->
        if (isSearching) {
            AiSearchingView(innerPadding, aiGradient)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("AI found ${donors.size} highly compatible donors", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Auto-contacting in progress...", fontSize = 12.sp, color = Color.Gray)
                }

                items(donors) { donor ->
                    AiDonorCard(donor, aiGradient)
                }

                if (allDeclined || donors.count { it.isDeclined } >= 2) {
                    item {
                        BloodBankSuggestionCard(aiGradient)
                    }
                }
            }
        }
    }
}

@Composable
fun AiSearchingView(innerPadding: PaddingValues, aiGradient: Brush) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_anim"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(scale)
                .background(aiGradient, CircleShape)
                .shadow(16.dp, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = "AI Searching", tint = Color.White, modifier = Modifier.size(60.dp))
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text("AI Match Engine is analyzing...", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF111827))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Ranking donors based on blood group,\nGPS location, ETA, and eligibility.",
            textAlign = TextAlign.Center,
            color = Color.Gray,
            fontSize = 14.sp
        )
    }
}

@Composable
fun AiDonorCard(donor: AIDonorMatch, aiGradient: Brush) {
    val isPrimary = donor.isNotified || donor.isAccepted
    val cardAlpha = if (donor.isDeclined) 0.6f else 1f

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = cardAlpha)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPrimary && !donor.isDeclined) 8.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isPrimary && !donor.isDeclined) 2.dp else 0.dp,
                brush = if (isPrimary && !donor.isDeclined) aiGradient else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFEEEEEE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(donor.name.take(1), fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(donor.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF111827))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.background(Color(0xFFEF4444), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                Text(donor.bloodGroup, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            val statusColor = when (donor.status) {
                                "Online" -> Color(0xFF10B981)
                                "On the way" -> Color(0xFF3B82F6)
                                else -> Color.Gray
                            }
                            Box(modifier = Modifier.size(8.dp).background(statusColor, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(donor.status, fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
                
                // Compatibility Score
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { donor.compatibilityScore / 100f },
                            modifier = Modifier.size(48.dp),
                            color = Color(0xFF7B1FA2),
                            trackColor = Color(0xFFE0E0E0),
                        )
                        Text("${donor.compatibilityScore}%", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF7B1FA2))
                    }
                    Text("Match", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Stats Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem(icon = Icons.Outlined.LocationOn, label = donor.distance)
                StatItem(icon = Icons.Outlined.Schedule, label = "ETA: ${donor.eta}")
                StatItem(icon = Icons.Outlined.FavoriteBorder, label = "${donor.successfulDonations} Donations")
                StatItem(icon = Icons.Outlined.Event, label = "Last: ${donor.lastDonation}")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // AI Explanation
            Surface(
                color = Color(0xFFF3E5F5), // Light purple
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF7B1FA2), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(donor.aiReason, color = Color(0xFF7B1FA2), fontSize = 11.sp, lineHeight = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Action Buttons
            if (donor.isDeclined) {
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFFFFEBEE), disabledContentColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Request Declined", fontWeight = FontWeight.Bold)
                }
            } else if (donor.isAccepted) {
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Donor Accepted - View Live Location", fontWeight = FontWeight.Bold)
                }
            } else if (donor.isNotified) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Waiting...", fontSize = 13.sp)
                    }
                    IconButton(onClick = {}, modifier = Modifier.background(Color(0xFFE5E7EB), RoundedCornerShape(12.dp))) {
                        Icon(Icons.Outlined.Phone, contentDescription = "Call", tint = Color.Black)
                    }
                    IconButton(onClick = {}, modifier = Modifier.background(Color(0xFFE5E7EB), RoundedCornerShape(12.dp))) {
                        Icon(Icons.Outlined.Chat, contentDescription = "Chat", tint = Color.Black)
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {},
                        modifier = Modifier.weight(1f).background(aiGradient, RoundedCornerShape(12.dp)),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Request Blood", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    IconButton(onClick = {}, modifier = Modifier.background(Color(0xFFE5E7EB), RoundedCornerShape(12.dp))) {
                        Icon(Icons.Outlined.Phone, contentDescription = "Call", tint = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(70.dp)) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.Center, lineHeight = 12.sp)
    }
}

@Composable
fun BloodBankSuggestionCard(aiGradient: Brush) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)), // Light Blue
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Domain, contentDescription = null, tint = Color(0xFF1976D2), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI Suggestion: Nearest Blood Bank", fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Top donors are currently unavailable. City Central Blood Bank has O+ blood in stock.", fontSize = 13.sp, color = Color(0xFF374151))
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Contact Blood Bank (2.5 km)", fontWeight = FontWeight.Bold)
            }
        }
    }
}
