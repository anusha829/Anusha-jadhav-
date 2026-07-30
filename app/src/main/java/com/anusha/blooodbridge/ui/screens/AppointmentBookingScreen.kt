package com.anusha.blooodbridge.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.util.UUID

enum class AppointmentStep {
    SELECTION, DONATE_BOOKING, NEED_BOOKING, SUCCESS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentBookingScreen(navController: NavController) {
    val primaryRed = Color(0xFFFF5A5F)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    
    var currentStep by remember { mutableStateOf(AppointmentStep.SELECTION) }
    var selectedPurpose by remember { mutableStateOf("") }
    var appointmentId by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        when (currentStep) {
                            AppointmentStep.SELECTION -> "Book Appointment"
                            AppointmentStep.SUCCESS -> "Booking Confirmed"
                            else -> if (selectedPurpose == "Donate") "Donate Blood" else "Need Blood"
                        }, 
                        fontWeight = FontWeight.Bold, 
                        color = textDark
                    ) 
                },
                navigationIcon = {
                    if (currentStep != AppointmentStep.SUCCESS) {
                        IconButton(onClick = { 
                            if (currentStep == AppointmentStep.SELECTION) navController.popBackStack()
                            else currentStep = AppointmentStep.SELECTION
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = textDark)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundWhite)
            )
        },
        containerColor = backgroundWhite
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            Crossfade(targetState = currentStep, label = "Booking Steps") { step ->
                when (step) {
                    AppointmentStep.SELECTION -> SelectionStep(
                        onSelect = { purpose -> 
                            selectedPurpose = purpose
                            currentStep = if (purpose == "Donate") AppointmentStep.DONATE_BOOKING else AppointmentStep.NEED_BOOKING
                        }
                    )
                    AppointmentStep.DONATE_BOOKING -> DonateBookingStep(
                        onConfirm = {
                            appointmentId = UUID.randomUUID().toString().substring(0, 8).uppercase()
                            currentStep = AppointmentStep.SUCCESS
                        }
                    )
                    AppointmentStep.NEED_BOOKING -> NeedBookingStep(
                        onConfirm = {
                            appointmentId = UUID.randomUUID().toString().substring(0, 8).uppercase()
                            currentStep = AppointmentStep.SUCCESS
                        }
                    )
                    AppointmentStep.SUCCESS -> SuccessStep(
                        appointmentId = appointmentId,
                        purpose = selectedPurpose,
                        onDone = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
fun SelectionStep(onSelect: (String) -> Unit) {
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Choose Purpose", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = textDark)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Select the reason for your appointment to continue.", fontSize = 14.sp, color = textGray, textAlign = TextAlign.Center)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        PurposeCard(
            title = "Donate Blood",
            description = "Schedule a blood donation appointment at a nearby hospital or blood bank.",
            icon = Icons.Default.Favorite,
            gradientColors = listOf(Color(0xFFFF5A5F), Color(0xFFFF8A80)),
            onClick = { onSelect("Donate") }
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        PurposeCard(
            title = "Need Blood",
            description = "Book an appointment to collect blood or complete verification for an approved request.",
            icon = Icons.Default.MedicalServices,
            gradientColors = listOf(Color(0xFF5C6BC0), Color(0xFF3F51B5)), // Soft blue
            onClick = { onSelect("Need") }
        )
    }
}

@Composable
fun PurposeCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, gradientColors: List<Color>, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(Brush.linearGradient(gradientColors), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF111827))
            Spacer(modifier = Modifier.height(8.dp))
            Text(description, fontSize = 14.sp, color = Color(0xFF6B7280), lineHeight = 20.sp)
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Continue", fontWeight = FontWeight.Bold, color = gradientColors.first(), fontSize = 14.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = gradientColors.first(), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun DonateBookingStep(onConfirm: () -> Unit) {
    var selectedHospital by remember { mutableStateOf("City Central Hospital") }
    var selectedDate by remember { mutableStateOf(12) }
    var selectedTime by remember { mutableStateOf("10:00 AM") }
    
    val primaryRed = Color(0xFFFF5A5F)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        HospitalSelectionSection(selectedHospital) { selectedHospital = it }
        Spacer(modifier = Modifier.height(24.dp))
        DateSelectionSection(selectedDate) { selectedDate = it }
        Spacer(modifier = Modifier.height(24.dp))
        TimeSelectionSection(selectedTime) { selectedTime = it }
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Confirm Appointment", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun NeedBookingStep(onConfirm: () -> Unit) {
    var selectedHospital by remember { mutableStateOf("City Central Hospital") }
    var requestId by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(12) }
    var selectedTime by remember { mutableStateOf("10:00 AM") }
    
    val primaryRed = Color(0xFFFF5A5F)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        HospitalSelectionSection(selectedHospital) { selectedHospital = it }
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Blood Request ID (Optional)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF111827))
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = requestId,
            onValueChange = { requestId = it },
            placeholder = { Text("Enter Approved Request ID") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        DateSelectionSection(selectedDate) { selectedDate = it }
        Spacer(modifier = Modifier.height(24.dp))
        TimeSelectionSection(selectedTime) { selectedTime = it }
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Required Documents", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF111827))
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { /* Upload Docs */ },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD1D5DB))
        ) {
            Icon(Icons.Default.UploadFile, contentDescription = null, tint = Color(0xFF6B7280))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Upload Hospital Verification", color = Color(0xFF6B7280))
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Confirm Appointment", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun HospitalSelectionSection(selectedHospital: String, onSelect: (String) -> Unit) {
    val hospitals = listOf("City Central Hospital", "Red Cross Foundation", "Metro Life Care")
    Text("Select Hospital/Blood Bank", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF111827))
    Spacer(modifier = Modifier.height(12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        hospitals.forEach { hospital ->
            val isSelected = hospital == selectedHospital
            Card(
                colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFFF5A5F).copy(alpha = 0.05f) else Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(hospital) },
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 0.dp else 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(if (isSelected) Color(0xFFFF5A5F) else Color(0xFFF3F4F6), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = if (isSelected) Color.White else Color(0xFF6B7280))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(hospital, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827), modifier = Modifier.weight(1f))
                    if (isSelected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFFFF5A5F))
                    }
                }
            }
        }
    }
}

