package com.example.termproject

import NaverBookItem
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class CompletedBooksFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var completedAdapter: BookSearchAdapter
    private val completedBooks = mutableListOf<NaverBookItem>()

    private val clientId = "xhxq9maGPgNw49hh847Z"
    private val clientSecret = "us9qg0FR4a"
    private val baseUrl = "https://openapi.naver.com/"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = inflater.inflate(R.layout.fragment_completed_books, container, false)

        recyclerView = binding.findViewById(R.id.recyclerViewCompletedBooks)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        completedAdapter = BookSearchAdapter(
            completedBooks,
            onItemClick = { book ->
                val intent = Intent(requireContext(), BookDetailActivity::class.java)
                intent.putExtra("book", book)
                startActivity(intent)
            },
            onLikeClick = { book ->
                // 완독 화면에서는 찜 기능 생략하거나 막기
            },
            onCompletedClick = { book ->
                removeCompletedBook(book)
            },
            onViewReviewClick = { book ->
                val intent = Intent(requireContext(), ReviewActivity::class.java)
                intent.putExtra("bookTitle", book.title)
                intent.putExtra("bookCoverUrl", book.image)
                startActivity(intent)
            },
            showLikeButton = false
        )

        recyclerView.adapter = completedAdapter

        loadCompletedBooks()

        return binding
    }

    // 완독한 책 불러오기
    private fun loadCompletedBooks() {
        val prefs = requireContext().getSharedPreferences("completed_prefs", Context.MODE_PRIVATE)
        val completedIds = prefs.getStringSet("completed_books", emptySet()) ?: emptySet()

        completedBooks.clear()

        if (completedIds.isEmpty()) {
            completedAdapter.updateData(completedBooks)
            updateCompletedMap()
            return
        }

        val total = completedIds.size
        var completed = 0

        completedIds.forEach { titleQuery ->
            searchBookByTitle(titleQuery) { success, book ->
                completed++
                if (success && book != null) {
                    val id = book.isbn ?: book.title ?: ""
                    val currentIds = getCurrentCompletedIds()
                    if (currentIds.contains(id) && completedBooks.none { (it.isbn ?: it.title) == id }) {
                        completedBooks.add(book)
                    }
                }
                if (completed == total) {
                    completedAdapter.updateData(completedBooks)
                    updateCompletedMap()
                }
            }
        }
    }

    private fun getCurrentCompletedIds(): Set<String> {
        val prefs = requireContext().getSharedPreferences("completed_prefs", Context.MODE_PRIVATE)
        return prefs.getStringSet("completed_books", emptySet()) ?: emptySet()
    }

    private fun searchBookByTitle(titleQuery: String, callback: (Boolean, NaverBookItem?) -> Unit) {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val naverBookApi = retrofit.create(NaverBookApi::class.java)
        val call = naverBookApi.searchBooks(clientId, clientSecret, titleQuery, 1, 1, "sim")

        call.enqueue(object : Callback<NaverBookResponse> {
            override fun onResponse(
                call: Call<NaverBookResponse>,
                response: Response<NaverBookResponse>
            ) {
                if (response.isSuccessful) {
                    val items = response.body()?.items
                    if (!items.isNullOrEmpty()) {
                        callback(true, items[0])
                        return
                    }
                }
                callback(false, null)
            }

            override fun onFailure(call: Call<NaverBookResponse>, t: Throwable) {
                callback(false, null)
            }
        })
    }


    private fun removeCompletedBook(book: NaverBookItem) {
        val prefs = requireContext().getSharedPreferences("completed_prefs", Context.MODE_PRIVATE)
        val completedIds = prefs.getStringSet("completed_books", emptySet())?.toMutableSet() ?: mutableSetOf()

        val id = book.isbn ?: book.title ?: return

        if (completedIds.contains(id)) {
            completedIds.remove(id)
            prefs.edit().putStringSet("completed_books", completedIds).apply()
            completedBooks.removeAll { (it.isbn ?: it.title) == id }
            completedAdapter.updateData(completedBooks)
            updateCompletedMap()
        }
    }

    private fun updateCompletedMap() {
        val completedMap = completedBooks.associate {
            val id = it.isbn ?: it.title ?: ""
            id to true
        }
        completedAdapter.setCompletedMap(completedMap)
    }

    fun refreshData() {
        loadCompletedBooks()
    }
}