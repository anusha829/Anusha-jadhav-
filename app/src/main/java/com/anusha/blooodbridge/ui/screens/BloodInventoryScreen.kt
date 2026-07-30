package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class InventoryItem(val group: String, val units: Int, val isLowStock: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloodInventoryScreen(navController: NavController) {
    val primaryRed = Color(0xFFFF5A5F)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)

    val inventory = listOf(
        InventoryItem("A+", 125, false),
        InventoryItem("A-", 15, true),
        InventoryItem("B+", 210, false),
        InventoryItem("B-", 8, true),
        InventoryItem("AB+", 45, false),
        InventoryItem("AB-", 5, true),
        InventoryItem("O+", 350, false),
        InventoryItem("O-", 20, true)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Blood Inventory", fontWeight = FontWeight.Bold, color = textDark) },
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
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Last updated: Just now", fontSize = 12.sp, color = textGray)
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(inventory.size) { index ->
                    val item = inventory[index]
                    InventoryCard(item, primaryRed, textDark)
                }
            }
        }
    }
}

@Composable
fun InventoryCard(item: InventoryItem, primaryRed: Color, textDark: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().height(140.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Text(item.group, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = textDark)
                if (item.isLowStock) {
                    Icon(Icons.Default.WarningAmber, contentDescription = "Low Stock", tint = Color(0xFFE53935))
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("${item.units}", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = if (item.isLowStock) Color(0xFFE53935) else primaryRed)
            Text("Units Available", fontSize = 12.sp, color = Color(0xFF6B7280))
            
            if (item.isLowStock) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.background(Color(0xFFFFEBEE), RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                    Text("Low Stock", fontSize = 10.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
