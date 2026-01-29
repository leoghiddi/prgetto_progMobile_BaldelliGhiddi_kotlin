package com.example.goodfellas

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val userId = auth.currentUser?.uid ?: ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editUsername = view.findViewById<EditText>(R.id.editUsername)
        val editEmail = view.findViewById<EditText>(R.id.editEmail)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        if (userId.isEmpty()) {
            Toast.makeText(requireContext(), "Utente non loggato!", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    editUsername.setText(document.getString("username"))
                    editEmail.setText(document.getString("email"))
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Errore nel caricamento: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        btnSave.setOnClickListener {
            val userMap = hashMapOf(
                "username" to editUsername.text.toString(),
                "email" to editEmail.text.toString()
            )

            db.collection("users").document(userId)
                .set(userMap)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Profilo salvato!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Errore: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

        btnLogout.setOnClickListener {
            mostraConfermaLogout()
        }
    }

    private fun mostraConfermaLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Sei sicuro di voler uscire?")
            .setPositiveButton("Sì, esci") { _, _ ->

                auth.signOut()

                val intent = Intent(requireContext(), LoginActivity::class.java)

                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)

                activity?.finish()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }
}