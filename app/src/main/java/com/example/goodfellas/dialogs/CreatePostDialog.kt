package com.example.goodfellas.dialogs

import android.app.Dialog
import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.goodfellas.R
import com.example.goodfellas.models.Post
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CreatePostDialog : DialogFragment() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = requireActivity().layoutInflater

        // Inflate del layout
        val view = inflater.inflate(R.layout.dialog_create_post, null)

        // Riferimenti UI
        val gameTitle = view.findViewById<AutoCompleteTextView>(R.id.autoCompleteGameDialog)
        val description = view.findViewById<EditText>(R.id.editPostContentDialog)
        val sessionTime = view.findViewById<EditText>(R.id.editSesh1)
        val sessionType = view.findViewById<EditText>(R.id.editSesh2)


        builder.setView(view)
            // Pulsante di conferma
            .setPositiveButton("Pubblica") { _, _ ->
                val game = gameTitle.text.toString()
                val desc = description.text.toString()
                val time = sessionTime.text.toString().trim()
                val type = sessionType.text.toString().trim()
                val uId = auth.currentUser?.uid

                if (game.isNotEmpty() && desc.isNotEmpty()) {
                    // Creiamo un oggetto Post
                    val nuovoPost = Post(
                        id = "", // Firestore genererà l'ID automaticamente
                        game = game,
                        description = desc,
                        sessionTime = time,
                        sessionType = type,
                        userId = uId
                    )

                    // Salvataggio su Firestore nella collezione "posts"
                    db.collection("posts")
                        .add(nuovoPost)
                        .addOnSuccessListener { documentReference ->
                            // Opzionale: aggiorniamo l'id dentro l'oggetto con quello creato da Firestore
                            db.collection("posts").document(documentReference.id)
                                .update("id", documentReference.id)

                            context?.let {
                                Toast.makeText(it, "Post pubblicato su Firestore!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .addOnFailureListener { e ->
                            context?.let {
                                Toast.makeText(it, "Errore: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            }
            // Pulsante per annullare
            .setNegativeButton("Annulla") { _, _ ->
                dialog?.cancel()
            }

        return builder.create()
    }

}