package com.example.termproject

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder

class ReviewAdapter(
    private val reviewList: MutableList<Review>,
    private val context: Context
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    // 감정 분류기 초기화
    private val classifier = TextClassifierHelper(context)

    class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvTitle)
        val content: TextView = itemView.findViewById(R.id.tvContent)
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
        val imageView: ImageView = itemView.findViewById(R.id.ivBookIcon)
        val reviewDelete: Button = itemView.findViewById(R.id.btnReviewDelete)

        val container: View = itemView  // 배경색을 바꿀 전체 뷰
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviewList[position]
        holder.title.text = review.title
        holder.content.text = review.content
        holder.ratingBar.rating = review.rating

        // ① 감정 분석 → 배경색 지정
        val sentiment = classifier.classify(review.content)
        Log.d("Sentiment", "Text: ${review.content}, Result: $sentiment")
        when (sentiment.lowercase()) {
            "positive" -> holder.container.setBackgroundColor(Color.parseColor("#D8F6CE")) // 초록
            "negative" -> holder.container.setBackgroundColor(Color.parseColor("#F6CECE")) // 빨강
            else -> holder.container.setBackgroundColor(Color.WHITE)
        }

        // ② 책 제목으로 이미지 검색
        searchBookImage(review.title) { imageUrl ->
            Glide.with(holder.itemView.context)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.imageView)
        }

        // ③ 삭제 버튼 클릭 시 Firebase 및 리스트에서 삭제
        holder.reviewDelete.setOnClickListener {
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener

            FirebaseFirestore.getInstance()
                .collection("reviews")
                .document(userId)
                .collection("books")
                .document(review.bookId) // Review에 bookId 있어야 함
                .delete()
                .addOnSuccessListener {
                    reviewList.removeAt(position)
                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, reviewList.size)
                }
                .addOnFailureListener { e ->
                    Log.e("ReviewAdapter", "삭제 실패: ${e.message}")
                }
        }
    }

    override fun getItemCount(): Int = reviewList.size

    // 책 제목으로 이미지 검색 (Naver API)
    private fun searchBookImage(query: String, callback: (String?) -> Unit) {
        val client = OkHttpClient()
        val url =
            "https://openapi.naver.com/v1/search/book.json?query=${URLEncoder.encode(query, "UTF-8")}"

        val request = Request.Builder()
            .url(url)
            .addHeader("X-Naver-Client-Id", "xhxq9maGPgNw49hh847Z")
            .addHeader("X-Naver-Client-Secret", "us9qg0FR4a")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(null)
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body()?.string()
                val imageUrl = try {
                    val json = JSONObject(body)
                    val items = json.getJSONArray("items")
                    if (items.length() > 0) {
                        items.getJSONObject(0).getString("image")
                    } else null
                } catch (e: Exception) {
                    null
                }

                Handler(Looper.getMainLooper()).post {
                    callback(imageUrl)
                }
            }
        })
    }
}