@Composable
fun DateSelectionSection(selectedDate: Int, onSelect: (Int) -> Unit) {
    val dates = (10..24).toList()
    Text("Choose Date", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF111827))
    Spacer(modifier = Modifier.height(12.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(dates.size) { index ->
            val date = dates[index]
            val isSelected = date == selectedDate
            Box(
                modifier = Modifier
                    .size(70.dp, 80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) Color(0xFFFF5A5F) else Color.White)
                    .clickable { onSelect(date) }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Nov", fontSize = 12.sp, color = if (isSelected) Color.White else Color(0xFF6B7280))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$date", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color(0xFF111827))
                }
            }
        }
    }
}

@Composable
fun TimeSelectionSection(selectedTime: String, onSelect: (String) -> Unit) {
    val timeSlots = listOf("09:00 AM", "10:00 AM", "11:30 AM", "01:00 PM", "02:30 PM", "04:00 PM")
    Text("Choose Time Slot", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF111827))
    Spacer(modifier = Modifier.height(12.dp))
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.height(120.dp)
    ) {
        items(timeSlots.size) { index ->
            val time = timeSlots[index]
            val isSelected = time == selectedTime
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0xFFFF5A5F).copy(alpha = 0.1f) else Color.White)
                    .clickable { onSelect(time) }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    time, 
                    fontSize = 12.sp, 
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color(0xFFFF5A5F) else Color(0xFF111827)
                )
            }
        }
    }
}

@Composable
fun SuccessStep(appointmentId: String, purpose: String, onDone: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        Box(
            modifier = Modifier.size(80.dp).background(Color(0xFF4CAF50).copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(50.dp))
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Booking Successful!", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color(0xFF111827))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Your appointment to $purpose blood has been confirmed.", fontSize = 14.sp, color = Color(0xFF6B7280), textAlign = TextAlign.Center)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Appointment ID", fontSize = 14.sp, color = Color(0xFF6B7280))
                Text(appointmentId, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = Color(0xFFFF5A5F), letterSpacing = 2.sp)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // QR Code Placeholder
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(Color(0xFFF3F4F6), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = "QR Code", tint = Color(0xFF9CA3AF), modifier = Modifier.size(100.dp))
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Text("Show this at the reception", fontSize = 12.sp, color = Color(0xFF6B7280))
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { /* Add to Calendar */ },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add to Calendar", fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        OutlinedButton(
            onClick = { /* Cancel or Reschedule */ },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5A5F)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5A5F))
        ) {
            Text("Cancel or Reschedule", fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        TextButton(onClick = onDone) {
            Text("Back to Home", color = Color(0xFF6B7280), fontWeight = FontWeight.Bold)
        }
    }
}
