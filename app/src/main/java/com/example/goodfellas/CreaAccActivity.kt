package com.example.goodfellas


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.goodfellas.databinding.ActivityCreaAccBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class CreaAccActivity  : AppCompatActivity() {
    private lateinit var binding: ActivityCreaAccBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreaAccBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFirebase()


        val signInButton: Button = findViewById(R.id.button)
        signInButton.setOnClickListener(object: View.OnClickListener {
            override fun onClick(v: View?) {
                signIn(signInButton)
            }
        })
    }

    private fun setupFirebase() {
        val auth = FirebaseAuth.getInstance()
        val database = FirebaseDatabase.getInstance()
    }

    fun signIn(view: View) {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }

}