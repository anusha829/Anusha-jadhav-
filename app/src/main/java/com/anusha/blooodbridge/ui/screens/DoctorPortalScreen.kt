package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

enum class DoctorPortalState {
    LOGIN, REGISTRATION, PENDING_VERIFICATION, DASHBOARD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorPortalScreen(navController: NavController) {
    val primaryBlue = Color(0xFF1E88E5)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    
    var portalState by remember { mutableStateOf(DoctorPortalState.LOGIN) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Doctor Portal", fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (portalState == DoctorPortalState.LOGIN) {
                            navController.popBackStack() 
                        } else {
                            portalState = DoctorPortalState.LOGIN
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = textDark)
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
            when (portalState) {
                DoctorPortalState.LOGIN -> DoctorLoginView(primaryBlue, onNavigateRegister = { portalState = DoctorPortalState.REGISTRATION }, onLoginSuccess = { portalState = DoctorPortalState.DASHBOARD })
                DoctorPortalState.REGISTRATION -> DoctorRegistrationView(primaryBlue, onSubmit = { portalState = DoctorPortalState.PENDING_VERIFICATION })
                DoctorPortalState.PENDING_VERIFICATION -> PendingVerificationView(primaryBlue) { portalState = DoctorPortalState.LOGIN }
                DoctorPortalState.DASHBOARD -> DoctorDashboardView(primaryBlue) { portalState = DoctorPortalState.LOGIN }
            }
        }
    }
}

@Composable
fun DoctorLoginView(primaryBlue: Color, onNavigateRegister: () -> Unit, onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Outlined.MedicalInformation, contentDescription = null, tint = primaryBlue, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Welcome, Doctor", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF111827))
        Text("Login to manage your practice and patients", fontSize = 14.sp, color = Color(0xFF6B7280), textAlign = TextAlign.Center)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text("Forgot Password?", color = primaryBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.End).clickable { })
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onLoginSuccess,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
        ) {
            Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("New to BloodBridge? ", color = Color(0xFF6B7280))
            Text("Register Here", color = primaryBlue, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onNavigateRegister() })
        }
    }
}

@Composable
fun DoctorRegistrationView(primaryBlue: Color, onSubmit: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Doctor Registration", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF111827))
        Text("Provide your details to get verified.", fontSize = 14.sp, color = Color(0xFF6B7280))
        Spacer(modifier = Modifier.height(24.dp))
        
        // Form Fields (Placeholders for UI demonstration)
        val fields = listOf(
            "Full Name", "Gender", "Date of Birth", "Mobile Number", "Email Address",
            "Medical Registration Number (*)", "Medical Council Name", "Qualification (MBBS, MD...)",
            "Specialization", "Years of Experience", "Hospital/Clinic Name", "Clinic Address",
            "Consultation Timings", "Languages Spoken", "Consultation Fee"
        )
        
        fields.forEach { field ->
            OutlinedTextField(
                value = "",
                onValueChange = {},
                label = { Text(field) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        Text("Document Uploads", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Outlined.UploadFile, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Upload Medical Registration Certificate")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Outlined.UploadFile, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Upload Government ID")
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = "", onValueChange = {}, label = { Text("Create Password") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = "", onValueChange = {}, label = { Text("Confirm Password") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = true, onCheckedChange = {})
            Text("I accept the Terms & Conditions", fontSize = 14.sp)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
        ) {
            Text("Submit Registration", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun PendingVerificationView(primaryBlue: Color, onBackToLogin: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Outlined.PendingActions, contentDescription = null, tint = primaryBlue, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Registration Submitted!", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF111827))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Your account is currently Pending Verification. Our admin team will verify your medical registration details. You will be notified once approved.",
            fontSize = 14.sp, color = Color(0xFF6B7280), textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onBackToLogin,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
        ) {
            Text("Return to Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DoctorDashboardView(primaryBlue: Color, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Dr. Sarah Jenkins", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text("Cardiologist • City Heart Institute", fontSize = 14.sp, color = Color(0xFF6B7280))
            }
            Box(modifier = Modifier.size(48.dp).background(Color(0xFFE5E7EB), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, contentDescription = null)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Status Toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Current Status", fontWeight = FontWeight.Bold)
                    Text("Available to receive appointments", fontSize = 12.sp, color = Color(0xFF4CAF50))
                }
                Switch(checked = true, onCheckedChange = {})
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))
        
        val actions = listOf(
            Triple("Appointments", Icons.Default.EventNote, Color(0xFF1E88E5)),
            Triple("Patient Details", Icons.Default.People, Color(0xFF43A047)),
            Triple("Manage Profile", Icons.Default.ManageAccounts, Color(0xFF8E24AA)),
            Triple("Edit Fees", Icons.Default.Payments, Color(0xFFF4511E)),
            Triple("Notifications", Icons.Default.Notifications, Color(0xFF3949AB)),
            Triple("Earnings", Icons.Default.AccountBalanceWallet, Color(0xFF00897B))
        )
        
        // Grid
        for(i in actions.indices step 2) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DashboardCard(actions[i], Modifier.weight(1f))
                if (i + 1 < actions.size) {
                    DashboardCard(actions[i+1], Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun DashboardCard(item: Triple<String, androidx.compose.ui.graphics.vector.ImageVector, Color>, modifier: Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.height(100.dp).clickable { }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(item.second, contentDescription = null, tint = item.third, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.first, fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}
