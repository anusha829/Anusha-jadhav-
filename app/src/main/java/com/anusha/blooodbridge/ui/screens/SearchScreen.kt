package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow

// Colors
private val BackgroundOffWhite = Color(0xFFF8F9FA)
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)
private val CardWhite = Color.White
private val PrimaryRed = Color(0xFFE53935)
private val AccentPurple = Color(0xFF7B1FA2)
private val SecondaryBlue = Color(0xFF1E88E5)
private val AccentTeal = Color(0xFF00B4DB)
private val AccentGreen = Color(0xFF43A047)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var recentSearches by remember { mutableStateOf(listOf("O+ donors near me", "Blood banks nearby", "Emergency requests")) }

    val backgroundBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE1F5FE)))
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrush)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth().background(Color.Transparent).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text("Search", fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = TextDark)
                Spacer(modifier = Modifier.height(16.dp))
                AISearchBar(searchQuery = searchQuery, onQueryChange = { searchQuery = it })
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { SmartFiltersRow() }
            if (recentSearches.isNotEmpty()) {
                item { 
                    RecentSearchesSection(
                        recentSearches = recentSearches,
                        onClearAll = { recentSearches = emptyList() },
                        onItemClick = { query -> searchQuery = query },
                        onItemRemove = { query -> recentSearches = recentSearches.filter { it != query } }
                    ) 
                }
            }
            item { MainSearchCategories(navController) }
        }
    }
}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AISearchBar(searchQuery: String, onQueryChange: (String) -> Unit) {
    
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(24.dp))
            .background(CardWhite, RoundedCornerShape(24.dp)),
        placeholder = { Text("Search donors, blood groups, hospitals...", color = TextGray, fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = TextGray) },
        trailingIcon = {
            Row(modifier = Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Mic, contentDescription = "Voice Search", tint = SecondaryBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Brush.linearGradient(listOf(AccentPurple, SecondaryBlue)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI Sparkle", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
        ),
        shape = RoundedCornerShape(24.dp),
        singleLine = true
    )
}

@Composable
fun SmartFiltersRow() {
    val filters = listOf("Blood Group", "Distance", "Availability", "Verified Only", "Recently Active")
    var selectedFilter by remember { mutableStateOf("Blood Group") }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(filters) { filter ->
            val isSelected = filter == selectedFilter
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) SecondaryBlue else CardWhite)
                    .border(1.dp, if (isSelected) Color.Transparent else Color(0xFFE0E0E0), RoundedCornerShape(16.dp))
                    .clickable { selectedFilter = filter }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = filter,
                    color = if (isSelected) Color.White else TextDark,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecentSearchesSection(
    recentSearches: List<String>,
    onClearAll: () -> Unit,
    onItemClick: (String) -> Unit,
    onItemRemove: (String) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Recent Searches", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextDark)
            Text(
                "Clear All", 
                fontSize = 12.sp, 
                color = SecondaryBlue, 
                fontWeight = FontWeight.ExtraBold, 
                modifier = Modifier
                    .clickable(onClick = onClearAll)
                    .padding(4.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            recentSearches.forEach { query ->
                RecentSearchChip(
                    text = query,
                    onClick = { onItemClick(query) },
                    onRemove = { onItemRemove(query) }
                )
            }
        }
    }
}

@Composable
fun RecentSearchChip(text: String, onClick: () -> Unit, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .background(CardWhite, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.History, contentDescription = "History", tint = TextGray, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, color = TextDark)
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = TextGray, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
fun MainSearchCategories(navController: NavController) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Categories", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextDark)
        
        SearchCategoryCard(
            title = "AI Smart Match",
            icon = Icons.Rounded.Memory,
            gradient = listOf(AccentPurple, SecondaryBlue),
            features = listOf("Find best donor match automatically", "Match based on blood group, location, availability and trust score"),
            onClick = { navController.navigate("ai_matching") }
        )
        
        SearchCategoryCard(
            title = "Nearby Availability",
            icon = Icons.Rounded.LocationOn, // Map pin
            gradient = listOf(SecondaryBlue, AccentTeal),
            features = listOf("Nearby verified donors", "Nearby blood banks", "Emergency blood availability"),
            onClick = { navController.navigate("hospitals") }
        )
        
        SearchCategoryCard(
            title = "Blood Group Search",
            icon = Icons.Rounded.Bloodtype,
            gradient = listOf(PrimaryRed, SecondaryBlue),
            features = listOf("Search all blood groups", "Rare blood group finder", "Compatible donor search"),
            onClick = { navController.navigate("find_donors") }
        )
        
        SearchCategoryCard(
            title = "Verified Donor Search",
            icon = Icons.Rounded.VerifiedUser,
            gradient = listOf(AccentGreen, SecondaryBlue),
            features = listOf("Trusted donors only", "Active donor status", "Donor trust score"),
            onClick = { navController.navigate("find_donors") }
        )
        
        SearchCategoryCard(
            title = "Hospital & Medical Network",
            icon = Icons.Rounded.LocalHospital,
            gradient = listOf(AccentTeal, Color(0xFF00796B)),
            features = listOf("Search hospitals", "Doctor portals", "Blood bank services"),
            onClick = { navController.navigate("hospitals") }
        )
        
        SearchCategoryCard(
            title = "Blood Request Search",
            icon = Icons.Rounded.Warning,
            gradient = listOf(PrimaryRed, Color(0xFFFF5252)),
            features = listOf("Active blood requests", "Urgent requirements", "Request tracking"),
            onClick = { navController.navigate("request_tracking") }
        )
    }
}

@Composable
fun SearchCategoryCard(title: String, icon: ImageVector, gradient: List<Color>, features: List<String>, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp), spotColor = gradient.first().copy(alpha = 0.5f))
                    .background(Brush.linearGradient(gradient), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextDark)
                Spacer(modifier = Modifier.height(8.dp))
                features.forEach { feature ->
                    Row(modifier = Modifier.padding(bottom = 4.dp), verticalAlignment = Alignment.Top) {
                        Box(modifier = Modifier.padding(top = 5.dp).size(4.dp).background(TextGray, CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(feature, fontSize = 12.sp, color = TextGray, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}
