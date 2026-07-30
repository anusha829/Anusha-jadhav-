package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class HospitalInfo(
    val name: String,
    val type: String,
    val emergencyServices: Boolean,
    val icuAvailable: Boolean,
    val bloodBank: Boolean,
    val contact: String,
    val distance: String,
    val operatingHours: String,
    val rating: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HospitalsScreen(navController: NavController) {
    val primaryGreen = Color(0xFF10B981)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filters = listOf("All", "Government", "Private", "Emergency", "Blood Bank")
    
    val allHospitals = listOf(
        HospitalInfo("City General Hospital", "Government", true, true, true, "+1 123 456 7890", "2.4 km", "24/7", 4.5),
        HospitalInfo("Metro Life Care", "Private", true, true, false, "+1 987 654 3210", "4.1 km", "24/7", 4.8),
        HospitalInfo("Sunshine Clinic", "Private", false, false, false, "+1 555 123 4567", "1.2 km", "9 AM - 9 PM", 4.2),
        HospitalInfo("National Trauma Center", "Government", true, true, true, "+1 444 555 6666", "7.5 km", "24/7", 4.9)
    )

    val filteredHospitals = allHospitals.filter {
        val matchesFilter = when (selectedFilter) {
            "Government" -> it.type == "Government"
            "Private" -> it.type == "Private"
            "Emergency" -> it.emergencyServices
            "Blood Bank" -> it.bloodBank
            else -> true
        }
        val matchesSearch = it.name.contains(searchQuery, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hospital Network", fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundWhite)
            )
        },
        containerColor = backgroundWhite
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search hospitals, clinics...", color = textGray) },
                leadingIcon = { Icon(Icons.Default.Search, tint = primaryGreen, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp))
                    .background(Color.White, RoundedCornerShape(16.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )
            
            // Facility Filters
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    val isSelected = filter == selectedFilter
                    Surface(
                        color = if (isSelected) primaryGreen else Color.White,
                        shape = RoundedCornerShape(20.dp),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.clickable { selectedFilter = filter }
                    ) {
                        Text(
                            text = filter,
                            color = if (isSelected) Color.White else textDark,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hospitals List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredHospitals) { hospital ->
                    HospitalCard(hospital = hospital, primaryGreen = primaryGreen, textDark = textDark, textGray = textGray)
                }
            }
        }
    }
}

@Composable
fun HospitalCard(hospital: HospitalInfo, primaryGreen: Color, textDark: Color, textGray: Color) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(primaryGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null, tint = primaryGreen, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(hospital.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(hospital.type, fontSize = 12.sp, color = textGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(hospital.rating.toString(), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = textDark)
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = textGray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(hospital.operatingHours, fontSize = 12.sp, color = textGray)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Facility Tags
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hospital.emergencyServices) {
                    FacilityTag("Emergency", Color(0xFFEF4444))
                }
                if (hospital.icuAvailable) {
                    FacilityTag("ICU", Color(0xFFF59E0B))
                }
                if (hospital.bloodBank) {
                    FacilityTag("Blood Bank", Color(0xFF3B82F6))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color(0xFFF3F4F6))
            Spacer(modifier = Modifier.height(16.dp))
            
            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = textGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(hospital.distance, fontSize = 14.sp, color = textGray, fontWeight = FontWeight.Medium)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { /* Call */ },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF3F4F6), CircleShape)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "Call", tint = primaryGreen, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { /* Directions */ },
                        modifier = Modifier
                            .size(36.dp)
                            .background(primaryGreen, CircleShape)
                    ) {
                        Icon(Icons.Default.Directions, contentDescription = "Directions", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun FacilityTag(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Text(
            text = text,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
