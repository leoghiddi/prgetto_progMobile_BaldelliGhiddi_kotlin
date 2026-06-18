package com.example.goodfellas.dialogs

import com.example.goodfellas.R
import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.example.goodfellas.gameMgmt.ReviewRepository
import com.example.goodfellas.models.Review
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CreateReviewDialog : DialogFragment() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var gamertag: String
    private lateinit var uId: String
    private val args: CreateReviewDialogArgs by navArgs()
    private val repository = ReviewRepository()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = requireActivity().layoutInflater

        val view = inflater.inflate(R.layout.dialog_create_review, null)

        getUserData()

        val text = view.findViewById<EditText>(R.id.editText)
        val vote = view.findViewById<EditText>(R.id.vote)

        builder.setView(view)
            .setPositiveButton("Pubblica", null) // Preveniamo la chiusura automatica
            .setNegativeButton("Annulla") { _, _ ->
                dialog?.cancel()
            }

        val dialog = builder.create()

        dialog.setOnShowListener {
            val button = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            button.setOnClickListener {
                val ratingValue = vote.text.toString().toDoubleOrNull() ?: 0.0
                val textValue = text.text.toString()
                val currentDate = Date()
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val formattedDate = dateFormat.format(currentDate)

                if (textValue.isNotEmpty()) {
                    if (ratingValue in 0.0..5.0) {
                        val nuovaReview = Review(
                            id = "",
                            userId = uId,
                            rating = ratingValue,
                            gameId = args.gameId,
                            text = textValue,
                            date = formattedDate,
                            userGmt = gamertag,
                        )

                        lifecycleScope.launch {
                            val result = repository.addReview(nuovaReview)
                            result.fold(
                                onSuccess = {
                                    context?.let { ctx ->
                                        Toast.makeText(ctx, "Recensione pubblicata", Toast.LENGTH_SHORT).show()
                                    }
                                    dismiss()
                                },
                                onFailure = { e ->
                                    context?.let { ctx ->
                                        Toast.makeText(ctx, "Errore: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    } else {
                        Toast.makeText(requireContext(), "Inserisci un voto tra 0 e 5", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "Inserisci un testo", Toast.LENGTH_SHORT).show()
                }
            }
        }

        return dialog
    }

    private fun getUserData() {
        val currentUser = auth.currentUser
        db.collection("users").document(currentUser!!.uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    gamertag = document.getString("gamertag") ?: ""
                    uId = currentUser.uid
                }
            }
            .addOnFailureListener { exception ->
                println("Errore: ${exception.message}")
            }
    }
}
