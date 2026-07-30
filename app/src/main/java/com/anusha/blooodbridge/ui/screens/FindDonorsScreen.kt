package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class Donor(val name: String, val bloodGroup: String, val location: String, val distance: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindDonorsScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    
    val donors = listOf(
        Donor("Alex Johnson", "O+", "Downtown City", "1.2 km"),
        Donor("Maria Garcia", "A-", "Westside Clinic", "2.5 km"),
        Donor("Rahul Sharma", "B+", "North Park", "3.0 km"),
        Donor("Emily Chen", "AB+", "East Avenue", "4.1 km"),
        Donor("David Smith", "O-", "South End", "5.5 km")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Donors") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFCF9F9)
                )
            )
        },
        containerColor = Color(0xFFFCF9F9)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by blood group or location") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Nearby Donors",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(donors.filter { 
                    it.bloodGroup.contains(searchQuery, ignoreCase = true) || 
                    it.location.contains(searchQuery, ignoreCase = true) 
                }) { donor ->
                    DonorCard(donor)
                }
            }
        }
    }
}

@Composable
fun DonorCard(donor: Donor) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFFFF4757).copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = donor.bloodGroup,
                    color = Color(0xFFFF4757),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = donor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn, 
                        contentDescription = null, 
                        modifier = Modifier.size(14.dp), 
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${donor.location} • ${donor.distance}", fontSize = 12.sp, color = Color.Gray)
                }
            }
            
            IconButton(
                onClick = { /* Contact donor */ },
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF2ED573).copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.Call, contentDescription = "Call", tint = Color(0xFF2ED573))
            }
        }
    }
}
