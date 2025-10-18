package com.example.goodfellas


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets


        }
        val creaAccTextView: TextView = findViewById(R.id.textViewCreaAccount)
        creaAccTextView.setOnClickListener(object: View.OnClickListener {
            override fun onClick(v: View?) {
                goToCreaAcc(creaAccTextView)
            }

        })
        val loginButton: Button = findViewById(R.id.buttonLogin)
        loginButton.setOnClickListener(object: View.OnClickListener {
            override fun onClick(v: View?) {
                logIn(loginButton)
            }

        })
    }
    fun goToCreaAcc(view: View) {
        val intent = Intent(this, CreaAccActivity::class.java)
        startActivity(intent)
    }

    fun logIn(view: View) {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }
}