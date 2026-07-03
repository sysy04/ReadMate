package com.example.termproject

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MyReviewsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ReviewAdapter
    private val reviewList = mutableListOf<Review>()
    private val db = Firebase.firestore
    private val auth = Firebase.auth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_reviews)

        recyclerView = findViewById(R.id.recyclerViewMyReviews)
        adapter = ReviewAdapter(reviewList, this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadReviews()
    }

    private fun loadReviews() {
        val user = auth.currentUser ?: return
        db.collection("reviews")
            .document(user.uid)
            .collection("books")
            .get()
            .addOnSuccessListener { result ->
                reviewList.clear()
                for (document in result) {
                    val bookId = document.id
                    val title = document.getString("title") ?: document.id // 책 제목
                    val content = document.getString("content") ?: ""
                    val rating = document.getDouble("rating")?.toFloat() ?: 0f
                    reviewList.add(Review(bookId, title, content, rating))
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "리뷰 불러오기 실패", Toast.LENGTH_SHORT).show()
            }
    }
}
