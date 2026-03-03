package com.example.kotlin1.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val auth = FirebaseAuth.getInstance()
        
        if (auth.currentUser != null) {
            // User is already logged in, go to Home
            startActivity(Intent(this, HomeScreen::class.java))
        } else {
            // No user logged in, go to Login
            startActivity(Intent(this, LoginActivity::class.java))
        }
        
        // Close MainActivity so user can't come back here with back button
        finish()
    }
}
