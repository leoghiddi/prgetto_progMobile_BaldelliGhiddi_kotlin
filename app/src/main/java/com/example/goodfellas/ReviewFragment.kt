package com.example.goodfellas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.goodfellas.databinding.FragmentReviewBinding
import com.example.goodfellas.gameMgmt.ReviewAdapter
import com.example.goodfellas.gameMgmt.ReviewRepository
import com.example.goodfellas.models.Review
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
class ReviewFragment : Fragment() {

    private var _binding: FragmentReviewBinding? = null
    private val binding get() = _binding!!
    private lateinit var reviewAdapter: ReviewAdapter

    val args: ReviewFragmentArgs by navArgs()
    private var gameId : Int = 0

    private var gameName : String = ""
    private val repository = ReviewRepository()
    private var reviewListener: ListenerRegistration? = null



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
         gameId = args.gameId
         gameName = args.gameName

        binding.textView.text = "Recensioni per $gameName"

        setupRecyclerView()
        loadReviews()
        setupFab()


    }

    private fun setupRecyclerView() {
        reviewAdapter = ReviewAdapter()

        binding.recyclerViewReviews.apply {
            adapter = reviewAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }



    /*private fun loadReviews() {
        lifecycleScope.launch {
            try {
                val localReviews = getLocalReviews()

                val firebaseResult = repository.getReviewsFromFirebase(gameId)

                var firebaseReviews = emptyList<Review>()

                firebaseResult.fold(
                    onSuccess = { reviews -> firebaseReviews = reviews },
                    onFailure = {
                        Toast.makeText(requireContext(), "Errore nel caricamento delle recensioni", Toast.LENGTH_SHORT).show()
                    }
                )
                if (firebaseReviews.isEmpty()) {
                    reviewAdapter.submitList(localReviews)
                    Toast.makeText(requireContext(), "non ha caricato firebase", Toast.LENGTH_SHORT).show()
                }
                else{
                    val allReviews = combineReviews(localReviews, firebaseReviews)
                    reviewAdapter.submitList(allReviews)
                }


            } catch (e: Exception) {
                // Errore: mostra solo locali
                val localReviews = getLocalReviews()
                if (localReviews.isNotEmpty()) {
                    reviewAdapter.submitList(localReviews)
                }
            }
        }
    }*/
    private fun loadReviews() {
        val localReviews = getLocalReviews()

        reviewListener?.remove()


        repository.getReviewsFromFirebase(gameId) { firebaseReviews ->

            // Aggiorna la UI
            if (firebaseReviews.isEmpty()) {
                reviewAdapter.submitList(localReviews)
            } else {
                val allReviews = combineReviews(localReviews, firebaseReviews)
                reviewAdapter.submitList(allReviews)

            }

        }
    }

    private fun getLocalReviews(): List<Review> {
        return listOf(
            Review(
                id = "0",
                userId = "0",
                userGmt = "Marco Rossi",
                rating = 4.5,
                date = "15/03/2023",
                text = "Gioco fantastico! Grafica incredibile.",
                gameId = 0
            ),
            Review(
                id = "1",
                userId = "0",
                userGmt = "Laura Bianchi",
                rating = 5.0,
                date = "10/02/2023",
                text = "Capolavoro assoluto! Consigliato.",
                gameId = 0

            ),
            Review(
                id = "2",
                userId = "0",
                userGmt = "Alessandro Verdi",
                rating = 2.5,
                date = "28/01/2023",
                text = "Gioco deludente con molti bug.",
                gameId = 0
            )
        )
    }

    private fun combineReviews(
        localReviews: List<Review>,
        firebaseReviews: List<Review>
    ): List<Review> {
        val combined = mutableListOf<Review>()
        combined.addAll(localReviews)

        firebaseReviews.forEach { firebaseReview ->
            val exists = combined.any { it.id == firebaseReview.id }
            if (!exists) {
                combined.add(firebaseReview)
            }
        }

        return combined
    }


    private fun setupFab() {
        binding.fabCreateRev.setOnClickListener {
            val action = ReviewFragmentDirections.actionReviewFragmentToCreateReviewtDialog(
                gameId = gameId,
                gameName = gameName
            )
            findNavController().navigate(action)
        }
    }
    override fun onResume() {
        super.onResume()
        loadReviews()
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}