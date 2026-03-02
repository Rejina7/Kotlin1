package com.example.kotlin1.repository

import com.example.kotlin1.model.QuestionModel
import com.google.firebase.database.*

class QuestionRepo {
    private val database: DatabaseReference = FirebaseDatabase.getInstance().reference.child("questions")

    fun fetchQuestions(onComplete: (List<QuestionModel>) -> Unit){
        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val questions = mutableListOf<QuestionModel>()
                for (qSnap in snapshot.children){
                    val q = qSnap.getValue(QuestionModel::class.java)
                    if(q != null) questions.add(q)
                }
                onComplete(questions)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}