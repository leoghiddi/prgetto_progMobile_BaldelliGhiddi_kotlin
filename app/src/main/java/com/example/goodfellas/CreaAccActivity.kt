package com.example.goodfellas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.goodfellas.databinding.ActivityCreaAccBinding
import com.example.goodfellas.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore



class CreaAccActivity  : AppCompatActivity() {
    private lateinit var binding: ActivityCreaAccBinding
    private lateinit var auth : FirebaseAuth
    private lateinit var firestore : FirebaseFirestore




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreaAccBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFirebase()
        binding.button.setOnClickListener {
            signIn()
        }
    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }

    fun signIn() {
        val gamertag = binding.gamertag.text.toString().trim()
        val email = binding.email.text.toString().trim()
        val password = binding.password.text.toString().trim()

        if (gamertag.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Compila tutti i campi", Toast.LENGTH_SHORT).show()
            return
        }
        if (password.length < 6) {
            Toast.makeText(this, "Password deve essere di almeno 6 caratteri", Toast.LENGTH_SHORT).show()
            return
        }
        binding.button.isEnabled = false
        checkIfCredentialsAvailable(gamertag, email) { isAvailable, errorType ->
            if (isAvailable) {
                // Crea l'account
                createFirebaseUser(gamertag, email, password)
            } else {
                binding.button.isEnabled = true

                when (errorType) {
                    "email" -> Toast.makeText(this, "Questo Gamertag è già in uso", Toast.LENGTH_LONG).show()
                    "gamertag" -> Toast.makeText(this, "Questa Email è già in uso", Toast.LENGTH_LONG).show()
                    else -> Toast.makeText(this, "Errore di verifica", Toast.LENGTH_LONG).show()
                }
            }
        }


    }

    private fun createFirebaseUser(gamertag: String, email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val user = authResult.user
                saveUserToFirestore(user!!.uid, gamertag, email)
            }
            .addOnFailureListener { exception ->
                binding.button.isEnabled = true
                Toast.makeText(this, "Error: ${exception.message}", Toast.LENGTH_LONG)
                    .show()

            }
    }
    private fun saveUserToFirestore(userId: String, gamertag: String, email: String) {
        val user = User(userId, gamertag, email)
        firestore.collection("users").document(userId).set(user)
            .addOnSuccessListener {
                binding.button.isEnabled = true
                Toast.makeText(this, "Account creato! Insrisci di nuovo le tue credenziali", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)

            }
            .addOnFailureListener {
                Toast.makeText(this, "Errore durante la registrazione", Toast.LENGTH_SHORT).show()
            }
            .addOnCompleteListener {
                binding.button.isEnabled = true
            }

    }
    private fun checkIfCredentialsAvailable(gamertag: String, email: String, onResult: (Boolean, String?) -> Unit) {
        // Controlla l'email
        checkIfEmailExists(email) { emailExists ->
            if (emailExists) {
                onResult(false, "email")
                return@checkIfEmailExists
            }

            // controlla il gamertag
            checkIfGamertagExists(gamertag) { gamertagExists ->
                if (gamertagExists) {
                    onResult(false, "gamertag")
                } else {
                    onResult(true, null)
                }
            }
        }
    }

    private fun checkIfGamertagExists(gamertag: String, onResult: (Boolean) -> Unit) {
        firestore.collection("users").whereEqualTo("gamertag", gamertag).get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val exists = !task.result?.isEmpty!!
                    onResult(exists)
                } else {
                    onResult(false)
                }
            }
    }

    private fun checkIfEmailExists(email: String, onResult: (Boolean) -> Unit) {
        auth.fetchSignInMethodsForEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val signInMethods = task.result?.signInMethods
                    val emailExists = signInMethods?.isNotEmpty() ?: false
                    onResult(emailExists)
                } else {
                    onResult(false)
                }
            }
    }
}


