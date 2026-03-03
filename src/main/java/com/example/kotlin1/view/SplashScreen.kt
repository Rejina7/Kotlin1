package com.example.kotlin1.view

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.kotlin1.repository.QuestionRepo
import com.example.kotlin1.ui.theme.Kotlin1Theme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.*

class SplashScreen : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Kotlin1Theme {
                SplashScreenBody()
            }
        }

        val questionRepo = QuestionRepo()
        val auth = FirebaseAuth.getInstance()

        // 1. Launch seeding in a separate background job (DO NOT WAIT)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                questionRepo.seedDatabase()
            } catch (e: Exception) {
                Log.e("SplashScreen", "Seeding error: ${e.message}")
            }
        }

        // 2. Navigation timer (Always finishes in 1.5s)
        lifecycleScope.launch {
            delay(1500)
            
            val targetActivity = if (auth.currentUser != null) {
                HomeScreen::class.java
            } else {
                LoginActivity::class.java
            }
            
            startActivity(Intent(this@SplashScreen, targetActivity))
            finish()
        }
    }
}

@Composable
fun SplashScreenBody() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Quizzy Bee",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    }
}
