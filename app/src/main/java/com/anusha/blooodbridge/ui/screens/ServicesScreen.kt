package com.anusha.blooodbridge.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// Core Colors
private val BackgroundWhite = Color(0xFFF8F9FA)
private val PrimaryRed = Color(0xFFE53935)
private val CardWhite = Color.White
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)
private val IconBgLight = Color(0xFFFFEBEE) // Very light red for icon backgrounds

data class ServiceData(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
    val gradient: List<Color>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    
    val allServices = remember {
        listOf(
            ServiceData("Donor Health Profile", "Complete medical history and eligibility", Icons.Rounded.HealthAndSafety, "donate_blood", listOf(Color(0xFF2196F3), Color(0xFF00BCD4))),
            ServiceData("Receiver Registration", "Register patients needing blood", Icons.Rounded.HowToReg, "register_receiver", listOf(Color(0xFFE53935), Color(0xFF1E88E5))),
            ServiceData("Doctor Portal", "Doctor login and practice management", Icons.Rounded.MedicalInformation, "doctor_portal", listOf(Color(0xFF1976D2), Color(0xFF42A5F5))),
            ServiceData("Hospital Network", "Search and navigate to nearby hospitals", Icons.Rounded.LocalHospital, "hospitals", listOf(Color(0xFF388E3C), Color(0xFF66BB6A))),
            ServiceData("Nearby Availability", "Live availability of donors, banks & hospitals", Icons.Rounded.Map, "nearby_availability", listOf(Color(0xFF7B1FA2), Color(0xFFAB47BC))),
            ServiceData("Verified Donors", "Browse authenticated donors nearby", Icons.Rounded.VerifiedUser, "find_donors", listOf(Color(0xFF388E3C), Color(0xFF81C784))),
            ServiceData("Donation History", "View past donation records and dates", Icons.Rounded.ManageHistory, "donation_history", listOf(Color(0xFFD32F2F), Color(0xFFFF9800))),
            ServiceData("Digital Health Report", "Access medical reports and screening", Icons.Rounded.Summarize, "health_reports", listOf(Color(0xFF00796B), Color(0xFF4DB6AC))),
            ServiceData("Rewards System", "Earn points for successful donations", Icons.Rounded.CardGiftcard, "rewards", listOf(Color(0xFFF57C00), Color(0xFFFFD54F))),
            ServiceData("Language Support", "Switch between multiple languages", Icons.Rounded.Language, "multilingual_support", listOf(Color(0xFF7B1FA2), Color(0xFF1976D2))),
            ServiceData("Rare Blood Alerts", "Get notified of rare blood requests", Icons.Rounded.NotificationImportant, "rare_blood_alerts", listOf(Color(0xFFC62828), Color(0xFFEF5350))),
            ServiceData("Blood Inventory", "Live blood stock availability", Icons.Rounded.Inventory, "blood_inventory", listOf(Color(0xFF303F9F), Color(0xFFD32F2F))),
            ServiceData("Donor Trust Score", "Community feedback and ratings", Icons.Rounded.WorkspacePremium, "trust_score", listOf(Color(0xFF512DA8), Color(0xFFFFC107))),
            ServiceData("AI Blood Prediction", "Predict blood demand and shortages", Icons.Rounded.Memory, "ai_prediction", listOf(Color(0xFF7B1FA2), Color(0xFF00BCD4))),
            ServiceData("Donation Reminder", "Intelligent next-donation reminders", Icons.Rounded.EditCalendar, "donation_reminder", listOf(Color(0xFFE64A19), Color(0xFFE53935)))
        )
    }

    val filteredServices = allServices.filter {
        it.title.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true)
    }

    val backgroundBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE1F5FE)))
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrush)) {
        Scaffold(
            containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Text(
                    text = "Services",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Access all BloodBridge services in one place",
                    fontSize = 14.sp,
                    color = TextGray
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .background(CardWhite, RoundedCornerShape(16.dp)),
                    placeholder = { Text("Search services...", color = TextGray) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search", tint = PrimaryRed) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        disabledContainerColor = CardWhite,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            }
            
            // Grid of Services
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(500)),
                exit = fadeOut(animationSpec = tween(500))
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredServices) { service ->
                        ServiceCard(service = service) {
                            navController.navigate(service.route)
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun ServiceCard(service: ServiceData, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Gradient Icon Box
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(4.dp, RoundedCornerShape(14.dp), spotColor = service.gradient.first().copy(alpha = 0.5f), ambientColor = service.gradient.first().copy(alpha = 0.2f))
                    .background(
                        brush = Brush.linearGradient(service.gradient),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = service.icon,
                    contentDescription = service.title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Text Content
            Text(
                text = service.title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = service.description,
                fontSize = 11.sp,
                color = TextGray,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Bottom row indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(service.gradient.first().copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "View",
                        tint = service.gradient.first(),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
