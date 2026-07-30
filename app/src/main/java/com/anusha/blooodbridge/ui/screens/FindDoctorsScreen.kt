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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class FindDoctorInfo(
    val name: String,
    val qualifications: String,
    val specialty: String,
    val experience: String,
    val hospitalName: String,
    val rating: Double,
    val reviews: Int,
    val distance: String,
    val fee: String,
    val status: String // "Available Today", "Busy", "Offline"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindDoctorsScreen(navController: NavController) {
    val primaryBlue = Color(0xFF1E88E5)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)

    var searchQuery by remember { mutableStateOf("") }
    var selectedSpecialty by remember { mutableStateOf("All") }

    val specialties = listOf(
        "All", "Cardiologist", "Neurologist", "Orthopedic", 
        "Pediatrician", "Gynecologist", "Dermatologist", 
        "ENT", "General Physician"
    )
    
    val allDoctors = listOf(
        FindDoctorInfo(
            "Dr. R. Anjani Kumar", "MBBS, MS (Ortho)", "Orthopedic", "15 Years", 
            "Malla Reddy Narayana Hospital", 4.8, 150, "3.2 km", "₹600", "Available Today"
        ),
        FindDoctorInfo(
            "Dr. Prakash Ajmera", "MBBS, MD, DM", "Cardiologist", "18 Years", 
            "Malla Reddy Narayana Hospital", 4.9, 210, "3.2 km", "₹800", "Busy"
        ),
        FindDoctorInfo(
            "Dr. Venumadhav Bodla", "MBBS, MS", "Orthopedic", "12 Years", 
            "Malla Reddy Narayana Hospital", 4.7, 95, "3.2 km", "₹500", "Available Today"
        ),
        FindDoctorInfo(
            "Dr. P.S. Gautam", "MBBS, MD, DM", "Cardiologist", "20 Years", 
            "Malla Reddy Narayana Hospital", 4.9, 320, "3.2 km", "₹850", "Offline"
        ),
        FindDoctorInfo(
            "Dr. B. Suman Kumar", "MBBS, MS", "Orthopedic", "10 Years", 
            "Malla Reddy Narayana Hospital", 4.6, 80, "3.2 km", "₹500", "Available Today"
        ),
        FindDoctorInfo(
            "Dr. M. Sudhakara Rao", "MBBS, MD", "Cardiologist", "14 Years", 
            "Malla Reddy Narayana Hospital", 4.8, 175, "3.2 km", "₹700", "Available Today"
        )
    )

    val filteredDoctors = allDoctors.filter {
        val matchesSpecialty = selectedSpecialty == "All" || it.specialty == selectedSpecialty
        val matchesSearch = it.name.contains(searchQuery, ignoreCase = true) || 
                            it.specialty.contains(searchQuery, ignoreCase = true) ||
                            it.hospitalName.contains(searchQuery, ignoreCase = true)
        matchesSpecialty && matchesSearch
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Doctors", fontWeight = FontWeight.Bold, color = textDark) },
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
                placeholder = { Text("Search doctor, specialty, hospital...", color = textGray) },
                leadingIcon = { Icon(Icons.Default.Search, tint = primaryBlue, contentDescription = null) },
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
            
            // Specialties Filter
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(specialties) { specialty ->
                    val isSelected = specialty == selectedSpecialty
                    Surface(
                        color = if (isSelected) primaryBlue else Color.White,
                        shape = RoundedCornerShape(20.dp),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.clickable { selectedSpecialty = specialty }
                    ) {
                        Text(
                            text = specialty,
                            color = if (isSelected) Color.White else textDark,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Doctors List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredDoctors) { doctor ->
                    FindDoctorCard(doctor = doctor, primaryBlue = primaryBlue, textDark = textDark, textGray = textGray)
                }
            }
        }
    }
}

@Composable
fun FindDoctorCard(doctor: FindDoctorInfo, primaryBlue: Color, textDark: Color, textGray: Color) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color(0xFFF3F4F6), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(36.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(doctor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textDark)
                    Text(doctor.qualifications, fontSize = 12.sp, color = textGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(doctor.specialty, fontSize = 14.sp, color = primaryBlue, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(doctor.rating.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textDark)
                    }
                    Text("(${doctor.reviews})", fontSize = 12.sp, color = textGray)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color(0xFFF3F4F6))
            Spacer(modifier = Modifier.height(12.dp))
            
            // Meta Info Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FindInfoItem(icon = Icons.Default.WorkOutline, title = "Experience", value = doctor.experience, color = textGray)
                FindInfoItem(icon = Icons.Default.Payments, title = "Fee", value = doctor.fee, color = textGray)
                FindInfoItem(icon = Icons.Default.LocationOn, title = "Distance", value = doctor.distance, color = textGray)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Hospital & Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null, tint = textGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(doctor.hospitalName, fontSize = 13.sp, color = textDark, fontWeight = FontWeight.Medium)
                }
                
                val statusColor = when (doctor.status) {
                    "Available Today" -> Color(0xFF4CAF50)
                    "Busy" -> Color(0xFFF59E0B)
                    else -> Color(0xFF9E9E9E)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        doctor.status,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { /* Call */ },
                    modifier = Modifier.size(40.dp).background(Color(0xFFF3F4F6), RoundedCornerShape(8.dp))
                ) {
                    Icon(Icons.Default.Phone, contentDescription = "Call", tint = primaryBlue, modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = { /* Directions */ },
                    modifier = Modifier.size(40.dp).background(Color(0xFFF3F4F6), RoundedCornerShape(8.dp))
                ) {
                    Icon(Icons.Default.Directions, contentDescription = "Directions", tint = primaryBlue, modifier = Modifier.size(20.dp))
                }
                OutlinedButton(
                    onClick = { /* View Profile */ },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, primaryBlue),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Profile", color = primaryBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { /* Book */ },
                    modifier = Modifier.weight(1.2f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Book", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FindInfoItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(title, fontSize = 11.sp, color = color)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
