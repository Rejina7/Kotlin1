package com.example.kotlin1.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlin1.ui.theme.Kotlin1Theme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Kotlin1Theme {
                DashboardScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    var historyList by remember { mutableStateOf(listOf<HistoryItem>()) }
    var totalPoints by remember { mutableIntStateOf(0) }
    var userName by remember { mutableStateOf("User") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val rootRef = FirebaseDatabase.getInstance("https://appkotlin-22fbb-default-rtdb.asia-southeast1.firebasedatabase.app/").reference
            
            // 1. Fetch User Name
            rootRef.child("users").child(userId).child("name").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    userName = snapshot.value?.toString() ?: "User"
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            // 2. Fetch Quiz History
            rootRef.child("history").child(userId).addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<HistoryItem>()
                    var points = 0
                    for (snap in snapshot.children) {
                        val title = snap.child("title").value.toString()
                        val score = snap.child("score").value.toString().toIntOrNull() ?: 0
                        val date = snap.child("date").value.toString()
                        val p = snap.child("points").value.toString().toIntOrNull() ?: 0
                        points += p
                        list.add(HistoryItem(title, score, date))
                    }
                    historyList = list.reversed()
                    totalPoints = points
                    isLoading = false
                }
                override fun onCancelled(error: DatabaseError) { isLoading = false }
            })
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("MY PERFORMANCE", fontWeight = FontWeight.Black, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = { context.startActivity(Intent(context, HomeScreen::class.java)) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item { ProfileSection(userName) }
                item { StatsRow(historyList.size, totalPoints) }
                item {
                    Text(
                        text = "Recent Quizzes",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                if (historyList.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        ) {
                            Text(
                                "No quizzes attempted yet. Start your first quiz today!",
                                modifier = Modifier.padding(24.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    items(historyList) { item -> HistoryCard(item) }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
fun ProfileSection(name: String) {
    val gradient = Brush.horizontalGradient(listOf(Color(0xFF6200EE), Color(0xFF03DAC5)))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(modifier = Modifier.background(gradient).padding(28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(56.dp), shape = CircleShape, color = Color.White.copy(0.2f)) {
                    Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.padding(12.dp))
                }
                Spacer(modifier = Modifier.width(20.dp))
                Column {
                    Text("Welcome back,", color = Color.White.copy(0.7f), fontSize = 14.sp)
                    Text(name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
fun StatsRow(count: Int, points: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatBox("Quizzes", count.toString(), Icons.Default.CheckCircle, Color(0xFF4CAF50), Modifier.weight(1f))
        StatBox("Points", if (points >= 1000) "${(points/1000f)}k" else points.toString(), Icons.Default.Star, Color(0xFFFFC107), Modifier.weight(1f))
    }
}

@Composable
fun StatBox(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(0.05f))
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontWeight = FontWeight.Black, fontSize = 22.sp)
            Text(label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun HistoryCard(item: HistoryItem) {
    val color = when {
        item.score >= 80 -> Color(0xFF4CAF50)
        item.score >= 50 -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(12.dp), color = color.copy(0.1f), modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Info, null, tint = color, modifier = Modifier.padding(12.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(item.date, fontSize = 12.sp, color = Color.Gray)
            }
            Text("${item.score}%", fontWeight = FontWeight.Black, color = color, fontSize = 18.sp)
        }
    }
}

data class HistoryItem(val title: String, val score: Int, val date: String)
