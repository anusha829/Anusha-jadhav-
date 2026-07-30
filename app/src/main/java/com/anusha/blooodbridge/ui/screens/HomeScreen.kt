package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

// Colors
private val PrimaryRed = Color(0xFFE85D5D)
private val Coral = Color(0xFFFF7F50)
private val LightPink = Color(0xFFFFF0F0)
private val BackgroundWhite = Color(0xFFFAFAFA)
private val CardWhite = Color.White
private val SubtleGray = Color(0xFFF5F5F5)
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val scrollState = rememberScrollState()

    val backgroundBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE1F5FE)))
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrush)) {
        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                TopAppBarSection()
            
            Spacer(modifier = Modifier.height(20.dp))
            SearchBarSection(navController)
            
            Spacer(modifier = Modifier.height(24.dp))
            EmergencyBanner(navController)
            
            Spacer(modifier = Modifier.height(24.dp))
            AIMatchPremiumCard(navController)
            
            Spacer(modifier = Modifier.height(24.dp))
            QuickServicesGrid(navController)
            
            Spacer(modifier = Modifier.height(24.dp))
            LiveBloodAvailabilityCard(navController)
            
            Spacer(modifier = Modifier.height(24.dp))
            NearbyDonorsSection(navController)
            
            Spacer(modifier = Modifier.height(24.dp))
            RareBloodAlertsSection(navController)
            
            Spacer(modifier = Modifier.height(24.dp))
            DonationStatisticsSection()
            
        }
    }
}
}

@Composable
fun TopAppBarSection() {
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    val displayName = currentUser?.displayName ?: "User"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Profile Avatar Placeholder
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(LightPink),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = "Profile", tint = PrimaryRed)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Good Morning,",
                    fontSize = 12.sp,
                    color = TextGray
                )
                Text(
                    text = displayName,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = TextDark
                )
            }
        }
        
        // Notification Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(CardWhite, CircleShape)
                .shadow(2.dp, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsNone,
                contentDescription = "Notifications",
                tint = TextDark,
                modifier = Modifier.size(24.dp)
            )
            // Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-6).dp, y = 6.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(PrimaryRed)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBarSection(navController: NavController) {
    var searchQuery by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }

    OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .background(CardWhite, RoundedCornerShape(16.dp)),
        placeholder = { Text("Search blood, donors, hospitals...", color = TextGray, fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search", tint = TextGray) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
        ),
        shape = RoundedCornerShape(16.dp),
        singleLine = true
    )
}

