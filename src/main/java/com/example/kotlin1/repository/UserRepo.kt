package com.example.kotlin1.repository

import com.example.kotlin1.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class UserRepo {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val dbRef = FirebaseDatabase.getInstance().reference.child("users")

    fun registerUser(user: UserModel, password: String, onComplete: (Boolean) -> Unit) {
        auth.createUserWithEmailAndPassword(user.email, password).addOnCompleteListener { task ->
            if(task.isSuccessful){
                user.uid = auth.currentUser?.uid ?: ""
                dbRef.child(user.uid).setValue(user)
                onComplete(true)
            } else onComplete(false)
        }
    }

    fun loginUser(email: String, password: String, onComplete: (Boolean) -> Unit){
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
            onComplete(it.isSuccessful)
        }
    }
}
