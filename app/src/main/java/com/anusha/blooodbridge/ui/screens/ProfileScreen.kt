package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// Minimalist Color Palette (Avoiding Heavy Reds)
private val BackgroundWhite = Color(0xFFF8F9FA)
private val CardWhite = Color.White
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)

private val SoftBlue = Color(0xFF2196F3)
private val SoftTeal = Color(0xFF00BCD4)
private val SoftPurple = Color(0xFF7B1FA2)
private val VerifiedGreen = Color(0xFF4CAF50)

data class UserProfile(
    val displayName: String = "",
    val gender: String = "Not Specified",
    val age: String = "Not Specified",
    val location: String = "Not Specified",
    val bloodGroup: String = "--",
    val trustScore: String = "--",
    val currentCondition: String = "Not Specified",
    val medicalHistory: String = "Not Specified",
    val allergies: String = "Not Specified",
    val chronicDiseases: String = "Not Specified",
    val currentMedications: String = "Not Specified",
    val lastDonation: String = "N/A",
    val nextEligible: String = "N/A",
    val totalDonations: String = "0 Units",
    val hbLevel: String = "--",
    val platelets: String = "--",
    val bloodPressure: String = "--",
    val weight: String = "Not Specified",
    val eligibleToDonate: Boolean = false,
    val alcoholConsumption: String = "Not Specified",
    val smokingHabit: String = "Not Specified",
    val regularExercise: String = "Not Specified",
    val dietPreference: String = "Not Specified",
    val sleepPattern: String = "Not Specified",
    val emergencyContact: String = "Not Specified",
    val preferredRadius: String = "Not Specified",
    val availableForUrgent: Boolean = false,
    val testReportHb: String = "",
    val testReportBloodGroup: String = "",
    val testReportBp: String = "",
    val testReportHiv: String = "",
    val testReportHbsag: String = "",
    val testReportHcv: String = "",
    val testReportMalaria: String = "",
    val testReportWeight: String = "",
    val testReportTemp: String = "",
    val testReportLastDonation: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()

    LaunchedEffect(Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            try {
                val doc = firestore.collection("users").document(currentUser.uid).get().await()
                if (doc.exists()) {
                    userProfile = UserProfile(
                        displayName = doc.getString("displayName") ?: "User Name",
                        gender = doc.getString("gender") ?: "Not Specified",
                        age = doc.getString("age") ?: "Not Specified",
                        location = doc.getString("location") ?: "Not Specified",
                        bloodGroup = doc.getString("bloodGroup") ?: "--",
                        trustScore = doc.getString("trustScore") ?: "--",
                        currentCondition = doc.getString("currentCondition") ?: "Not Specified",
                        medicalHistory = doc.getString("medicalHistory") ?: "Not Specified",
                        allergies = doc.getString("allergies") ?: "Not Specified",
                        chronicDiseases = doc.getString("chronicDiseases") ?: "Not Specified",
                        currentMedications = doc.getString("currentMedications") ?: "Not Specified",
                        lastDonation = doc.getString("lastDonation") ?: "N/A",
                        nextEligible = doc.getString("nextEligible") ?: "N/A",
                        totalDonations = doc.getString("totalDonations") ?: "0 Units",
                        hbLevel = doc.getString("hbLevel") ?: "--",
                        platelets = doc.getString("platelets") ?: "--",
                        bloodPressure = doc.getString("bloodPressure") ?: "--",
                        weight = doc.getString("weight") ?: "Not Specified",
                        eligibleToDonate = doc.getBoolean("eligibleToDonate") ?: false,
                        alcoholConsumption = doc.getString("alcoholConsumption") ?: "Not Specified",
                        smokingHabit = doc.getString("smokingHabit") ?: "Not Specified",
                        regularExercise = doc.getString("regularExercise") ?: "Not Specified",
                        dietPreference = doc.getString("dietPreference") ?: "Not Specified",
                        sleepPattern = doc.getString("sleepPattern") ?: "Not Specified",
                        emergencyContact = doc.getString("emergencyContact") ?: "Not Specified",
                        preferredRadius = doc.getString("preferredRadius") ?: "Not Specified",
                        availableForUrgent = doc.getBoolean("availableForUrgent") ?: false,
                        testReportHb = doc.getString("testReportHb") ?: "",
                        testReportBloodGroup = doc.getString("testReportBloodGroup") ?: "",
                        testReportBp = doc.getString("testReportBp") ?: "",
                        testReportHiv = doc.getString("testReportHiv") ?: "",
                        testReportHbsag = doc.getString("testReportHbsag") ?: "",
                        testReportHcv = doc.getString("testReportHcv") ?: "",
                        testReportMalaria = doc.getString("testReportMalaria") ?: "",
                        testReportWeight = doc.getString("testReportWeight") ?: "",
                        testReportTemp = doc.getString("testReportTemp") ?: "",
                        testReportLastDonation = doc.getString("testReportLastDonation") ?: ""
                    )
                } else {
                    userProfile = UserProfile(displayName = currentUser.displayName ?: "User Name")
                }
            } catch (e: Exception) {
                userProfile = UserProfile(displayName = currentUser.displayName ?: "User Name")
            }
        }
        isLoading = false
    }

    val backgroundBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE1F5FE)))
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrush)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Profile", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = TextDark) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SoftBlue)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    userProfile?.let { profile ->
                        item { TopProfileCard(profile) }
                        item { HealthInformationSection(profile) }
                        item { DonationDetailsSection(profile) }
                        item { BloodHealthParametersSection(profile) }
                        item { LifestyleEligibilitySection(profile) }
                        item { EmergencyInformationSection(profile) }
                        item { ActionButtonsSection(navController) }
                    }
                }
            }
        }
    }
}

