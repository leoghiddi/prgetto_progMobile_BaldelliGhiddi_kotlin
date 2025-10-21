package com.example.goodfellas

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.google.android.material.bottomnavigation.BottomNavigationView


class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)
        val bottomNavigationView: BottomNavigationView = findViewById(R.id.bottom_navigation)

        // logica di navigazione dei pulsanti della bottom. da sistemare quando aggiungeremo le altre pagine
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Logica per passare alla Home
                    Toast.makeText(this, "Sei in Home", Toast.LENGTH_SHORT).show()
                    true
                }

                R.id.nav_wishlist -> {
                    // logica per la pagina dei post di ricerca
                    Toast.makeText(this, "Vai a Post", Toast.LENGTH_SHORT).show()
                    true
                }

                R.id.nav_profile -> {
                    // logica per la pagina gestione account
                    Toast.makeText(this, "Vai a Gestione Account", Toast.LENGTH_SHORT).show()
                    true
                }

                R.id.nav_explore -> {
                    // logica per la pagina di ricerca
                    Toast.makeText(this, "Vai a Ricerca", Toast.LENGTH_SHORT).show()
                    true
                }

                else -> false
            }
        }
    }
}