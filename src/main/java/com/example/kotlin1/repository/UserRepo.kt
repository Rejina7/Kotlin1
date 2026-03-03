package com.example.kotlin1.repository

import com.example.kotlin1.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase

class UserRepo {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val dbRef = FirebaseDatabase.getInstance("https://appkotlin-22fbb-default-rtdb.asia-southeast1.firebasedatabase.app/").reference.child("users")

    fun registerUser(user: UserModel, password: String, onComplete: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(user.email, password).addOnCompleteListener { task ->
            if(task.isSuccessful){
                val firebaseUser = auth.currentUser
                val uid = firebaseUser?.uid ?: ""
                
                // 1. Save to Realtime Database
                val userWithId = user.copy(uid = uid)
                dbRef.child(uid).setValue(userWithId).addOnCompleteListener { dbTask ->
                    if (dbTask.isSuccessful) {
                        // 2. Also save to Firebase Auth Profile as backup
                        val profileUpdates = userProfileChangeRequest {
                            displayName = user.name
                        }
                        firebaseUser?.updateProfile(profileUpdates)?.addOnCompleteListener {
                            onComplete(true, null)
                        }
                    } else {
                        onComplete(false, dbTask.exception?.message)
                    }
                }
            } else {
                onComplete(false, task.exception?.message)
            }
        }
    }

    fun loginUser(email: String, password: String, onComplete: (Boolean, String?) -> Unit){
        if (email.isEmpty() || password.isEmpty()) {
            onComplete(false, "Please fill all fields")
            return
        }
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onComplete(true, null)
            } else {
                onComplete(false, task.exception?.message)
            }
        }
    }
}