@Composable
fun EmergencyBanner(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = PrimaryRed.copy(alpha = 0.4f), ambientColor = PrimaryRed.copy(alpha = 0.2f))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFE53935), Color(0xFFFF7F50))
                ),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Need Blood Urgently?",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Find verified donors nearby in seconds",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    navController.navigate("emergency_request") {
                        launchSingleTop = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Call, contentDescription = "Call", tint = PrimaryRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("SOS", color = PrimaryRed, fontWeight = FontWeight.ExtraBold)
            }
        }
        
        // Small Red Circular Emergency Badge
        Surface(
            color = Color(0xFFD50000),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-8).dp, y = 8.dp)
                .shadow(4.dp, CircleShape)
        ) {
            Text(
                "Emergency", 
                color = Color.White, 
                fontSize = 8.sp, 
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun QuickServicesGrid(navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        SectionTitle("Quick Services")
        Spacer(modifier = Modifier.height(16.dp))
        
        val services = listOf(
            ServiceItemData("Find Donor", Icons.Rounded.PersonSearch, "find_donors", Color(0xFF2563EB)),
            ServiceItemData("Request Blood", Icons.Rounded.Bloodtype, "request_tracking", Color(0xFFEF4444)),
            ServiceItemData("Doctors", Icons.Rounded.MedicalInformation, "find_doctors", Color(0xFF0288D1)),
            ServiceItemData("AI Match", Icons.Rounded.AutoAwesome, "ai_matching", Color(0xFF7B1FA2)),
            ServiceItemData("Hospitals", Icons.Rounded.LocalHospital, "hospitals", Color(0xFF10B981)),
            ServiceItemData("Blood Banks", Icons.Rounded.Domain, "blood_bank", Color(0xFF4F46E5)),
            ServiceItemData("Appointments", Icons.Rounded.CalendarToday, "appointment_booking", Color(0xFFF59E0B)),
            ServiceItemData("Health Report", Icons.Rounded.Description, "health_reports", Color(0xFF14B8A6))
        )

        for (i in 0..1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (j in 0..3) {
                    val index = i * 4 + j
                    if (index < services.size) {
                        ServiceItem(services[index], onClick = { navController.navigate(services[index].route) })
                    }
                }
            }
            if (i == 0) Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

data class ServiceItemData(val title: String, val icon: ImageVector, val route: String, val color: Color)

@Composable
fun ServiceItem(item: ServiceItemData, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(elevation = 2.dp, shape = CircleShape, ambientColor = item.color, spotColor = item.color)
                .clip(CircleShape)
                .background(item.color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(item.icon, contentDescription = item.title, tint = item.color, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            item.title,
            fontSize = 10.sp,
            color = TextDark,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            lineHeight = 12.sp
        )
    }
}

data class BloodAvailability(val group: String, val units: String, val status: String, val color: Color)

@Composable
fun LiveBloodAvailabilityCard(navController: NavController) {
    Column(modifier = Modifier.padding(start = 20.dp)) { // No end padding for scrollable row
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                SectionTitle("Blood Group Availability")
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { navController.navigate("blood_inventory") }) {
                Text("View All", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        val bloodData = listOf(
            BloodAvailability("O+", "320", "High", Color(0xFFC62828)),
            BloodAvailability("A+", "256", "High", Color(0xFFC62828)),
            BloodAvailability("B+", "180", "High", Color(0xFFC62828)),
            BloodAvailability("AB+", "98", "Good", Color(0xFF00838F)),
            BloodAvailability("O-", "45", "Medium", Color(0xFFFFA000)),
            BloodAvailability("A-", "30", "Medium", Color(0xFFFFA000)),
            BloodAvailability("B-", "22", "Low", Color(0xFFE53935)),
            BloodAvailability("AB-", "15", "Low", Color(0xFFE53935))
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(end = 20.dp)
        ) {
            items(bloodData.size) { index -> 
                BloodDropChip(bloodData[index]) 
            }
        }
    }
}

@Composable
fun BloodDropChip(data: BloodAvailability) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(data.group, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextDark)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(54.dp)
                .rotate(45f)
                .background(data.color, RoundedCornerShape(topStart = 0.dp, topEnd = 50.dp, bottomEnd = 50.dp, bottomStart = 50.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.rotate(-45f).offset(y = 3.dp)
            ) {
                Text(data.units, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Text("Units", color = Color.White, fontSize = 9.sp)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(data.status, fontSize = 12.sp, color = data.color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun NearbyDonorsSection(navController: NavController) {
    Column(modifier = Modifier.padding(start = 20.dp)) { // No end padding for scrollable row
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("Nearby Donors")
            Text("See All", fontSize = 12.sp, color = PrimaryRed, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clickable { navController.navigate("find_donors") })
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(3) {
                DonorCard(
                    name = listOf("Sarah Connor", "Michael Scott", "Elena Gilbert")[it],
                    group = listOf("O+", "B-", "A+")[it],
                    distance = listOf("1.2 km away", "2.5 km away", "3.0 km away")[it]
                )
            }
            item { Spacer(modifier = Modifier.width(4.dp)) } // End padding
        }
    }
}

@Composable
fun DonorCard(name: String, group: String, distance: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(220.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.size(40.dp).background(SubtleGray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = TextGray)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = TextDark)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Verified Donor", fontSize = 10.sp, color = Color(0xFF4CAF50))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.background(PrimaryRed, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(group, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(distance, fontSize = 10.sp, color = TextGray)
                }
                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed.copy(alpha = 0.1f), contentColor = PrimaryRed),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("Contact", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun RareBloodAlertsSection(navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        SectionTitle("Rare Blood Alerts")
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            colors = CardDefaults.cardColors(containerColor = LightPink),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, PrimaryRed.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).background(CardWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = PrimaryRed, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("O- Blood Needed", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = TextDark)
                    Text("City General Hospital • High Priority", fontSize = 11.sp, color = TextGray)
                }
                Button(
                    onClick = { navController.navigate("rare_blood_alerts") },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Join Alert", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun DonationStatisticsSection() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        SectionTitle("Your Impact")
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatItem(modifier = Modifier.weight(1f), value = "4", label = "Donations", icon = Icons.Default.Favorite, color = PrimaryRed)
            StatItem(modifier = Modifier.weight(1f), value = "12", label = "Lives Saved", icon = Icons.Default.AccessibilityNew, color = Coral)
            StatItem(modifier = Modifier.weight(1f), value = "850", label = "Points", icon = Icons.Default.Stars, color = Color(0xFFFFB300))
        }
    }
}

@Composable
fun StatItem(modifier: Modifier, value: String, label: String, icon: ImageVector, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.height(100.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
            Text(label, fontSize = 10.sp, color = TextGray)
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        color = TextDark
    )
}

@Composable
fun AIMatchPremiumCard(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF673AB7).copy(alpha = 0.5f), ambientColor = Color(0xFF673AB7).copy(alpha = 0.3f))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF673AB7), Color(0xFF2196F3))
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { navController.navigate("ai_matching") }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Smart Match", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Find the perfect donor instantly using AI based on compatibility, location, and health.", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }
    }
}
