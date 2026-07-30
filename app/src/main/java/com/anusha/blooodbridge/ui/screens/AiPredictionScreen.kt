package com.anusha.blooodbridge.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val BackgroundWhite = Color(0xFFF8F9FA)
private val TextDark = Color(0xFF111827)
private val TextGray = Color(0xFF6B7280)
private val AiGradient = Brush.horizontalGradient(listOf(Color(0xFF7B1FA2), Color(0xFF00B4DB)))
private val SuccessGreen = Color(0xFF10B981)

sealed class AiPredictionState {
    object Loading : AiPredictionState()
    object Error : AiPredictionState()
    data class Success(val summary: PredictionSummary, val donors: List<PredictedDonor>, val hospitals: List<SuggestedHospital>) : AiPredictionState()
}

data class PredictionSummary(val probability: Int, val expectedTime: String)
data class PredictedDonor(val name: String, val distance: String, val eta: String, val compatibility: Int, val lastDonation: String, val healthStatus: String, val confidence: String, val reason: String)
data class SuggestedHospital(val name: String, val distance: String, val status: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiPredictionScreen(navController: NavController) {
    var uiState by remember { mutableStateOf<AiPredictionState>(AiPredictionState.Loading) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        loadData { state -> uiState = state }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Smart Prediction", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(AiGradient)
            )
        },
        containerColor = BackgroundWhite
    ) { innerPadding ->
        Crossfade(targetState = uiState, label = "ai_state_transition") { state ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (state) {
                    is AiPredictionState.Loading -> AiLoadingState()
                    is AiPredictionState.Error -> AiErrorState {
                        uiState = AiPredictionState.Loading
                        coroutineScope.launch { loadData { uiState = it } }
                    }
                    is AiPredictionState.Success -> AiSuccessState(state)
                }
            }
        }
    }
}

private suspend fun loadData(onResult: (AiPredictionState) -> Unit) {
    // Simulate network and processing delay
    delay(2500)
    // You could randomly fail here to show error state, but we'll succeed by default.
    val mockData = AiPredictionState.Success(
        summary = PredictionSummary(85, "Within 1 Hour"),
        donors = listOf(
            PredictedDonor(
                name = "Alex Turner", distance = "1.2 km", eta = "5 mins", compatibility = 100,
                lastDonation = "4 months ago", healthStatus = "Excellent", confidence = "High",
                reason = "Exact blood match, extremely close distance, and healthy recent checkup."
            ),
            PredictedDonor(
                name = "Samantha Lee", distance = "3.4 km", eta = "12 mins", compatibility = 95,
                lastDonation = "6 months ago", healthStatus = "Good", confidence = "Medium",
                reason = "High compatibility and reliable history, but slightly further away."
            )
        ),
        hospitals = listOf(
            SuggestedHospital("City Central Blood Bank", "2.5 km", "O+ Available (2 units)"),
            SuggestedHospital("Metro General Hospital", "4.1 km", "A- Available (1 unit)")
        )
    )
    onResult(mockData)
}

@Composable
fun AiLoadingState() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1000, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "alpha"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(100.dp).background(brush = AiGradient, shape = CircleShape, alpha = alpha).padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Psychology, contentDescription = null, tint = Color.White, modifier = Modifier.size(60.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("AI is analyzing donor networks...", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Calculating exact ETAs, eligibility, and blood compatibilities in real-time.", color = TextGray, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun AiErrorState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("AI Prediction Unavailable", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDark)
        Spacer(modifier = Modifier.height(8.dp))
        Text("We couldn't connect to the AI matching engine. Please check your network and try again.", color = TextGray, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Retry Prediction", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AiSuccessState(data: AiPredictionState.Success) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PredictionSummaryCard(data.summary)
        }
        
        item {
            Text("🧠 AI Best Matches", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
        }
        
        items(data.donors) { donor ->
            PredictedDonorCard(donor)
        }
        
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("🏥 Suggested Alternatives", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TextDark)
            Text("If donors are unavailable, these locations have stock.", fontSize = 12.sp, color = TextGray)
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        items(data.hospitals) { hospital ->
            SuggestedHospitalCard(hospital)
        }
        
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PredictionSummaryCard(summary: PredictionSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { summary.probability / 100f }, modifier = Modifier.size(64.dp), color = SuccessGreen, strokeWidth = 6.dp, trackColor = Color(0xFFE5E7EB))
                Text("${summary.probability}%", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = SuccessGreen)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Fulfillment Probability", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Expected resolution: ${summary.expectedTime}", fontSize = 13.sp, color = TextGray)
            }
        }
    }
}

@Composable
fun PredictedDonorCard(donor: PredictedDonor) {
    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(Color(0xFFF3E5F5), CircleShape), contentAlignment = Alignment.Center) {
                        Text(donor.name.take(1), fontWeight = FontWeight.Bold, color = Color(0xFF7B1FA2))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(donor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                        Text("Compatibility: ${donor.compatibility}%", fontSize = 12.sp, color = SuccessGreen, fontWeight = FontWeight.Medium)
                    }
                }
                
                val confidenceColor = when(donor.confidence) {
                    "High" -> SuccessGreen
                    "Medium" -> Color(0xFFF59E0B)
                    else -> Color.Gray
                }
                Box(modifier = Modifier.background(confidenceColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text("${donor.confidence} Match", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = confidenceColor)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PredictionStatItem(Icons.Outlined.LocationOn, donor.distance)
                PredictionStatItem(Icons.Outlined.Timer, donor.eta)
                PredictionStatItem(Icons.Outlined.HealthAndSafety, donor.healthStatus)
                PredictionStatItem(Icons.Outlined.Event, donor.lastDonation)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF9FAFB), RoundedCornerShape(8.dp)).padding(12.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Psychology, contentDescription = null, tint = Color(0xFF7B1FA2), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(donor.reason, fontSize = 12.sp, color = TextGray, lineHeight = 16.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Contact Donor", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SuggestedHospitalCard(hospital: SuggestedHospital) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE1F5FE)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.LocalHospital, contentDescription = null, tint = Color(0xFF0288D1), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(hospital.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                Spacer(modifier = Modifier.height(2.dp))
                Text(hospital.status, fontSize = 12.sp, color = Color(0xFF0288D1), fontWeight = FontWeight.Medium)
            }
            Text(hospital.distance, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextGray)
        }
    }
}

@Composable
private fun PredictionStatItem(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(70.dp)) {
        Icon(icon, contentDescription = null, tint = TextGray, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 10.sp, color = TextDark, textAlign = TextAlign.Center, lineHeight = 12.sp, fontWeight = FontWeight.Medium)
    }
}
