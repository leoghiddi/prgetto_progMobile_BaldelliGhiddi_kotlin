package com.example.goodfellas

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.goodfellas.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth : FirebaseAuth
    private lateinit var firestore : FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFirebase()
        mostraDatiUtente()


    }

    private fun mostraDatiUtente() {
        val currentUser = auth.currentUser
        val uid = currentUser?.uid.toString()
        firestore.collection("users").document(currentUser!!.uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val gamertag = document.getString("gamertag") ?: ""
                    val email = document.getString("email") ?: ""
                    binding.textView.text = "Gamertag: $gamertag"
                    binding.textView2.text = "Email: $email"

                }
            }


    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }


}