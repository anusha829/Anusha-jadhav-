package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// Colors
private val BackgroundWhite = Color(0xFFF8F9FA)
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)
private val PrimaryRed = Color(0xFFE53935)
private val SecondaryBlue = Color(0xFF1E88E5)
private val AccentTeal = Color(0xFF00B4DB)
private val AccentPurple = Color(0xFF7B1FA2)
private val AccentGreen = Color(0xFF43A047)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(navController: NavController) {
    val backgroundBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE1F5FE)))
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrush)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { 
                    Column {
                        Text("Activity Dashboard", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = TextDark)
                        Text("Your impact and insights", fontSize = 12.sp, color = TextGray)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            item { SummaryStatsSection() }
            item { AnalyticsSection() }
            item { AIPredictionCard(navController) }
            item { DonationHistoryTimeline(navController) }
            item { Spacer(modifier = Modifier.height(80.dp)) } // Padding for bottom nav
        }
        }
    }
}

@Composable
fun SummaryStatsSection() {
    Column {
        Text("Your Impact", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SummaryCard(
                title = "Total Donations", 
                value = "12", 
                icon = Icons.Rounded.WaterDrop, 
                colors = listOf(PrimaryRed, Color(0xFFFF7F50)),
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Lives Saved", 
                value = "36", 
                icon = Icons.Rounded.Favorite, 
                colors = listOf(AccentTeal, SecondaryBlue),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SummaryCard(
                title = "Hospitals Helped", 
                value = "5", 
                icon = Icons.Rounded.LocalHospital, 
                colors = listOf(AccentGreen, Color(0xFF81C784)),
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = "Trust Score", 
                value = "4.9", 
                icon = Icons.Rounded.WorkspacePremium, 
                colors = listOf(AccentPurple, Color(0xFFB06AB3)),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String, icon: ImageVector, colors: List<Color>, modifier: Modifier = Modifier) {
    PremiumGlassCard(
        modifier = modifier.height(110.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(title, fontSize = 12.sp, color = TextGray, maxLines = 1)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(Brush.linearGradient(colors), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = TextDark)
        }
    }
}

@Composable
fun AnalyticsSection() {
    Column {
        Text("Analytics & Progress", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
        Spacer(modifier = Modifier.height(16.dp))
        
        // Line Graph
        PremiumGlassCard(
            modifier = Modifier.fillMaxWidth().height(190.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
                Text("Donation Activity (Last 6 Months)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.weight(1f))
                DonationLineGraph()
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun").forEach {
                        Text(it, fontSize = 10.sp, color = TextGray)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Bar Chart
            PremiumGlassCard(
                modifier = Modifier.weight(1f).height(170.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Blood Demand", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Spacer(modifier = Modifier.weight(1f))
                    BloodDemandBarChart()
                }
            }
            
            // Circular Progress
            PremiumGlassCard(
                modifier = Modifier.weight(1f).height(170.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Top Donor Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Spacer(modifier = Modifier.weight(1f))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                        CircularProgressIndicator(
                            progress = { 0.85f },
                            modifier = Modifier.fillMaxSize(),
                            color = AccentPurple,
                            strokeWidth = 6.dp,
                            trackColor = Color(0xFFF0F0F0),
                            strokeCap = StrokeCap.Round
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Top", fontSize = 10.sp, color = TextGray)
                            Text("15%", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = AccentPurple)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun DonationLineGraph() {
    Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        val path = Path()
        val width = size.width
        val height = size.height
        
        // Mock data points
        val points = listOf(
            Offset(0f, height * 0.8f),
            Offset(width * 0.2f, height * 0.5f),
            Offset(width * 0.4f, height * 0.7f),
            Offset(width * 0.6f, height * 0.3f),
            Offset(width * 0.8f, height * 0.4f),
            Offset(width, height * 0.1f)
        )
        
        path.moveTo(points.first().x, points.first().y)
        
        // Draw smooth bezier curves
        for (i in 0 until points.size - 1) {
            val current = points[i]
            val next = points[i + 1]
            val controlX = (current.x + next.x) / 2
            path.cubicTo(
                controlX, current.y,
                controlX, next.y,
                next.x, next.y
            )
        }
        
        drawPath(
            path = path,
            color = PrimaryRed,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        
        // Draw dots
        points.forEach { point ->
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = point
            )
            drawCircle(
                color = PrimaryRed,
                radius = 4.dp.toPx(),
                center = point
            )
        }
    }
}

@Composable
fun BloodDemandBarChart() {
    Row(
        modifier = Modifier.fillMaxWidth().height(100.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        val data = listOf(0.4f, 0.9f, 0.6f, 0.3f)
        val labels = listOf("O+", "A+", "B+", "AB-")
        
        data.forEachIndexed { index, heightFraction ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .fillMaxHeight(heightFraction)
                        .background(
                            brush = Brush.verticalGradient(listOf(SecondaryBlue, AccentTeal)),
                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(labels[index], fontSize = 10.sp, color = TextGray)
            }
        }
    }
}

@Composable
fun AIPredictionCard(navController: NavController) {
    PremiumGlassCard(
        modifier = Modifier.fillMaxWidth().clickable { navController.navigate("ai_prediction") }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Brush.linearGradient(listOf(AccentPurple, AccentTeal)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Psychology, contentDescription = "AI", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("AI Smart Prediction", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "High demand for O+ blood expected next week. You are eligible to donate!", 
                    fontSize = 12.sp, 
                    color = TextGray,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun DonationHistoryTimeline(navController: NavController) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Recent Activity", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
            Text(
                "View All", 
                fontSize = 12.sp, 
                color = SecondaryBlue, 
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clickable { 
                    navController.navigate("donation_history") {
                        launchSingleTop = true
                    }
                }
            )        }
        Spacer(modifier = Modifier.height(16.dp))
        
        PremiumGlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                TimelineItem(
                    title = "Blood Donated",
                    description = "Successfully donated 1 unit of O+ blood.",
                    time = "Today, 10:30 AM",
                    icon = Icons.Rounded.WaterDrop,
                    iconColor = PrimaryRed,
                    isLast = false
                )
                TimelineItem(
                    title = "Health Report Updated",
                    description = "Your latest medical screening report is available.",
                    time = "Yesterday",
                    icon = Icons.Rounded.Summarize,
                    iconColor = AccentTeal,
                    isLast = false
                )
                TimelineItem(
                    title = "Request Completed",
                    description = "Your blood delivery to City Hospital was successful.",
                    time = "Oct 22, 2026",
                    icon = Icons.Rounded.CheckCircle,
                    iconColor = AccentGreen,
                    isLast = false
                )
                TimelineItem(
                    title = "Appointment Booked",
                    description = "Donation appointment scheduled at Red Cross.",
                    time = "Oct 20, 2026",
                    icon = Icons.Rounded.CalendarToday,
                    iconColor = SecondaryBlue,
                    isLast = true
                )
            }
        }
    }
}

@Composable
fun TimelineItem(title: String, description: String, time: String, icon: ImageVector, iconColor: Color, isLast: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
            Box(
                modifier = Modifier.size(32.dp).background(iconColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
            }
            if (!isLast) {
                Box(modifier = Modifier.width(2.dp).weight(1f).background(Color(0xFFEEEEEE)))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = TextDark)
                Text(time, fontSize = 10.sp, color = TextGray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, fontSize = 12.sp, color = TextGray, lineHeight = 16.sp)
        }
    }
}

@Composable
fun PremiumGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color(0x3300B4DB),
                ambientColor = Color(0x1100B4DB)
            )
            .background(
                brush = Brush.linearGradient(
                    listOf(Color(0xFFF2FCFB), Color(0xFFE4F9F6))
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.9f),
                shape = RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
    ) {
        content()
    }
}
