package com.example.kotlin1.repository

import android.util.Log
import com.example.kotlin1.model.QuestionModel
import com.google.firebase.database.*
import kotlinx.coroutines.tasks.await

class QuestionRepo {
    private val database: DatabaseReference = FirebaseDatabase.getInstance("https://appkotlin-22fbb-default-rtdb.asia-southeast1.firebasedatabase.app/").reference.child("questions")

    fun fetchQuestionsByCategory(category: String, onComplete: (List<QuestionModel>) -> Unit) {
        val categoryPath = category.lowercase()
        database.child(categoryPath).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val questions = mutableListOf<QuestionModel>()
                for (qSnap in snapshot.children) {
                    val q = qSnap.getValue(QuestionModel::class.java)
                    if (q != null) questions.add(q)
                }
                Log.d("QuestionRepo", "Fetched ${questions.size} questions for: $categoryPath")
                onComplete(questions)
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("QuestionRepo", "Fetch error: ${error.message}")
                onComplete(emptyList())
            }
        })
    }

    suspend fun seedDatabase() {
        try {
            Log.d("QuestionRepo", "Checking if database needs seeding...")
            val snapshot = database.get().await()
            
            // Re-seed if there are less than 10 questions to ensure user gets full sets
            if (!snapshot.exists() || snapshot.childrenCount < 10L) {
                Log.d("QuestionRepo", "Database needs more questions. Starting seed...")
                
                val q = mutableListOf<QuestionModel>()
                
                // SCIENCE
                q.add(QuestionModel("S1", "science", "Chemical symbol for water?", listOf("O2", "H2O", "CO2", "HO"), 1))
                q.add(QuestionModel("S2", "science", "The Red Planet?", listOf("Earth", "Mars", "Jupiter", "Saturn"), 1))
                q.add(QuestionModel("S3", "science", "What gas do plants breathe in?", listOf("Oxygen", "Nitrogen", "CO2", "Hydrogen"), 2))
                q.add(QuestionModel("S4", "science", "The hardest natural substance?", listOf("Gold", "Iron", "Diamond", "Quartz"), 2))
                q.add(QuestionModel("S5", "science", "Bones in adult human body?", listOf("186", "206", "216", "226"), 1))
                q.add(QuestionModel("S6", "science", "Boiling point of water?", listOf("90C", "100C", "110C", "120C"), 1))
                q.add(QuestionModel("S7", "science", "Organ that pumps blood?", listOf("Lungs", "Brain", "Heart", "Liver"), 2))
                q.add(QuestionModel("S8", "science", "Center of an atom?", listOf("Proton", "Nucleus", "Electron", "Neutron"), 1))
                q.add(QuestionModel("S9", "science", "Force that keeps us on ground?", listOf("Magnetism", "Friction", "Gravity", "Inertia"), 2))
                q.add(QuestionModel("S10", "science", "The closest star to Earth?", listOf("Sirius", "Alpha Centauri", "The Sun", "Polaris"), 2))

                // MATH
                q.add(QuestionModel("M1", "math", "What is 5 + 7?", listOf("10", "11", "12", "13"), 2))
                q.add(QuestionModel("M2", "math", "Square root of 64?", listOf("6", "7", "8", "9"), 2))
                q.add(QuestionModel("M3", "math", "Sides of a hexagon?", listOf("5", "6", "7", "8"), 1))
                q.add(QuestionModel("M4", "math", "What is 12 x 12?", listOf("124", "134", "144", "154"), 2))
                q.add(QuestionModel("M5", "math", "Which is a prime number?", listOf("4", "7", "9", "10"), 1))
                q.add(QuestionModel("M6", "math", "Value of Pi (2 decimals)?", listOf("3.12", "3.14", "3.16", "3.18"), 1))
                q.add(QuestionModel("M7", "math", "100 divided by 4?", listOf("20", "25", "30", "35"), 1))
                q.add(QuestionModel("M8", "math", "Degrees in a right angle?", listOf("45", "90", "180", "360"), 1))
                q.add(QuestionModel("M9", "math", "What is 15% of 200?", listOf("20", "25", "30", "35"), 2))
                q.add(QuestionModel("M10", "math", "Next number: 2, 4, 8, 16...?", listOf("24", "30", "32", "36"), 2))

                // ENTERTAINMENT
                q.add(QuestionModel("E1", "entertainment", "Who directed 'Inception'?", listOf("Spielberg", "Tarantino", "Nolan", "Scorsese"), 2))
                q.add(QuestionModel("E2", "entertainment", "Creator of Mickey Mouse?", listOf("Warner Bros", "Walt Disney", "Hanna-Barbera", "Stan Lee"), 1))
                q.add(QuestionModel("E3", "entertainment", "Who plays Iron Man?", listOf("Chris Evans", "Tom Holland", "Robert Downey Jr.", "Chris Hemsworth"), 2))
                q.add(QuestionModel("E4", "entertainment", "Who wrote 'Harry Potter'?", listOf("Roald Dahl", "J.K. Rowling", "Stephen King", "C.S. Lewis"), 1))
                q.add(QuestionModel("E5", "entertainment", "Where is 'Friends' set?", listOf("Chicago", "Los Angeles", "New York", "Miami"), 2))
                q.add(QuestionModel("E6", "entertainment", "Who is 'King of Pop'?", listOf("Prince", "Elvis Presley", "Michael Jackson", "Justin Bieber"), 2))
                q.add(QuestionModel("E7", "entertainment", "Batman's real name?", listOf("Clark Kent", "Bruce Wayne", "Peter Parker", "Tony Stark"), 1))
                q.add(QuestionModel("E8", "entertainment", "Movie featuring Simba?", listOf("Madagascar", "The Lion King", "Ice Age", "Jungle Book"), 1))
                q.add(QuestionModel("E9", "entertainment", "Who created 'Star Wars'?", listOf("George Lucas", "J.J. Abrams", "Spielberg", "James Cameron"), 0))
                q.add(QuestionModel("E10", "entertainment", "Show with 'Iron Throne'?", listOf("The Witcher", "Game of Thrones", "Vikings", "Lord of the Rings"), 1))

                // GENERAL
                q.add(QuestionModel("G1", "general", "Capital of France?", listOf("Berlin", "Madrid", "Paris", "Rome"), 2))
                q.add(QuestionModel("G2", "general", "Largest ocean?", listOf("Atlantic", "Indian", "Pacific", "Arctic"), 2))
                q.add(QuestionModel("G3", "general", "Number of continents?", listOf("5", "6", "7", "8"), 2))
                q.add(QuestionModel("G4", "general", "Gifted Statue of Liberty?", listOf("England", "France", "Germany", "Italy"), 1))
                q.add(QuestionModel("G5", "general", "Currency of Japan?", listOf("Dollar", "Euro", "Yen", "Won"), 2))
                q.add(QuestionModel("G6", "general", "Longest river?", listOf("Amazon", "Nile", "Mississippi", "Yangtze"), 1))
                q.add(QuestionModel("G7", "general", "Where is Great Wall located?", listOf("India", "Japan", "China", "Thailand"), 2))
                q.add(QuestionModel("G8", "general", "Colors in a rainbow?", listOf("5", "6", "7", "8"), 2))
                q.add(QuestionModel("G9", "general", "Largest desert?", listOf("Sahara", "Gobi", "Antarctic", "Kalahari"), 2))
                q.add(QuestionModel("G10", "general", "Who painted Mona Lisa?", listOf("Van Gogh", "Picasso", "Da Vinci", "Monet"), 2))

                for (question in q) {
                    database.child(question.category).child(question.id).setValue(question).await()
                }
                Log.d("QuestionRepo", "Seeding successful!")
            }
        } catch (e: Exception) {
            Log.e("QuestionRepo", "Error seeding: ${e.message}")
        }
    }
}
