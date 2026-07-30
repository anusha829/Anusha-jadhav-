package com.anusha.blooodbridge.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.Delete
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateHealthScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    var testReportHb by remember { mutableStateOf("") }
    var testReportBloodGroup by remember { mutableStateOf("") }
    var testReportBp by remember { mutableStateOf("") }
    var testReportHiv by remember { mutableStateOf("") }
    var testReportHbsag by remember { mutableStateOf("") }
    var testReportHcv by remember { mutableStateOf("") }
    var testReportMalaria by remember { mutableStateOf("") }
    var testReportWeight by remember { mutableStateOf("") }
    var testReportTemp by remember { mutableStateOf("") }
    var testReportLastDonation by remember { mutableStateOf("") }
    
    var eligibleToDonate by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            try {
                val doc = firestore.collection("users").document(currentUser.uid).get().await()
                if (doc.exists()) {
                    testReportHb = doc.getString("testReportHb") ?: ""
                    testReportBloodGroup = doc.getString("testReportBloodGroup") ?: ""
                    testReportBp = doc.getString("testReportBp") ?: ""
                    testReportHiv = doc.getString("testReportHiv") ?: ""
                    testReportHbsag = doc.getString("testReportHbsag") ?: ""
                    testReportHcv = doc.getString("testReportHcv") ?: ""
                    testReportMalaria = doc.getString("testReportMalaria") ?: ""
                    testReportWeight = doc.getString("testReportWeight") ?: ""
                    testReportTemp = doc.getString("testReportTemp") ?: ""
                    testReportLastDonation = doc.getString("testReportLastDonation") ?: ""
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
                title = { Text("Update Health", fontWeight = FontWeight.Bold, color = Color(0xFF111827)) },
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
                    Text("Medical Test Reports", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2196F3))
                    Text("Upload your blood donation screening reports below to become eligible to donate blood.", fontSize = 14.sp, color = Color.Gray)
                    
                    MedicalTestReportItem("Hemoglobin (Hb) Test", testReportHb) { testReportHb = it }
                    MedicalTestReportItem("Blood Group Verification", testReportBloodGroup) { testReportBloodGroup = it }
                    MedicalTestReportItem("Blood Pressure (BP)", testReportBp) { testReportBp = it }
                    MedicalTestReportItem("HIV Test", testReportHiv) { testReportHiv = it }
                    MedicalTestReportItem("Hepatitis B (HBsAg)", testReportHbsag) { testReportHbsag = it }
                    MedicalTestReportItem("Hepatitis C (HCV)", testReportHcv) { testReportHcv = it }
                    MedicalTestReportItem("Malaria Test (Optional)", testReportMalaria) { testReportMalaria = it }
                    MedicalTestReportItem("Weight", testReportWeight) { testReportWeight = it }
                    MedicalTestReportItem("Body Temperature", testReportTemp) { testReportTemp = it }
                    MedicalTestReportItem("Last Blood Donation Date", testReportLastDonation) { testReportLastDonation = it }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Eligible to Donate Blood?", fontSize = 16.sp, color = Color(0xFF111827))
                        Switch(
                            checked = eligibleToDonate, 
                            onCheckedChange = { 
                                val allRequiredUploaded = testReportHb.isNotEmpty() && 
                                    testReportBloodGroup.isNotEmpty() && 
                                    testReportBp.isNotEmpty() && 
                                    testReportHiv.isNotEmpty() && 
                                    testReportHbsag.isNotEmpty() && 
                                    testReportHcv.isNotEmpty() && 
                                    testReportWeight.isNotEmpty() && 
                                    testReportTemp.isNotEmpty() && 
                                    testReportLastDonation.isNotEmpty()
                                    
                                if (it && !allRequiredUploaded) {
                                    Toast.makeText(context, "Please upload all required medical test reports first.", Toast.LENGTH_LONG).show()
                                } else {
                                    eligibleToDonate = it 
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val currentUser = auth.currentUser
                            if (currentUser != null) {
                                isSaving = true
                                coroutineScope.launch {
                                    try {
                                        val dataToUpdate = mapOf(
                                            "testReportHb" to testReportHb,
                                            "testReportBloodGroup" to testReportBloodGroup,
                                            "testReportBp" to testReportBp,
                                            "testReportHiv" to testReportHiv,
                                            "testReportHbsag" to testReportHbsag,
                                            "testReportHcv" to testReportHcv,
                                            "testReportMalaria" to testReportMalaria,
                                            "testReportWeight" to testReportWeight,
                                            "testReportTemp" to testReportTemp,
                                            "testReportLastDonation" to testReportLastDonation,
                                            "eligibleToDonate" to eligibleToDonate
                                        )
                                        firestore.collection("users").document(currentUser.uid)
                                            .update(dataToUpdate)
                                            .await()
                                        
                                        Toast.makeText(context, "Health records updated successfully!", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Failed to update records", Toast.LENGTH_SHORT).show()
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

@Composable
fun MedicalTestReportItem(
    title: String,
    uri: String,
    onUriChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { newUri: Uri? ->
        newUri?.let { onUriChanged(it.toString()) }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF111827))
                if (uri.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Uploaded", tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Uploaded", color = Color(0xFF4CAF50), fontSize = 12.sp)
                    }
                } else {
                    Text("Pending", color = Color.Red, fontSize = 12.sp)
                }
            }
            if (uri.isEmpty()) {
                TextButton(onClick = { launcher.launch("*/*") }) {
                    Text("Upload", color = Color(0xFF2196F3))
                }
            } else {
                Row {
                    TextButton(onClick = { 
                        try {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse(uri)
                                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Could not open file", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text("View", color = Color(0xFF2196F3))
                    }
                    TextButton(onClick = { launcher.launch("*/*") }) {
                        Text("Replace", color = Color(0xFF2196F3))
                    }
                    IconButton(onClick = { onUriChanged("") }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }
        }
    }
}
