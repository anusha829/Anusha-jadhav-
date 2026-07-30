package com.anusha.blooodbridge.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.anusha.blooodbridge.utils.NetworkUtils
import kotlinx.coroutines.delay

sealed class BloodBankUiState {
    object Loading : BloodBankUiState()
    object Offline : BloodBankUiState()
    data class Success(val banks: List<BloodBankInfo>) : BloodBankUiState()
    object Empty : BloodBankUiState()
    data class Error(val message: String) : BloodBankUiState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloodBankScreen(navController: NavController) {
    val primaryRed = Color(0xFFFF5A5F)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)
    val context = LocalContext.current

    var uiState by remember { mutableStateOf<BloodBankUiState>(BloodBankUiState.Loading) }

    fun loadData() {
        uiState = BloodBankUiState.Loading
        if (!NetworkUtils.isNetworkAvailable(context)) {
            uiState = BloodBankUiState.Offline
            return
        }
        
        // Simulate API Call
        try {
            val dummyBanks = listOf(
                BloodBankInfo("City Central Blood Bank", "1.2 km away", true, "+1 234 567 8900", listOf("A+", "O+", "B-"), LatLng(17.3850, 78.4867)),
                BloodBankInfo("Red Cross Foundation", "3.5 km away", true, "+1 987 654 3210", listOf("O-", "AB+", "B+"), LatLng(17.4000, 78.4500)),
                BloodBankInfo("Metro Life Care", "5.0 km away", false, "+1 555 123 4567", listOf("A-", "O+", "AB-"), LatLng(17.4200, 78.4000))
            )
            uiState = if (dummyBanks.isNotEmpty()) {
                BloodBankUiState.Success(dummyBanks)
            } else {
                BloodBankUiState.Empty
            }
        } catch (e: Exception) {
            Log.e("BloodBankScreen", "Error loading data", e)
            uiState = BloodBankUiState.Error("An unexpected error occurred.")
        }
    }

    LaunchedEffect(Unit) {
        delay(1000) // Simulate network delay
        loadData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Blood Banks", fontWeight = FontWeight.Bold, color = textDark) },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is BloodBankUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = primaryRed)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Finding nearby blood banks...", color = textGray)
                    }
                }
                is BloodBankUiState.Offline -> {
                    StateMessage(
                        icon = Icons.Default.WifiOff,
                        title = "No Internet Connection",
                        message = "Please check your network settings and try again.",
                        onRetry = { loadData() },
                        primaryRed = primaryRed
                    )
                }
                is BloodBankUiState.Error -> {
                    StateMessage(
                        icon = Icons.Default.ErrorOutline,
                        title = "Oops!",
                        message = state.message,
                        onRetry = { loadData() },
                        primaryRed = primaryRed
                    )
                }
                is BloodBankUiState.Empty -> {
                    StateMessage(
                        icon = Icons.Default.SearchOff,
                        title = "No Results Found",
                        message = "We couldn't find any blood banks in this area.",
                        onRetry = { loadData() },
                        primaryRed = primaryRed
                    )
                }
                is BloodBankUiState.Success -> {
                    BloodBankSuccessContent(
                        banks = state.banks,
                        primaryRed = primaryRed,
                        textDark = textDark,
                        textGray = textGray
                    )
                }
            }
        }
    }
}

@Composable
fun StateMessage(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, message: String, onRetry: () -> Unit, primaryRed: Color) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color(0xFF9CA3AF))
        Spacer(modifier = Modifier.height(16.dp))
        Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF111827))
        Spacer(modifier = Modifier.height(8.dp))
        Text(message, fontSize = 14.sp, color = Color(0xFF6B7280), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Retry")
        }
    }
}

@Composable
fun BloodBankSuccessContent(banks: List<BloodBankInfo>, primaryRed: Color, textDark: Color, textGray: Color) {
    val hyderabad = LatLng(17.3850, 78.4867)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(hyderabad, 12f)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Map Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {
                banks.forEach { bank ->
                    Marker(
                        state = MarkerState(position = bank.location),
                        title = bank.name,
                        snippet = bank.distance
                    )
                }
            }
            
            // Search overlay
            OutlinedTextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Search by area or pincode", color = textGray) },
                leadingIcon = { Icon(Icons.Default.Search, tint = primaryRed, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(8.dp, RoundedCornerShape(20.dp))
                    .background(Color.White, RoundedCornerShape(20.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                singleLine = true
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            "Available Centers", 
            fontWeight = FontWeight.ExtraBold, 
            fontSize = 18.sp, 
            color = textDark,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(banks) { bank ->
                BloodBankCard(bank = bank, primaryRed = primaryRed, textDark = textDark, textGray = textGray)
            }
        }
    }
}

data class BloodBankInfo(
    val name: String,
    val distance: String,
    val isOpen: Boolean,
    val contact: String,
    val bloodGroups: List<String>,
    val location: LatLng
)

@Composable
fun BloodBankCard(bank: BloodBankInfo, primaryRed: Color, textDark: Color, textGray: Color) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(bank.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(bank.distance, fontSize = 14.sp, color = textGray)
                }
                
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (bank.isOpen) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                ) {
                    Text(
                        if (bank.isOpen) "Open" else "Closed",
                        color = if (bank.isOpen) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                bank.bloodGroups.forEach { group ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = primaryRed.copy(alpha = 0.1f)
                    ) {
                        Text(
                            group,
                            color = primaryRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = textGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(bank.contact, fontSize = 14.sp, color = textGray)
                }
                
                OutlinedButton(
                    onClick = { /* Call logic */ },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Call", color = primaryRed)
                }
            }
        }
    }
}
