package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestTrackingScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Request Tracking", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Track your blood request in real time", fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Refresh Action */ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF4F6F8)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                TrackingSummaryCard()
            }
            item {
                LiveStatusTimelineCard()
            }
            item {
                LiveUpdatesCard()
            }
            item {
                ActionButtonsGrid()
            }
        }
    }
}

@Composable
fun TrackingSummaryCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("REQ #84920", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Surface(
                    color = Color(0xFFE3F2FD),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "In Progress",
                        color = Color(0xFF1976D2),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Patient Name", fontSize = 12.sp, color = Color.Gray)
                    Text("Sarah Jenkins", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Blood Group", fontSize = 12.sp, color = Color.Gray)
                    Text("O+", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Hospital", fontSize = 12.sp, color = Color.Gray)
                    Text("City General Hosp.", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Required", fontSize = 12.sp, color = Color.Gray)
                    Text("2 Units", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Request Date & Time", fontSize = 12.sp, color = Color.Gray)
            Text("Oct 24, 2026 • 10:15 AM", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}

@Composable
fun LiveStatusTimelineCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Live Status", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 16.dp))

            // Step 1: Request Submitted
            TimelineStep(
                title = "Request Submitted",
                description = "Blood request successfully created.",
                time = "10:15 AM",
                icon = Icons.Default.Check,
                status = StepStatus.COMPLETED
            )

            // Step 2: Hospital Accepted
            TimelineStep(
                title = "Hospital Accepted",
                description = "City General Hospital has reviewed and accepted.",
                time = "10:22 AM",
                icon = Icons.Default.Check,
                status = StepStatus.COMPLETED
            )

            // Step 3: Donor Assigned
            TimelineStep(
                title = "Donor Assigned",
                description = "A verified donor is on their way.",
                time = "ETA: 15 mins",
                icon = Icons.Default.Person,
                status = StepStatus.IN_PROGRESS,
                customContent = {
                    Surface(
                        color = Color(0xFFF4F6F8),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(top = 8.dp).fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFD32F2F)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("M", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Michael T. (O+)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Trust Score: 4.8/5", fontSize = 12.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
            )

            // Step 4: Blood Collected
            TimelineStep(
                title = "Blood Collected",
                description = "Waiting for collection from donor.",
                time = "",
                icon = Icons.Default.Science,
                status = StepStatus.PENDING
            )

            // Step 5: Blood Delivered
            TimelineStep(
                title = "Blood Delivered",
                description = "Awaiting successful delivery to hospital.",
                time = "",
                icon = Icons.Default.LocalShipping,
                status = StepStatus.PENDING,
                isLast = true
            )
        }
    }
}

enum class StepStatus { COMPLETED, IN_PROGRESS, PENDING }

@Composable
fun TimelineStep(
    title: String,
    description: String,
    time: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    status: StepStatus,
    isLast: Boolean = false,
    customContent: @Composable (() -> Unit)? = null
) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        // Icon and Line
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(40.dp)) {
            val bgColor = when (status) {
                StepStatus.COMPLETED -> Color(0xFF388E3C)
                StepStatus.IN_PROGRESS -> Color(0xFFD32F2F)
                StepStatus.PENDING -> Color(0xFFE0E0E0)
            }
            val iconColor = if (status == StepStatus.PENDING) Color.Gray else Color.White

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(if (status == StepStatus.COMPLETED) Color(0xFF388E3C) else Color(0xFFE0E0E0))
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Content
        Column(modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 24.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (status == StepStatus.PENDING) Color.Gray else Color.Black)
            Text(description, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
            if (customContent != null) {
                customContent()
            }
            if (time.isNotEmpty()) {
                Text(time, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun LiveUpdatesCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Live Progress", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Last updated: Just now", fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { 0.6f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = Color(0xFFD32F2F),
                trackColor = Color(0xFFE0E0E0)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0%", fontSize = 12.sp, color = Color.Gray)
                Text("60%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                Text("100%", fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { /* TODO */ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Track on Map")
            }
        }
    }
}

@Composable
fun ActionButtonsGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionButton(icon = Icons.Default.LocalHospital, label = "Contact\nHospital", modifier = Modifier.weight(1f))
            ActionButton(icon = Icons.Default.Phone, label = "Call\nDonor", modifier = Modifier.weight(1f))
            ActionButton(icon = Icons.Outlined.Share, label = "Share\nStatus", modifier = Modifier.weight(1f))
            ActionButton(icon = Icons.Default.Cancel, label = "Cancel\nRequest", modifier = Modifier.weight(1f), isEnabled = false)
        }
        
        Button(
            onClick = { /* TODO */ },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PhoneCallback, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Emergency SOS", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier = Modifier, isEnabled: Boolean = true) {
    Card(
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isEnabled) Color(0xFFD32F2F) else Color.LightGray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                label,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                color = if (isEnabled) Color.Black else Color.LightGray,
                lineHeight = 14.sp
            )
        }
    }
}