@Composable
fun TopProfileCard(profile: UserProfile) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(profile.displayName, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = TextDark)
                Spacer(modifier = Modifier.width(8.dp))
                // Verified Badge
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(CardWhite, CircleShape)
                        .padding(2.dp)
                        .background(VerifiedGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = "Verified", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text("${profile.age} • ${profile.gender} • ${profile.location}", fontSize = 14.sp, color = TextGray)
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProfileStatBadge("Blood Group", profile.bloodGroup, SoftBlue)
                ProfileStatBadge("Trust Score", profile.trustScore, SoftPurple)
            }
        }
    }
}

@Composable
fun ProfileStatBadge(label: String, value: String, accentColor: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(accentColor.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = accentColor)
        Text(label, fontSize = 10.sp, color = TextGray)
    }
}

@Composable
fun HealthInformationSection(profile: UserProfile) {
    SectionContainer(title = "Health Information", icon = Icons.Rounded.MedicalInformation, tint = SoftBlue) {
        InfoRow("Current Condition", profile.currentCondition)
        InfoRow("Medical History", profile.medicalHistory)
        InfoRow("Allergies", profile.allergies)
        InfoRow("Chronic Diseases", profile.chronicDiseases)
        InfoRow("Current Medications", profile.currentMedications)
    }
}

@Composable
fun DonationDetailsSection(profile: UserProfile) {
    SectionContainer(title = "Donation Details", icon = Icons.Rounded.Favorite, tint = SoftPurple) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Last Donation", fontSize = 12.sp, color = TextGray)
                Text(profile.lastDonation, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Next Eligible", fontSize = 12.sp, color = TextGray)
                Text(profile.nextEligible, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftTeal)
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("Total", fontSize = 12.sp, color = TextGray)
                Text(profile.totalDonations, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SoftPurple)
            }
        }
    }
}

@Composable
fun BloodHealthParametersSection(profile: UserProfile) {
    SectionContainer(title = "Blood Health Parameters", icon = Icons.Rounded.MonitorHeart, tint = SoftTeal) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("Hb Level", profile.hbLevel, "g/dL", Modifier.weight(1f))
            MetricCard("Platelets", profile.platelets, "k/uL", Modifier.weight(1f))
            MetricCard("Pressure", profile.bloodPressure, "mmHg", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            InfoRow("Weight", profile.weight)
            Row(verticalAlignment = Alignment.CenterVertically) {
                val color = if (profile.eligibleToDonate) VerifiedGreen else Color.Red
                val text = if (profile.eligibleToDonate) "Eligible to Donate" else "Not Eligible"
                Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = color)
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFFF8F9FA), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(title, fontSize = 10.sp, color = TextGray)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
            Text(" $unit", fontSize = 10.sp, color = TextGray, modifier = Modifier.padding(bottom = 2.dp))
        }
    }
}

@Composable
fun LifestyleEligibilitySection(profile: UserProfile) {
    SectionContainer(title = "Lifestyle & Eligibility", icon = Icons.Rounded.DirectionsRun, tint = SoftBlue) {
        LifestyleRow(Icons.Rounded.LocalBar, "Alcohol Consumption", profile.alcoholConsumption)
        LifestyleRow(Icons.Rounded.SmokingRooms, "Smoking Habit", profile.smokingHabit)
        LifestyleRow(Icons.Rounded.FitnessCenter, "Regular Exercise", profile.regularExercise)
        LifestyleRow(Icons.Rounded.Restaurant, "Diet Preference", profile.dietPreference)
        LifestyleRow(Icons.Rounded.Bedtime, "Sleep Pattern", profile.sleepPattern)
    }
}

@Composable
fun LifestyleRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = TextGray, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, fontSize = 13.sp, color = TextDark)
        }
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = SoftTeal)
    }
}

@Composable
fun EmergencyInformationSection(profile: UserProfile) {
    var availableForUrgent by remember { mutableStateOf(profile.availableForUrgent) }
    
    SectionContainer(title = "Emergency Information", icon = Icons.Rounded.WarningAmber, tint = SoftPurple) {
        InfoRow("Emergency Contact", profile.emergencyContact)
        InfoRow("Preferred Radius", profile.preferredRadius)
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth().background(SoftPurple.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Urgent Requests", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = TextDark)
                Text("Allow hospitals to contact you for emergency matching.", fontSize = 11.sp, color = TextGray, lineHeight = 14.sp)
            }
            Switch(
                checked = availableForUrgent,
                onCheckedChange = { availableForUrgent = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SoftPurple)
            )
        }
    }
}

@Composable
fun ActionButtonsSection(navController: NavController) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = { navController.navigate("edit_profile") },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SoftBlue)
        ) {
            Text("Edit Profile", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { navController.navigate("update_health") },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SoftTeal),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftTeal)
            ) {
                Text("Update Health", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            
            OutlinedButton(
                onClick = { navController.navigate("health_reports") },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SoftPurple),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftPurple)
            ) {
                Text("Health Report", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// Reusable Components

@Composable
fun SectionContainer(title: String, icon: ImageVector, tint: Color, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(28.dp).background(tint.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextDark)
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = TextGray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextDark, textAlign = TextAlign.End, modifier = Modifier.weight(1f).padding(start = 16.dp))
    }
}
