package com.anusha.blooodbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class Reward(val title: String, val description: String, val pointsRequired: Int, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsScreen(navController: NavController) {
    val myPoints = 450
    
    val rewards = listOf(
        Reward("Free Health Checkup", "Comprehensive blood test & checkup at partner clinics.", 300, Icons.Default.LocalHospital),
        Reward("Coffee Voucher", "Get a free coffee at Starbucks.", 150, Icons.Default.CardGiftcard),
        Reward("Hero Badge", "Exclusive app badge showing your dedication.", 500, Icons.Default.EmojiEvents),
        Reward("Movie Ticket", "1 Free movie ticket at AMC.", 800, Icons.Default.Star)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Rewards") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFCF9F9)
                )
            )
        },
        containerColor = Color(0xFFFCF9F9)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDCB6E)),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = "Trophy", modifier = Modifier.size(64.dp), tint = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$myPoints",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text("Total Points", color = Color.White, fontSize = 16.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Redeem Rewards",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(rewards) { reward ->
                    RewardCard(reward, myPoints)
                }
            }
        }
    }
}

@Composable
fun RewardCard(reward: Reward, currentPoints: Int) {
    val canRedeem = currentPoints >= reward.pointsRequired
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFFFDCB6E).copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(reward.icon, contentDescription = null, tint = Color(0xFFE1B12C))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reward.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = reward.description, fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${reward.pointsRequired} pts required", 
                    fontSize = 12.sp, 
                    fontWeight = FontWeight.Bold,
                    color = if (canRedeem) Color(0xFF2ED573) else Color(0xFFFF4757)
                )
            }
            
            Button(
                onClick = { /* Redeem */ },
                enabled = canRedeem,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFDCB6E),
                    disabledContainerColor = Color(0xFFF1F2F6)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Redeem", color = if (canRedeem) Color.White else Color.Gray)
            }
        }
    }
}
