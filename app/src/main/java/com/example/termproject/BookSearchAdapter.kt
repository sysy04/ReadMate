package com.example.termproject

import NaverBookItem
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import android.widget.Button
import android.content.Intent

class BookSearchAdapter(
    private var bookList: List<NaverBookItem>,
    private val onItemClick: (NaverBookItem) -> Unit,
    private val onLikeClick: (NaverBookItem) -> Unit,
    private val onViewReviewClick: (NaverBookItem) -> Unit, //빼면 찜, 완독 창에 오류남
    private val onCompletedClick: (NaverBookItem) -> Unit,
    private val showLikeButton: Boolean = true,
    private val showReviewButton:Boolean = true
) : RecyclerView.Adapter<BookSearchAdapter.BookViewHolder>() {

    private val likedMap = mutableMapOf<String, Boolean>()
    private val completedMap = mutableMapOf<String, Boolean>()

    fun setLikedMap(map: Map<String, Boolean>) {
        likedMap.clear()
        likedMap.putAll(map)
        notifyDataSetChanged()
    }

    fun setCompletedMap(map: Map<String, Boolean>) {
        completedMap.clear()
        completedMap.putAll(map)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = bookList[position]
        val id = book.isbn ?: book.title ?: position.toString()
        val isLiked = likedMap[id] ?: false
        holder.bind(book, isLiked)
    }

    override fun getItemCount(): Int = bookList.size

    fun updateData(newList: List<NaverBookItem>) {
        bookList = newList
        notifyDataSetChanged()
    }

    inner class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.textViewTitle)
        private val authorTextView: TextView = itemView.findViewById(R.id.textViewAuthor)
        private val publisherTextView: TextView = itemView.findViewById(R.id.textViewPublisher)
        private val publishedDateTextView: TextView = itemView.findViewById(R.id.textViewPublishedDate)
        private val bookImageView: ImageView = itemView.findViewById(R.id.imageViewBook)
        private val writeReviewButton: Button = itemView.findViewById(R.id.btnWriteReview)
        private val reviewButton: Button = itemView.findViewById(R.id.btnWriteReview)

        val likeImageView: ImageView = itemView.findViewById(R.id.imageViewLike)
        private val completedImageView: ImageView = itemView.findViewById(R.id.imageViewCompleted)

        fun bind(book: NaverBookItem, isLiked: Boolean) {
            titleTextView.text = book.title
            authorTextView.text = "저자 | ${book.author}"
            publisherTextView.text = "출판사 | ${book.publisher}"
            publishedDateTextView.text = "출간일 | ${formatDate(book.pubdate)}"

            Glide.with(itemView.context)
                .load(book.image)
                .into(bookImageView)

            val id = book.isbn ?: book.title ?: ""

            // 찜 상태 반영
            val heartRes = if (likedMap[id] == true) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
            likeImageView.setImageResource(heartRes)

            likeImageView.setOnClickListener {
                onLikeClick(book)

                // 클릭 후 상태 반영
                val newHeartRes = if (likedMap[id] == true) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
                likeImageView.setImageResource(newHeartRes)
            }

            likeImageView.visibility = if (showLikeButton) View.VISIBLE else View.GONE
            reviewButton.visibility = if (showReviewButton) View.VISIBLE else View.GONE

            // ✅ 완독 상태 반영
            val isCompleted = completedMap[id] == true
            val completedRes = if (isCompleted) R.drawable.ic_check_filled else R.drawable.ic_check_outline
            completedImageView.setImageResource(completedRes)

            completedImageView.setOnClickListener {
                onCompletedClick(book)

                // 클릭 후 상태 반영
                val newCompletedRes = if (completedMap[id] != true) R.drawable.ic_check_filled else R.drawable.ic_check_outline
                completedImageView.setImageResource(newCompletedRes)
            }

            writeReviewButton.setOnClickListener {
                val context = itemView.context
                val intent = Intent(context, ReviewActivity::class.java)
                intent.putExtra("bookTitle", book.title)
                intent.putExtra("bookCoverUrl", book.image)
                context.startActivity(intent)
            }

            itemView.setOnClickListener {
                onItemClick(book)
            }
        }

        private fun formatDate(dateStr: String): String {
            if (dateStr.length < 8) return dateStr
            val year = dateStr.substring(0, 4)
            val month = dateStr.substring(4, 6)
            val day = dateStr.substring(6, 8)
            return "${year}년 ${month}월 ${day}일"
        }
    }
}
