package com.example.kotlin1.repository

import com.example.kotlin1.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class UserRepo {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val dbRef = FirebaseDatabase.getInstance().reference.child("users")

    fun registerUser(user: UserModel, password: String, onComplete: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(user.email, password).addOnCompleteListener { task ->
            if(task.isSuccessful){
                val uid = auth.currentUser?.uid ?: ""
                val userWithId = user.copy(uid = uid)
                dbRef.child(uid).setValue(userWithId).addOnCompleteListener { dbTask ->
                    if (dbTask.isSuccessful) onComplete(true, null)
                    else onComplete(false, dbTask.exception?.message)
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
