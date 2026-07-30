package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

data class LiveResource(
    val id: String,
    val name: String,
    val type: String,
    val distance: String,
    val eta: String,
    val location: LatLng,
    val status: String,
    val isLive: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyAvailabilityScreen(navController: NavController) {
    val primaryPurple = Color(0xFF7C3AED)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)

    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var isMapView by remember { mutableStateOf(true) }
    var selectedDistance by remember { mutableStateOf("10 km") }
    var isOpenNow by remember { mutableStateOf(false) }
    
    val hyderabad = LatLng(17.3850, 78.4867)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(hyderabad, 13f)
    }

    val resources = listOf(
        LiveResource("1", "City Blood Bank", "Bank", "1.2 km", "5 min", LatLng(17.3900, 78.4800), "Open Now", true),
        LiveResource("2", "John Doe (O+)", "Donor", "0.5 km", "2 min", LatLng(17.3800, 78.4900), "Available", true),
        LiveResource("3", "Apollo Pharmacy", "Pharmacy", "2.0 km", "8 min", LatLng(17.4000, 78.4700), "Open 24/7", true),
        LiveResource("4", "LifeCare Ambulance", "Ambulance", "3.5 km", "12 min", LatLng(17.3700, 78.4600), "On Duty", true),
        LiveResource("5", "Care Hospital", "Hospital", "4.0 km", "15 min", LatLng(17.4100, 78.4500), "Open Now", true),
        LiveResource("6", "Dr. Emily Smith", "Doctor", "1.8 km", "6 min", LatLng(17.3950, 78.4750), "Available", true)
    )

    val filteredResources = resources.filter {
        (selectedFilter == "All" || it.type == selectedFilter) &&
        (searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.type.contains(searchQuery, ignoreCase = true)) &&
        (!isOpenNow || it.status.contains("Open", ignoreCase = true) || it.status.contains("Available", ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Availability", fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = textDark)
                    }
                },
                actions = {
                    IconButton(onClick = { isMapView = !isMapView }) {
                        Icon(
                            imageVector = if (isMapView) Icons.Outlined.ViewList else Icons.Outlined.Map,
                            contentDescription = "Toggle View",
                            tint = primaryPurple
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundWhite)
            )
        },
        containerColor = backgroundWhite
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isMapView) {
                // Map spanning the screen
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    filteredResources.forEach { resource ->
                        val colorHue = when(resource.type) {
                            "Donor" -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED
                            "Bank" -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_AZURE
                            "Ambulance" -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_ORANGE
                            "Doctor" -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_CYAN
                            else -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_VIOLET
                        }
                        Marker(
                            state = MarkerState(position = resource.location),
                            title = resource.name,
                            snippet = "${resource.type} • ${resource.distance}",
                            icon = com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(colorHue)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(top = 180.dp), // offset for top controls
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredResources) { resource ->
                        LiveResourceCard(resource = resource, primaryPurple = primaryPurple, textDark = textDark, textGray = textGray, fullWidth = true)
                    }
                }
            }

            // Top Floating Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (!isMapView) backgroundWhite else Color.Transparent)
                    .padding(vertical = 8.dp)
            ) {
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .background(Color.White, RoundedCornerShape(12.dp)),
                    placeholder = { Text("Search donors, hospitals...", color = textGray) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search", tint = primaryPurple) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Distance and Open Now Filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val distances = listOf("5 km", "10 km", "25 km")
                    distances.forEach { dist ->
                        FilterChipLive(dist, selectedDistance == dist, Icons.Default.LocationOn, primaryPurple) { selectedDistance = dist }
                    }
                    FilterChipLive("Open Now", isOpenNow, Icons.Outlined.AccessTime, Color(0xFF10B981)) { isOpenNow = !isOpenNow }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Resource Type Filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipLive("All", selectedFilter == "All", Icons.Default.AllInclusive, primaryPurple) { selectedFilter = "All" }
                    FilterChipLive("Donor", selectedFilter == "Donor", Icons.Default.Person, Color(0xFFEF4444)) { selectedFilter = "Donor" }
                    FilterChipLive("Bank", selectedFilter == "Bank", Icons.Default.Domain, Color(0xFF3B82F6)) { selectedFilter = "Bank" }
                    FilterChipLive("Doctor", selectedFilter == "Doctor", Icons.Default.MedicalInformation, Color(0xFF06B6D4)) { selectedFilter = "Doctor" }
                    FilterChipLive("Ambulance", selectedFilter == "Ambulance", Icons.Default.Commute, Color(0xFFF59E0B)) { selectedFilter = "Ambulance" }
                    FilterChipLive("Pharmacy", selectedFilter == "Pharmacy", Icons.Default.LocalPharmacy, Color(0xFF10B981)) { selectedFilter = "Pharmacy" }
                    FilterChipLive("Hospital", selectedFilter == "Hospital", Icons.Default.LocalHospital, Color(0xFF6366F1)) { selectedFilter = "Hospital" }
                }
            }

            if (isMapView) {
                // Bottom Sheet/List Container
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Transparent)
                ) {
                    // Focus My Location Button
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        FloatingActionButton(
                            onClick = { /* Focus Location */ },
                            containerColor = Color.White,
                            contentColor = textDark
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = "My Location")
                        }
                    }

                    // Resource Cards Horizontal List
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        filteredResources.forEach { resource ->
                            LiveResourceCard(resource = resource, primaryPurple = primaryPurple, textDark = textDark, textGray = textGray, fullWidth = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipLive(text: String, isSelected: Boolean, icon: ImageVector, activeColor: Color, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) activeColor else Color.White,
        modifier = Modifier
            .shadow(2.dp, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (isSelected) Color.White else Color(0xFF6B7280), modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                color = if (isSelected) Color.White else Color(0xFF111827),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LiveResourceCard(resource: LiveResource, primaryPurple: Color, textDark: Color, textGray: Color, fullWidth: Boolean = false) {
    val accentColor = when(resource.type) {
        "Donor" -> Color(0xFFEF4444)
        "Bank" -> Color(0xFF3B82F6)
        "Ambulance" -> Color(0xFFF59E0B)
        "Pharmacy" -> Color(0xFF10B981)
        "Doctor" -> Color(0xFF06B6D4)
        else -> primaryPurple
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = if (fullWidth) Modifier.fillMaxWidth() else Modifier.width(280.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        resource.type,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                
                if (resource.isLive) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFF4CAF50), CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Live", color = Color(0xFF4CAF50), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(resource.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = textDark)
            Text(resource.status, fontSize = 12.sp, color = textGray)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(resource.distance, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textDark)
                    Text("${resource.eta} away", fontSize = 12.sp, color = textGray)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { /* Call */ },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFF3F4F6), CircleShape)
                    ) {
                        Icon(Icons.Outlined.Phone, contentDescription = "Call", tint = accentColor, modifier = Modifier.size(20.dp))
                    }
                    IconButton(
                        onClick = { /* Navigate */ },
                        modifier = Modifier
                            .size(40.dp)
                            .background(accentColor, CircleShape)
                    ) {
                        Icon(Icons.Outlined.Directions, contentDescription = "Navigate", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
