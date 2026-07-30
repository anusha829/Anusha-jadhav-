package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class Language(val code: String, val name: String, val nativeName: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultilingualScreen(navController: NavController) {
    val primaryRed = Color(0xFFFF5A5F)
    val backgroundWhite = Color(0xFFFAFAFA)
    val textDark = Color(0xFF111827)
    val textGray = Color(0xFF6B7280)
    
    var selectedLanguage by remember { mutableStateOf("en") }

    val languages = listOf(
        Language("en", "English", "English"),
        Language("hi", "Hindi", "हिन्दी"),
        Language("te", "Telugu", "తెలుగు"),
        Language("ta", "Tamil", "தமிழ்"),
        Language("kn", "Kannada", "ಕನ್ನಡ"),
        Language("mr", "Marathi", "मराठी")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Language", fontWeight = FontWeight.Bold, color = textDark) },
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
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(primaryRed.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Translate, contentDescription = null, tint = primaryRed)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Choose your preferred language for the application interface.",
                        color = textDark,
                        fontSize = 14.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(languages.size) { index ->
                    val lang = languages[index]
                    val isSelected = selectedLanguage == lang.code
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if(isSelected) primaryRed.copy(alpha = 0.05f) else Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = if(isSelected) 0.dp else 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clickable { selectedLanguage = lang.code }
                    ) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                                Text(lang.nativeName, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = textDark)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(lang.name, fontSize = 12.sp, color = textGray)
                            }
                            
                            if (isSelected) {
                                Icon(
                                    Icons.Default.CheckCircle, 
                                    contentDescription = null, 
                                    tint = primaryRed,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
