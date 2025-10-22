package com.example.goodfellas


import android.R
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.goodfellas.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore


class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth : FirebaseAuth
    private lateinit var firestore : FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.button.setOnClickListener {
            logIn()
        }


        binding.textViewCreaAccount.setOnClickListener {
            goToCreaAcc()
        }
        setupFirebase()

    }

    private fun setupFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }

    fun goToCreaAcc() {
        val intent = Intent(this, CreaAccActivity::class.java)
        startActivity(intent)
    }

    fun logIn() {
        val input = binding.editText.text.toString().trim()
        val password = binding.editTextPassword.text.toString().trim()

        if (input.isEmpty() || password.isEmpty()) {
            showError("Inserisci tutti i dati")
            return

        }
        if(android.util.Patterns.EMAIL_ADDRESS.matcher(input).matches()) {
            loginEmail(input, password)
        }
        else {
            loginGamertag(input, password)
        }


    }

    private fun loginGamertag(gamertag: String, password: String) {
        firestore.collection("users").whereEqualTo("gamertag", gamertag )
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    showError("Inserire un gamertag o un email validi")
                    return@addOnSuccessListener
                }
                val document = querySnapshot.documents[0]
                val email = document.getString("email") ?: ""
                loginEmail(email, password)
            }
            .addOnFailureListener { exception ->
                showError("Inserire un gamertag o un email validi")
            }

    }

    private fun loginEmail(input: String, password: String) {
        auth.signInWithEmailAndPassword(input, password)
            .addOnSuccessListener { authResult ->
                // Login successo
                val user = authResult.user
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                firestore.collection("users").document(user!!.uid).get()
                    .addOnSuccessListener { document ->
                        if (document.exists()) {
                            val gamertag = document.getString("gamertag") ?: ""
                            Toast.makeText(this, "Benvenuto $gamertag!", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }

            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Errore: ${exception.message}", Toast.LENGTH_LONG).show()
            }
    }


    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}