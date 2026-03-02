package com.example.kotlin1.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kotlin1.ui.theme.Kotlin1Theme

class HomeScreen : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Kotlin1Theme {
                HomeScreenBody()
            }
        }
    }
}

@Composable
fun HomeScreenBody() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Welcome to Quizzy Bee", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { /* Navigate to QuizActivity */ }, modifier = Modifier.fillMaxWidth()) {
                Text("Start Quiz")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(onClick = { /* Navigate to DashboardActivity */ }, modifier = Modifier.fillMaxWidth()) {
                Text("Dashboard")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    Kotlin1Theme {
        HomeScreenBody()
    }
}
