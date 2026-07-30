package com.anusha.blooodbridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.rounded.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.anusha.blooodbridge.ui.theme.BloodBridgeTheme
import com.anusha.blooodbridge.ui.screens.HomeScreen
import com.anusha.blooodbridge.ui.screens.EmergencyRequestScreen
import com.anusha.blooodbridge.ui.screens.AiPredictionScreen
import com.anusha.blooodbridge.ui.screens.ServicesScreen
import com.anusha.blooodbridge.ui.screens.PlaceholderScreen
import com.anusha.blooodbridge.ui.screens.FindDonorsScreen
import com.anusha.blooodbridge.ui.screens.DonateBloodScreen
import com.anusha.blooodbridge.ui.screens.HospitalsScreen
import com.anusha.blooodbridge.ui.screens.RewardsScreen
import com.anusha.blooodbridge.ui.screens.AiMatchingScreen
import com.anusha.blooodbridge.ui.screens.RequestTrackingScreen
import com.anusha.blooodbridge.ui.screens.ActivityScreen
import com.anusha.blooodbridge.ui.screens.SearchScreen
import com.anusha.blooodbridge.ui.screens.ProfileScreen
import com.anusha.blooodbridge.ui.screens.EditProfileScreen
import com.anusha.blooodbridge.ui.screens.UpdateHealthScreen
import com.anusha.blooodbridge.ui.screens.DonationReminderScreen
import com.anusha.blooodbridge.ui.screens.LoginScreen
import com.anusha.blooodbridge.ui.screens.OnboardingScreen
import com.anusha.blooodbridge.ui.screens.BloodBankScreen
import com.anusha.blooodbridge.ui.screens.AppointmentBookingScreen
import com.anusha.blooodbridge.ui.screens.ReceiverRegistrationScreen
import com.anusha.blooodbridge.ui.screens.HealthReportScreen
import com.anusha.blooodbridge.ui.screens.GpsNavigationScreen
import com.anusha.blooodbridge.ui.screens.DonationHistoryScreen
import com.anusha.blooodbridge.ui.screens.MultilingualScreen
import com.anusha.blooodbridge.ui.screens.RareBloodAlertsScreen
import com.anusha.blooodbridge.ui.screens.TrustScoreScreen
import com.anusha.blooodbridge.ui.screens.AiPredictionScreen
import com.anusha.blooodbridge.ui.screens.BloodInventoryScreen
import com.anusha.blooodbridge.ui.screens.DoctorPortalScreen
import com.anusha.blooodbridge.ui.screens.FindDoctorsScreen
import com.anusha.blooodbridge.ui.screens.NearbyAvailabilityScreen
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BloodBridgeTheme {
                BloodBridgeApp()
            }
        }
    }
}

