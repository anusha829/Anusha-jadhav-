package com.anusha.blooodbridge.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.Duration
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar

// Theme Colors
private val DeepRed = Color(0xFFB71C1C)
private val LightRed = Color(0xFFFFEBEE)
private val SoftGrey = Color(0xFFF5F5F5)
private val DarkGrey = Color(0xFF424242)
private val TextPrimary = Color(0xFF212121)
private val TextSecondary = Color(0xFF757575)

enum class PriorityLevel(val title: String, val color: Color) {
    CRITICAL("Critical", Color(0xFFD32F2F)),
    URGENT("Urgent", Color(0xFFFF9800)),
    HIGH("High Priority", Color(0xFFFBC02D)),
    NORMAL("Normal", Color(0xFF4CAF50))
}

fun calculatePriority(deadline: LocalDateTime): PriorityLevel {
    val now = LocalDateTime.now()
    val minutes = ChronoUnit.MINUTES.between(now, deadline)
    return when {
        minutes <= 30 -> PriorityLevel.CRITICAL
        minutes <= 120 -> PriorityLevel.URGENT
        minutes <= 360 -> PriorityLevel.HIGH
        else -> PriorityLevel.NORMAL
    }
}

fun formatRemainingTime(deadline: LocalDateTime, now: LocalDateTime): String {
    val duration = Duration.between(now, deadline)
    if (duration.isNegative || duration.isZero) return "Due Now!"
    val hours = duration.toHours()
    val minutes = duration.toMinutesPart()
    val seconds = duration.toSecondsPart()
    return if (hours > 0) {
        "Due in ${hours}h ${minutes}m"
    } else {
        "Due in ${minutes}m ${seconds}s"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyRequestScreen(navController: NavController) {
    var isSubmitted by remember { mutableStateOf(false) }
    var snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Form States
    var deadline by remember { mutableStateOf<LocalDateTime?>(null) }
    var selectedBloodGroup by remember { mutableStateOf("") }
    var selectedComponent by remember { mutableStateOf("Whole Blood") }
    var unitsRequired by remember { mutableStateOf("") }
    var patientName by remember { mutableStateOf("") }
    var patientAge by remember { mutableStateOf("") }
    var patientGender by remember { mutableStateOf("Male") }
    
    var hospitalName by remember { mutableStateOf("") }
    var hospitalAddress by remember { mutableStateOf("") }
    var hospitalContact by remember { mutableStateOf("") }
    
    var requesterName by remember { mutableStateOf("") }
    var requesterPhone by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency Blood Request", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepRed)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = SoftGrey
    ) { innerPadding ->
        Crossfade(targetState = isSubmitted, label = "form_to_tracking") { submitted ->
            if (!submitted) {
                // Form Layout
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item {
                        BloodNeededBySection(deadline) { deadline = it }
                    }
                    
                    if (deadline != null) {
                        item {
                            DynamicPriorityBadge(deadline!!)
                        }
                    }

                    item {
                        BloodRequirementSection(
                            selectedBloodGroup, { selectedBloodGroup = it },
                            selectedComponent, { selectedComponent = it },
                            unitsRequired, { unitsRequired = it },
                            patientName, { patientName = it },
                            patientAge, { patientAge = it },
                            patientGender, { patientGender = it }
                        )
                    }
                    item {
                        HospitalInfoSection(
                            hospitalName, { hospitalName = it },
                            hospitalAddress, { hospitalAddress = it },
                            hospitalContact, { hospitalContact = it }
                        )
                    }
                    item {
                        ContactDetailsSection(
                            requesterName, { requesterName = it },
                            requesterPhone, { requesterPhone = it }
                        )
                    }
                    item {
                        Button(
                            onClick = {
                                if (deadline == null || selectedBloodGroup.isEmpty() || unitsRequired.isEmpty() || hospitalName.isEmpty() || requesterPhone.isEmpty()) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Please fill all mandatory fields and set a deadline.")
                                    }
                                } else {
                                    isSubmitted = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(8.dp, RoundedCornerShape(12.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SUBMIT EMERGENCY REQUEST", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            } else {
                // Tracking & AI Match Layout
                EmergencyTrackingScreen(
                    innerPadding = innerPadding,
                    deadline = deadline!!,
                    bloodGroup = selectedBloodGroup
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
        Icon(icon, contentDescription = null, tint = DeepRed, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = DarkGrey)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BloodNeededBySection(deadline: LocalDateTime?, onDeadlineChange: (LocalDateTime) -> Unit) {
    val context = LocalContext.current
    var selectedPreset by remember { mutableStateOf<String?>(null) }
    
    val presets = listOf("ASAP", "30 Minutes", "1 Hour", "2 Hours", "3 Hours", "Today")

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader("Blood Needed By", Icons.Default.AccessTime)
            
            if (deadline != null) {
                val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a")
                Text(
                    "Target Time: ${deadline.format(formatter)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DeepRed,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            } else {
                Text("Please select when the blood is required.", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
            }

            Text("Quick Presets:", fontWeight = FontWeight.Medium, fontSize = 13.sp, color = DarkGrey)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = selectedPreset == preset,
                        onClick = {
                            selectedPreset = preset
                            val now = LocalDateTime.now()
                            val newDeadline = when(preset) {
                                "ASAP" -> now.plusMinutes(15)
                                "30 Minutes" -> now.plusMinutes(30)
                                "1 Hour" -> now.plusHours(1)
                                "2 Hours" -> now.plusHours(2)
                                "3 Hours" -> now.plusHours(3)
                                "Today" -> now.withHour(23).withMinute(59).withSecond(59)
                                else -> now
                            }
                            onDeadlineChange(newDeadline)
                        },
                        label = { Text(preset) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = {
                    selectedPreset = "Custom"
                    val cal = Calendar.getInstance()
                    DatePickerDialog(context, { _, year, month, day ->
                        TimePickerDialog(context, { _, hour, minute ->
                            val customTime = LocalDateTime.of(year, month + 1, day, hour, minute)
                            onDeadlineChange(customTime)
                        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
                    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.EditCalendar, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Select Custom Date & Time")
            }
        }
    }
}

@Composable
fun DynamicPriorityBadge(deadline: LocalDateTime) {
    val priority = calculatePriority(deadline)
    
    Card(
        colors = CardDefaults.cardColors(containerColor = priority.color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, priority.color),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = priority.color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Auto-Assigned Priority: ${priority.title}", fontWeight = FontWeight.ExtraBold, color = priority.color, fontSize = 15.sp)
                val description = when(priority) {
                    PriorityLevel.CRITICAL -> "Less than 30 minutes. Top AI matching priority."
                    PriorityLevel.URGENT -> "30 mins - 2 hours. High AI matching priority."
                    PriorityLevel.HIGH -> "2 - 6 hours. Elevated AI matching priority."
                    PriorityLevel.NORMAL -> "More than 6 hours. Standard matching priority."
                }
                Text(description, color = DarkGrey, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BloodRequirementSection(
    bg: String, onBgChange: (String) -> Unit,
    comp: String, onCompChange: (String) -> Unit,
    units: String, onUnitsChange: (String) -> Unit,
    name: String, onNameChange: (String) -> Unit,
    age: String, onAgeChange: (String) -> Unit,
    gender: String, onGenderChange: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader("Blood Requirement", Icons.Default.Bloodtype)
            
            Text("Blood Group *", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrey)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-").forEach {
                    FilterChip(
                        selected = bg == it,
                        onClick = { onBgChange(it) },
                        label = { Text(it, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = units, onValueChange = onUnitsChange,
                label = { Text("Units Required *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = name, onValueChange = onNameChange,
                label = { Text("Patient Name") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun HospitalInfoSection(
    name: String, onNameChange: (String) -> Unit,
    address: String, onAddressChange: (String) -> Unit,
    contact: String, onContactChange: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader("Hospital Information", Icons.Default.LocalHospital)
            
            OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Hospital Name *") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = address, onValueChange = onAddressChange, label = { Text("Hospital Address *") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = contact, onValueChange = onContactChange, label = { Text("Hospital Contact Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
            
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = LightRed, contentColor = DeepRed),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Auto-detect GPS Location", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ContactDetailsSection(
    name: String, onNameChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader("Contact Details", Icons.Default.ContactPhone)
            OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Requester's Name *") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = phone, onValueChange = onPhoneChange, label = { Text("Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        }
    }
}

// --------------------------------------------------------
// Post-Submission UI: Live Tracking & AI Matching
// --------------------------------------------------------

@Composable
fun EmergencyTrackingScreen(innerPadding: PaddingValues, deadline: LocalDateTime, bloodGroup: String) {
    var trackerStep by remember { mutableStateOf(1) }
    var currentTime by remember { mutableStateOf(LocalDateTime.now()) }
    
    val priority = calculatePriority(deadline)
    val formatter = DateTimeFormatter.ofPattern("MMM dd, hh:mm a")
    
    LaunchedEffect(Unit) {
        launch {
            while(true) {
                currentTime = LocalDateTime.now()
                delay(1000)
            }
        }
        delay(1000)
        trackerStep = 2 // AI Matching
        delay(2000)
        trackerStep = 3 // Donors Responding
        delay(3000)
        trackerStep = 4 // Donor Confirmed
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = priority.color),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Emergency, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${priority.title.uppercase()} REQUEST ACTIVE", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Require $bloodGroup Blood by ${deadline.format(formatter)}", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(formatRemainingTime(deadline, currentTime), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
        
        item {
            Text("Live Status", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkGrey)
            Spacer(modifier = Modifier.height(8.dp))
            LiveTrackingTimeline(trackerStep)
        }
        
        item {
            if (trackerStep >= 2) {
                Text("AI Match Results", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkGrey)
                Spacer(modifier = Modifier.height(12.dp))
                AiEmergencyMatchCard(
                    donorName = "David Miller",
                    matchPercent = 98,
                    distance = "2.3 km",
                    eta = "8 mins",
                    status = if (trackerStep >= 4) "Confirmed - Traveling" else "Contacted",
                    isConfirmed = trackerStep >= 4
                )
                Spacer(modifier = Modifier.height(12.dp))
                AiEmergencyMatchCard(
                    donorName = "Sarah Connor",
                    matchPercent = 92,
                    distance = "4.5 km",
                    eta = "15 mins",
                    status = "Standby",
                    isConfirmed = false
                )
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call Hospital", fontSize = 12.sp)
                }
                Button(onClick = {}, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = DeepRed)) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Request", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun LiveTrackingTimeline(currentStep: Int) {
    val steps = listOf("Request Created", "AI Matching Donors", "Donors Responding", "Donor Confirmed", "Donor Traveling", "Blood Donated")
    
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            steps.forEachIndexed { index, title ->
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(24.dp)) {
                        val isActive = index + 1 <= currentStep
                        val isCurrent = index + 1 == currentStep
                        
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 16.dp else 12.dp)
                                .clip(CircleShape)
                                .background(if (isActive) DeepRed else Color.LightGray)
                        )
                        if (index < steps.size - 1) {
                            Box(modifier = Modifier.width(2.dp).height(24.dp).background(if (index + 1 < currentStep) DeepRed else Color.LightGray))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = if (index + 1 == currentStep) FontWeight.Bold else FontWeight.Normal,
                        color = if (index + 1 <= currentStep) TextPrimary else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun AiEmergencyMatchCard(donorName: String, matchPercent: Int, distance: String, eta: String, status: String, isConfirmed: Boolean) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (isConfirmed) Color(0xFFE8F5E9) else Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isConfirmed) Color(0xFF4CAF50) else Color.LightGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).background(DeepRed.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = DeepRed)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(donorName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                        Text(status, fontSize = 12.sp, color = if (isConfirmed) Color(0xFF2E7D32) else TextSecondary, fontWeight = FontWeight.Medium)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$matchPercent%", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = DeepRed)
                    Text("Match", fontSize = 10.sp, color = TextSecondary)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(distance, fontSize = 13.sp, color = TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = DeepRed)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ETA: $eta", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepRed)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {}, modifier = Modifier.weight(1f).height(36.dp), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call", fontSize = 12.sp)
                }
                Button(onClick = {}, modifier = Modifier.weight(1f).height(36.dp), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))) {
                    Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Msg", fontSize = 12.sp)
                }
                if (isConfirmed) {
                    Button(onClick = {}, modifier = Modifier.weight(1f).height(36.dp), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.buttonColors(containerColor = DarkGrey)) {
                        Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
