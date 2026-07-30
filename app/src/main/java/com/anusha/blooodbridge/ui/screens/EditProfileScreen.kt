package com.anusha.blooodbridge.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // Form states
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var expandedGender by remember { mutableStateOf(false) }
    var dob by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var expandedBloodGroup by remember { mutableStateOf(false) }
    var weight by remember { mutableStateOf("") }
    var currentCondition by remember { mutableStateOf("") }
    var medicalHistory by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var chronicDiseases by remember { mutableStateOf("") }
    var currentMedications by remember { mutableStateOf("") }
    var alcoholConsumption by remember { mutableStateOf("") }
    var smokingHabit by remember { mutableStateOf("") }
    var regularExercise by remember { mutableStateOf("") }
    var dietPreference by remember { mutableStateOf("") }
    var sleepPattern by remember { mutableStateOf("") }
    var emergencyContact by remember { mutableStateOf("") }
    var preferredRadius by remember { mutableStateOf("") }
    var availableForUrgent by remember { mutableStateOf(false) }
    var eligibleToDonate by remember { mutableStateOf(true) }

    // Fetch existing data
    LaunchedEffect(Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            try {
                val doc = firestore.collection("users").document(currentUser.uid).get().await()
                if (doc.exists()) {
                    age = doc.getString("age") ?: ""
                    gender = doc.getString("gender") ?: ""
                    dob = doc.getString("dob") ?: ""
                    location = doc.getString("location") ?: ""
                    bloodGroup = doc.getString("bloodGroup") ?: ""
                    weight = doc.getString("weight") ?: ""
                    currentCondition = doc.getString("currentCondition") ?: ""
                    medicalHistory = doc.getString("medicalHistory") ?: ""
                    allergies = doc.getString("allergies") ?: ""
                    chronicDiseases = doc.getString("chronicDiseases") ?: ""
                    currentMedications = doc.getString("currentMedications") ?: ""
                    alcoholConsumption = doc.getString("alcoholConsumption") ?: ""
                    smokingHabit = doc.getString("smokingHabit") ?: ""
                    regularExercise = doc.getString("regularExercise") ?: ""
                    dietPreference = doc.getString("dietPreference") ?: ""
                    sleepPattern = doc.getString("sleepPattern") ?: ""
                    emergencyContact = doc.getString("emergencyContact") ?: ""
                    preferredRadius = doc.getString("preferredRadius") ?: ""
                    availableForUrgent = doc.getBoolean("availableForUrgent") ?: false
                    eligibleToDonate = doc.getBoolean("eligibleToDonate") ?: true
                }
            } catch (e: Exception) {
                // Ignore error and show empty form
            }
        }
        isLoading = false
    }

    val backgroundBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE1F5FE)))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontWeight = FontWeight.Bold, color = Color(0xFF111827)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF111827))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF2196F3))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Basic Information", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2196F3))
                    
                    val calendar = java.util.Calendar.getInstance()
                    val datePickerDialog = android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            val selectedDate = java.util.Calendar.getInstance()
                            selectedDate.set(year, month, dayOfMonth)
                            val today = java.util.Calendar.getInstance()
                            if (selectedDate.after(today)) {
                                Toast.makeText(context, "DOB cannot be a future date", Toast.LENGTH_SHORT).show()
                            } else {
                                dob = "$dayOfMonth/${month + 1}/$year"
                                var calculatedAge = today.get(java.util.Calendar.YEAR) - selectedDate.get(java.util.Calendar.YEAR)
                                if (today.get(java.util.Calendar.DAY_OF_YEAR) < selectedDate.get(java.util.Calendar.DAY_OF_YEAR)) {
                                    calculatedAge--
                                }
                                age = calculatedAge.toString()
                            }
                        },
                        calendar.get(java.util.Calendar.YEAR),
                        calendar.get(java.util.Calendar.MONTH),
                        calendar.get(java.util.Calendar.DAY_OF_MONTH)
                    )
                    
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (dob.isNotEmpty()) "$dob (Age: $age)" else "",
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Date of Birth") },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = "Select DOB") }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { datePickerDialog.show() })
                    }
                    
                    ExposedDropdownMenuBox(
                        expanded = expandedGender,
                        onExpandedChange = { expandedGender = !expandedGender }
                    ) {
                        OutlinedTextField(
                            value = gender,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Gender *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGender) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedGender,
                            onDismissRequest = { expandedGender = false }
                        ) {
                            listOf("Male", "Female", "Other").forEach { g ->
                                DropdownMenuItem(
                                    text = { Text(g) },
                                    onClick = {
                                        gender = g
                                        expandedGender = false
                                    }
                                )
                            }
                        }
                    }
                    
                    ExposedDropdownMenuBox(
                        expanded = expandedBloodGroup,
                        onExpandedChange = { expandedBloodGroup = !expandedBloodGroup }
                    ) {
                        OutlinedTextField(
                            value = bloodGroup,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Blood Group") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBloodGroup) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedBloodGroup,
                            onDismissRequest = { expandedBloodGroup = false }
                        ) {
                            listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-").forEach { bg ->
                                DropdownMenuItem(
                                    text = { Text(bg) },
                                    onClick = {
                                        bloodGroup = bg
                                        expandedBloodGroup = false
                                    }
                                )
                            }
                        }
                    }
                    
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location (e.g. Hyderabad, IN)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (e.g. 65 kg)") }, modifier = Modifier.fillMaxWidth())

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Text("Health Information", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2196F3))
                    OutlinedTextField(value = currentCondition, onValueChange = { currentCondition = it }, label = { Text("Current Condition") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = medicalHistory, onValueChange = { medicalHistory = it }, label = { Text("Medical History") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = chronicDiseases, onValueChange = { chronicDiseases = it }, label = { Text("Chronic Diseases") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = currentMedications, onValueChange = { currentMedications = it }, label = { Text("Current Medications") }, modifier = Modifier.fillMaxWidth())

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Text("Lifestyle & Eligibility", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2196F3))
                    OutlinedTextField(value = alcoholConsumption, onValueChange = { alcoholConsumption = it }, label = { Text("Alcohol Consumption") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = smokingHabit, onValueChange = { smokingHabit = it }, label = { Text("Smoking Habit") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = regularExercise, onValueChange = { regularExercise = it }, label = { Text("Regular Exercise") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dietPreference, onValueChange = { dietPreference = it }, label = { Text("Diet Preference") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = sleepPattern, onValueChange = { sleepPattern = it }, label = { Text("Sleep Pattern") }, modifier = Modifier.fillMaxWidth())
                    
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Eligible to Donate Blood?", fontSize = 16.sp, color = Color(0xFF111827))
                        Switch(checked = eligibleToDonate, onCheckedChange = { eligibleToDonate = it })
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Text("Emergency Information", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2196F3))
                    OutlinedTextField(value = emergencyContact, onValueChange = { emergencyContact = it }, label = { Text("Emergency Contact") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = preferredRadius, onValueChange = { preferredRadius = it }, label = { Text("Preferred Radius") }, modifier = Modifier.fillMaxWidth())

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Available for Urgent Requests?", fontSize = 16.sp, color = Color(0xFF111827))
                        Switch(checked = availableForUrgent, onCheckedChange = { availableForUrgent = it })
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (dob.isEmpty() || bloodGroup.isEmpty() || gender.isEmpty()) {
                                Toast.makeText(context, "Please provide Date of Birth, Gender, and Blood Group", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val currentUser = auth.currentUser
                            if (currentUser != null) {
                                isSaving = true
                                coroutineScope.launch {
                                    try {
                                        val dataToUpdate = mapOf(
                                            "age" to age,
                                            "gender" to gender,
                                            "dob" to dob,
                                            "location" to location,
                                            "bloodGroup" to bloodGroup,
                                            "weight" to weight,
                                            "currentCondition" to currentCondition,
                                            "medicalHistory" to medicalHistory,
                                            "allergies" to allergies,
                                            "chronicDiseases" to chronicDiseases,
                                            "currentMedications" to currentMedications,
                                            "alcoholConsumption" to alcoholConsumption,
                                            "smokingHabit" to smokingHabit,
                                            "regularExercise" to regularExercise,
                                            "dietPreference" to dietPreference,
                                            "sleepPattern" to sleepPattern,
                                            "emergencyContact" to emergencyContact,
                                            "preferredRadius" to preferredRadius,
                                            "availableForUrgent" to availableForUrgent,
                                            "eligibleToDonate" to eligibleToDonate
                                        )
                                        firestore.collection("users").document(currentUser.uid)
                                            .update(dataToUpdate)
                                            .await()
                                        
                                        Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Failed to update profile", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Save Changes", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}
