package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Warning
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

data class BloodAlert(val group: String, val hospital: String, val time: String, val priority: String, val required: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RareBloodAlertsScreen(navController: NavController) {
    val primaryRed = Color(0xFFFF5A5F)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)

    val alerts = listOf(
        BloodAlert("AB-", "City Central Hospital", "10 mins ago", "Critical", "2 Units"),
        BloodAlert("O-", "Red Cross Foundation", "1 hour ago", "High", "1 Unit"),
        BloodAlert("B-", "Metro Life Care", "3 hours ago", "Medium", "3 Units")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rare Blood Alerts", fontWeight = FontWeight.Bold, color = textDark) },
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
            
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Emergency, contentDescription = null, tint = Color(0xFFC62828))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "You have a rare blood type. Your prompt response can save lives in critical situations.",
                        fontSize = 12.sp,
                        color = Color(0xFFB71C1C)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(alerts) { alert ->
                    AlertCard(alert, primaryRed, textDark, textGray)
                }
            }
        }
    }
}

@Composable
fun AlertCard(alert: BloodAlert, primaryRed: Color, textDark: Color, textGray: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp).background(primaryRed.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(alert.group, color = primaryRed, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(alert.hospital, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textDark)
                        Text(alert.time, fontSize = 12.sp, color = textGray)
                    }
                }
                
                Box(
                    modifier = Modifier
                        .background(
                            when(alert.priority) {
                                "Critical" -> Color(0xFFD32F2F)
                                "High" -> Color(0xFFFF9800)
                                else -> Color(0xFF4CAF50)
                            }.copy(alpha = 0.1f), 
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        alert.priority, 
                        fontSize = 10.sp, 
                        fontWeight = FontWeight.Bold,
                        color = when(alert.priority) {
                                "Critical" -> Color(0xFFD32F2F)
                                "High" -> Color(0xFFFF9800)
                                else -> Color(0xFF4CAF50)
                            }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Requires ${alert.required}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textDark)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Accept Request", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
