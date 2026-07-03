package com.example.termproject

import NaverBookItem
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private val clientId = "xhxq9maGPgNw49hh847Z"
    private val clientSecret = "us9qg0FR4a"
    private val baseUrl = "https://openapi.naver.com/"

    private lateinit var edtSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var recyclerViewBook: RecyclerView
    private lateinit var btnViewReview: Button
    private lateinit var btnMyBookShelf: Button

    private lateinit var bookAdapter: BookSearchAdapter
    private val bookList: MutableList<NaverBookItem> = mutableListOf()
    private val likedBookIds = mutableSetOf<String>()
    private val completedBookIds = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        edtSearch = findViewById(R.id.edtSearch)
        btnSearch = findViewById(R.id.btnSearch)
        recyclerViewBook = findViewById(R.id.recyclerViewBook)
        btnViewReview = findViewById(R.id.btnViewReview)
        btnMyBookShelf = findViewById(R.id.btnMyBookshelf)

        btnViewReview.setOnClickListener {
            val intent = Intent(this, MyReviewsActivity::class.java)
            startActivity(intent)
        }

        btnMyBookShelf.setOnClickListener {
            val intent = Intent(this, MyBooksActivity::class.java)
            startActivity(intent)
        }

        bookAdapter = BookSearchAdapter(
            bookList,
            onItemClick = { selectedBook ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book", selectedBook)
                startActivity(intent)
            },
            onLikeClick = { likedBook ->
                val id = likedBook.isbn ?: likedBook.title ?: return@BookSearchAdapter
                if (completedBookIds.contains(id)) {
                    Toast.makeText(this, "완독한 책은 찜할 수 없습니다.", Toast.LENGTH_SHORT).show()
                    return@BookSearchAdapter
                }
                if (likedBookIds.contains(id)) likedBookIds.remove(id)
                else likedBookIds.add(id)
                saveLikedBooks()
                updateAdapterLikedState()
            },
            onCompletedClick = { book ->
                val id = book.isbn ?: book.title ?: return@BookSearchAdapter
                val isNowCompleted = !completedBookIds.contains(id)
                if (isNowCompleted) {
                    completedBookIds.add(id)
                    likedBookIds.remove(id)
                } else {
                    completedBookIds.remove(id)
                }
                saveCompletedBooks()
                saveLikedBooks()
                updateAdapterCompletedState()
                updateAdapterLikedState()
            },
            onViewReviewClick = { book ->
                val intent = Intent(this, ReviewActivity::class.java)
                intent.putExtra("bookTitle", book.title)
                intent.putExtra("bookCoverUrl", book.image)
                startActivity(intent)
            }
        )

        recyclerViewBook.layoutManager = LinearLayoutManager(this)
        recyclerViewBook.adapter = bookAdapter
        recyclerViewBook.setHasFixedSize(true)

        loadLikedBooks()
        loadCompletedBooks()
        updateAdapterLikedState()
        updateAdapterCompletedState()

        btnSearch.setOnClickListener {
            val query = edtSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                searchBooks(query)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadLikedBooks()
        loadCompletedBooks()
        updateAdapterLikedState()
        updateAdapterCompletedState()
    }

    private fun loadLikedBooks() {
        val prefs = getSharedPreferences("like_prefs", MODE_PRIVATE)
        likedBookIds.clear()
        likedBookIds.addAll(prefs.getStringSet("liked_books", emptySet()) ?: emptySet())
    }

    private fun loadCompletedBooks() {
        val prefs = getSharedPreferences("completed_prefs", MODE_PRIVATE)
        completedBookIds.clear()
        completedBookIds.addAll(prefs.getStringSet("completed_books", emptySet()) ?: emptySet())
    }

    private fun saveLikedBooks() {
        val prefs = getSharedPreferences("like_prefs", MODE_PRIVATE)
        prefs.edit().putStringSet("liked_books", likedBookIds).apply()
    }

    private fun saveCompletedBooks() {
        val prefs = getSharedPreferences("completed_prefs", MODE_PRIVATE)
        prefs.edit().putStringSet("completed_books", completedBookIds).apply()
    }

    private fun updateAdapterLikedState() {
        val likedMap = bookList.associate { book ->
            val id = book.isbn ?: book.title ?: ""
            id to likedBookIds.contains(id)
        }
        bookAdapter.setLikedMap(likedMap)
    }

    private fun updateAdapterCompletedState() {
        val completedMap = bookList.associate { book ->
            val id = book.isbn ?: book.title ?: ""
            id to completedBookIds.contains(id)
        }
        bookAdapter.setCompletedMap(completedMap)
    }

    private fun searchBooks(query: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val naverBookApi = retrofit.create(NaverBookApi::class.java)
        val call = naverBookApi.searchBooks(
            clientId, clientSecret, query, 10, 1, "sim"
        )

        call.enqueue(object : Callback<NaverBookResponse> {
            override fun onResponse(call: Call<NaverBookResponse>, response: Response<NaverBookResponse>) {
                if (response.isSuccessful) {
                    val items = response.body()?.items ?: emptyList()
                    bookList.clear()
                    bookList.addAll(items)
                    bookAdapter.updateData(bookList)
                    updateAdapterLikedState()
                    updateAdapterCompletedState()
                } else {
                    Log.e("NaverBookSearch", "API call failed: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<NaverBookResponse>, t: Throwable) {
                Log.e("NaverBookSearch", "API call failed", t)
            }
        })
    }
}
