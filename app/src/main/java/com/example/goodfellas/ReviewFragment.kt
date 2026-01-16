package com.example.goodfellas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.goodfellas.databinding.FragmentReviewBinding
import com.example.goodfellas.gameMgmt.ReviewAdapter
import com.example.goodfellas.models.Review

class ReviewFragment : Fragment() {

    private var _binding: FragmentReviewBinding? = null
    private val binding get() = _binding!!
    private lateinit var reviewAdapter: ReviewAdapter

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

        setupRecyclerView()
        loadReviews()
    }

    private fun setupRecyclerView() {
        reviewAdapter = ReviewAdapter()

        binding.recyclerViewReviews.apply {
            adapter = reviewAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun loadReviews() {
        val reviews = createSampleReviews()
        reviewAdapter.submitList(reviews)
    }
    private fun createSampleReviews(): List<Review> {
        return listOf(
            Review(
                author = "Marco Rossi",
                rating = 4,
                date = "15/03/2023",
                text = "Gioco fantastico! Grafica incredibile."
            ),
            Review(
                author = "Laura Bianchi",
                rating = 5,
                date = "10/02/2023",
                text = "Capolavoro assoluto! Consigliato."
            ),
            Review(
                author = "Alessandro Verdi",
                rating = 2,
                date = "28/01/2023",
                text = "Gioco deludente con molti bug."
            )
        )
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}