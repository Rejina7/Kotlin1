package com.example.kotlin1.view

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlin1.model.QuestionModel
import com.example.kotlin1.repository.QuestionRepo
import com.example.kotlin1.ui.theme.Kotlin1Theme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

class QuizActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val categoryId = intent.getStringExtra("CATEGORY_ID") ?: "general"
        val questionRepo = QuestionRepo()

        setContent {
            Kotlin1Theme {
                var questions by remember { mutableStateOf(listOf<QuestionModel>()) }
                var currentIndex by remember { mutableStateOf(0) }
                var score by remember { mutableStateOf(0) }
                var isLoading by remember { mutableStateOf(true) }
                var quizFinished by remember { mutableStateOf(false) }
                var userName by remember { mutableStateOf("User") }

                LaunchedEffect(categoryId) {
                    // Fetch User Name for the result screen
                    val userId = FirebaseAuth.getInstance().currentUser?.uid
                    if (userId != null) {
                        FirebaseDatabase.getInstance("https://appkotlin-22fbb-default-rtdb.asia-southeast1.firebasedatabase.app/")
                            .reference.child("users").child(userId).child("name")
                            .addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(snapshot: DataSnapshot) {
                                    userName = snapshot.value?.toString() ?: "User"
                                }
                                override fun onCancelled(error: DatabaseError) {}
                            })
                    }

                    // Fetch Questions
                    questionRepo.fetchQuestionsByCategory(categoryId) { fetched ->
                        questions = fetched
                        isLoading = false
                    }
                }

                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when {
                        isLoading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(strokeCap = StrokeCap.Round)
                            }
                        }
                        !quizFinished && currentIndex < questions.size -> {
                            QuizScreen(
                                question = questions[currentIndex],
                                currentIndex = currentIndex,
                                totalQuestions = questions.size,
                                onAnswerSelected = { selectedIndex ->
                                    if (selectedIndex == questions[currentIndex].answerIndex) score++
                                    if (currentIndex + 1 < questions.size) currentIndex++
                                    else {
                                        saveResult(categoryId, score, questions.size)
                                        quizFinished = true
                                    }
                                },
                                onTimeOut = {
                                    if (currentIndex + 1 < questions.size) currentIndex++
                                    else {
                                        saveResult(categoryId, score, questions.size)
                                        quizFinished = true
                                    }
                                }
                            )
                        }
                        else -> {
                            QuizResultScreen(userName = userName, score = score, total = questions.size)
                        }
                    }
                }
            }
        }
    }

    private fun saveResult(category: String, score: Int, total: Int) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance("https://appkotlin-22fbb-default-rtdb.asia-southeast1.firebasedatabase.app/").reference
        
        val resultId = database.child("history").child(userId).push().key ?: return
        val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        
        val historyItem = mapOf(
            "title" to category.replaceFirstChar { it.uppercase() },
            "score" to ((score.toFloat() / total) * 100).toInt(),
            "date" to date,
            "points" to (score * 10)
        )
        
        database.child("history").child(userId).child(resultId).setValue(historyItem)
    }
}

@Composable
fun QuizScreen(
    question: QuestionModel,
    currentIndex: Int,
    totalQuestions: Int,
    onAnswerSelected: (Int) -> Unit,
    onTimeOut: () -> Unit
) {
    var timeLeft by remember(question) { mutableIntStateOf(15) }

    LaunchedEffect(question) {
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        onTimeOut()
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question ${currentIndex + 1} of $totalQuestions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            
            Surface(
                color = if (timeLeft < 5) Color(0xFFFFEBEE) else Color(0xFFF1F8E9),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp), tint = if (timeLeft < 5) Color.Red else Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${timeLeft}s", fontWeight = FontWeight.Black, color = if (timeLeft < 5) Color.Red else Color(0xFF2E7D32))
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = (currentIndex + 1).toFloat() / totalQuestions,
            modifier = Modifier.fillMaxWidth().height(10.dp),
            strokeCap = StrokeCap.Round,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(40.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Text(
                text = question.question,
                modifier = Modifier.padding(32.dp),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            question.options.forEachIndexed { index, option ->
                Button(
                    onClick = { onAnswerSelected(index) },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF7F7F7), contentColor = Color.Black),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(text = option, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun QuizResultScreen(userName: String, score: Int, total: Int) {
    val context = LocalContext.current
    val percentage = if (total > 0) (score.toFloat() / total * 100).toInt() else 0

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(120.dp), tint = Color(0xFF4CAF50))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Great job, $userName!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Text("You've completed the quiz.", color = Color.Gray)
        
        Spacer(modifier = Modifier.height(40.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.4f))
        ) {
            Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("FINAL SCORE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, letterSpacing = 2.sp)
                Text(text = "$score / $total", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black)
                Text(text = "$percentage%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(56.dp))
        Button(
            onClick = {
                val intent = Intent(context, HomeScreen::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Finish & Exit", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
