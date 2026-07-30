package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrustScoreScreen(navController: NavController) {
    val primaryRed = Color(0xFFFF5A5F)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)
    
    val score = 92f
    val maxScore = 100f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Donor Trust Score", fontWeight = FontWeight.Bold, color = textDark) },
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    drawArc(
                        color = Color(0xFFE5E7EB),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = primaryRed,
                        startAngle = 135f,
                        sweepAngle = 270f * (score / maxScore),
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${score.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 48.sp, color = textDark)
                    Text("Out of 100", fontSize = 14.sp, color = textGray)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Excellent Donor", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF4CAF50))
            Spacer(modifier = Modifier.height(8.dp))
            Text("You are in the top 5% of trusted donors.", fontSize = 14.sp, color = textGray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text("Score Breakdown", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = textDark, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(16.dp))
            
            TrustMetricCard("Identity Verified", "Govt ID uploaded", Icons.Default.CheckCircle, Color(0xFF4CAF50))
            Spacer(modifier = Modifier.height(12.dp))
            TrustMetricCard("Successful Donations", "3 completed", Icons.Default.Favorite, primaryRed)
            Spacer(modifier = Modifier.height(12.dp))
            TrustMetricCard("User Ratings", "4.9 Average rating", Icons.Default.Star, Color(0xFFFF9800))
            Spacer(modifier = Modifier.height(12.dp))
            TrustMetricCard("Response Time", "Usually responds in 5 mins", Icons.Default.Timer, Color(0xFF2196F3))
        }
    }
}

@Composable
fun TrustMetricCard(title: String, subtitle: String, icon: ImageVector, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                Text(subtitle, fontSize = 12.sp, color = Color(0xFF6B7280))
            }
        }
    }
}