@Composable
fun BloodBridgeApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    val auth = FirebaseAuth.getInstance()
    val startDestination = remember {
        if (auth.currentUser != null) "home" else "onboarding"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            val mainRoutes = listOf("home", "search", "services", "activity", "profile")
            if (currentRoute in mainRoutes) {
                CustomBottomNavigation(currentRoute = currentRoute, onNavigateToRoute = { route ->
                    navController.navigate(route) {
                        popUpTo("home") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                })
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Onboarding & Auth
            composable("onboarding") { 
                OnboardingScreen(onFinish = { 
                    navController.navigate("login") {
                        popUpTo("onboarding") { inclusive = true }
                    } 
                }) 
            }
            composable("login") { 
                LoginScreen(onLoginSuccess = { 
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    } 
                }) 
            }

            // Main Bottom Nav Routes
            composable("home") { HomeScreen(navController) }
            composable("search") { SearchScreen(navController) }
            composable("services") { ServicesScreen(navController) }
            composable("activity") { ActivityScreen(navController) }
            composable("profile") { ProfileScreen(navController) }
            composable("edit_profile") { EditProfileScreen(navController) }
            composable("update_health") { UpdateHealthScreen(navController) }

            // Existing Screens
            composable("find_donors") { FindDonorsScreen(navController) }
            composable("donate_blood") { DonateBloodScreen(navController) }
            composable("hospitals") { HospitalsScreen(navController) }
            composable("rewards") { RewardsScreen(navController) }

            // Placeholder Features
            composable("register_receiver") { ReceiverRegistrationScreen(navController) }
            composable("ai_matching") { AiMatchingScreen(navController) }
            composable("ai_prediction") { AiPredictionScreen(navController) }
            composable("emergency_request") { EmergencyRequestScreen(navController) }
            composable("emergency_sos") { PlaceholderScreen("Emergency SOS") { navController.popBackStack() } }
            composable("donation_history") { DonationHistoryScreen(navController) }
            composable("donation_reminder") { DonationReminderScreen(navController) }
            composable("gps_navigation") { GpsNavigationScreen(navController) }
            composable("rare_blood_alerts") { RareBloodAlertsScreen(navController) }
            composable("appointment_booking") { AppointmentBookingScreen(navController) }
            composable("health_reports") { HealthReportScreen(navController) }
            composable("multilingual_support") { MultilingualScreen(navController) }
            composable("request_tracking") { RequestTrackingScreen(navController) }
            composable("blood_inventory") { BloodInventoryScreen(navController) }
            composable("trust_score") { TrustScoreScreen(navController) }
            composable("ai_prediction") { AiPredictionScreen(navController) }
            composable("ambulance_booking") { PlaceholderScreen("Ambulance Booking") { navController.popBackStack() } }
            composable("blood_bank") { BloodBankScreen(navController) }
            
            // New Redesigned Features
            composable("find_doctors") { FindDoctorsScreen(navController) }
            composable("doctor_portal") { DoctorPortalScreen(navController) }
            composable("nearby_availability") { NearbyAvailabilityScreen(navController) }
            
            // Fallback for placeholder
            composable("placeholder") { PlaceholderScreen("Feature") { navController.popBackStack() } }
        }
    }
}

@Composable
fun CustomBottomNavigation(currentRoute: String, onNavigateToRoute: (String) -> Unit) {
    BottomAppBar(
        containerColor = Color.White,
        contentColor = Color(0xFF111827),
        tonalElevation = 8.dp,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val homeColor = Color(0xFF2563EB)
            val searchColor = Color(0xFF06B6D4)
            val servicesColor = Color(0xFF7C3AED)
            val activityColor = Color(0xFFF97316)
            val profileColor = Color(0xFF10B981)

            BottomNavItem(icon = Icons.Rounded.Home, label = "Home", activeColor = homeColor, isSelected = currentRoute == "home", onClick = { onNavigateToRoute("home") })
            BottomNavItem(icon = Icons.Rounded.Search, label = "Search", activeColor = searchColor, isSelected = currentRoute == "search", onClick = { onNavigateToRoute("search") })
            BottomNavItem(icon = Icons.Rounded.MedicalServices, label = "Services", activeColor = servicesColor, isSelected = currentRoute == "services", onClick = { onNavigateToRoute("services") })
            BottomNavItem(icon = Icons.Rounded.Analytics, label = "Activity", activeColor = activityColor, isSelected = currentRoute == "activity", onClick = { onNavigateToRoute("activity") })
            BottomNavItem(icon = Icons.Rounded.Person, label = "Profile", activeColor = profileColor, isSelected = currentRoute == "profile", onClick = { onNavigateToRoute("profile") })
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    activeColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(targetValue = if (isSelected) 1.1f else 1.0f, animationSpec = tween(300))

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
            .scale(scale)
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .background(activeColor.copy(alpha = 0.15f), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(26.dp),
                    tint = activeColor
                )
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF9CA3AF), // Medium gray
                modifier = Modifier.size(24.dp).padding(vertical = 4.dp)
            )
        }

    }
}


@Composable
fun BottomNavItemWithBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, badgeCount: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color(0xFFD32F2F) else Color.Gray,
                modifier = Modifier.size(24.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-4).dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color.Red),
                contentAlignment = Alignment.Center
            ) {
                Text(badgeCount, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (isSelected) Color.White else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
