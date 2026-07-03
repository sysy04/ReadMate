package com.example.termproject

import NaverBookItem
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import android.content.Intent
import android.content.Context

class LikedBooksFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var likedAdapter: BookSearchAdapter
    private val likedBooks = mutableListOf<NaverBookItem>()
    private val likedBookIds = mutableSetOf<String>()            // ✅ 추가
    private val completedBookIds = mutableSetOf<String>()        // 이미 있음

    // 네이버 API 정보
    private val clientId = "xhxq9maGPgNw49hh847Z"
    private val clientSecret = "us9qg0FR4a"
    private val baseUrl = "https://openapi.naver.com/"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = inflater.inflate(R.layout.fragment_liked_books, container, false)

        recyclerView = binding.findViewById(R.id.recyclerViewLikedBooks)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        likedAdapter = BookSearchAdapter(
            likedBooks,
            onItemClick = { book ->
                val intent = Intent(requireContext(), BookDetailActivity::class.java)
                intent.putExtra("book", book)
                startActivity(intent)
            },
            onLikeClick = { book ->
                removeLikedBook(book)
            },
            onCompletedClick = { book ->
                val id = book.isbn ?: book.title ?: return@BookSearchAdapter
                val prefs = requireContext().getSharedPreferences("completed_prefs", Context.MODE_PRIVATE)
                val completedSet = prefs.getStringSet("completed_books", emptySet())?.toMutableSet() ?: mutableSetOf()

                val isNowCompleted = !completedSet.contains(id)
                if (isNowCompleted) {
                    completedSet.add(id)
                    likedBookIds.remove(id)
                } else {
                    completedSet.remove(id)
                }

                // SharedPreferences 저장
                prefs.edit().putStringSet("completed_books", completedSet).apply()

                // ❗️ 최신 상태로 completedBookIds 갱신
                completedBookIds.clear()
                completedBookIds.addAll(completedSet)

                saveLikedBooks()
                likedBooks.removeAll { (it.isbn ?: it.title) == id }

                likedAdapter.updateData(likedBooks)
                updateLikedMap()
                updateAdapterCompletedState()
            },
            onViewReviewClick = { book ->
                //리뷰 생략
            },
            showReviewButton = false
        )

        recyclerView.adapter = likedAdapter

        // ✅ 상태 초기화
        loadLikedBooks()
        loadCompletedBooks()

        return binding
    }

    private fun loadLikedBooks() {
        val prefs = requireContext().getSharedPreferences("like_prefs", Context.MODE_PRIVATE)
        likedBookIds.clear()
        likedBookIds.addAll(prefs.getStringSet("liked_books", emptySet()) ?: emptySet())

        likedBooks.clear()
        if (likedBookIds.isEmpty()) {
            likedAdapter.updateData(likedBooks)
            updateLikedMap()
            updateAdapterCompletedState()
            return
        }

        var completed = 0
        val total = likedBookIds.size

        likedBookIds.forEach { titleQuery ->
            // ✅ 완독된 책은 불러오지 않음
            if (completedBookIds.contains(titleQuery)) {
                completed++
                if (completed == total) {
                    likedAdapter.updateData(likedBooks)
                    updateLikedMap()
                    updateAdapterCompletedState()
                }
                return@forEach
            }

            searchBookByTitle(titleQuery) { success ->
                completed++
                if (success) {
                    // 책이 추가됨
                }
                if (completed == total) {
                    likedAdapter.updateData(likedBooks)
                    updateLikedMap()
                    updateAdapterCompletedState()
                }
            }
        }
    }

    private fun loadCompletedBooks() {
        val prefs = requireContext().getSharedPreferences("completed_prefs", Context.MODE_PRIVATE)
        completedBookIds.clear()
        completedBookIds.addAll(prefs.getStringSet("completed_books", emptySet()) ?: emptySet())
    }

    private fun saveLikedBooks() {
        val prefs = requireContext().getSharedPreferences("like_prefs", Context.MODE_PRIVATE)
        prefs.edit().putStringSet("liked_books", likedBookIds).apply()
    }

    private fun saveCompletedBooks() {
        val prefs = requireContext().getSharedPreferences("completed_prefs", Context.MODE_PRIVATE)
        prefs.edit().putStringSet("completed_books", completedBookIds).apply()
    }

    private fun updateLikedMap() {
        val likedMap = likedBooks.associate {
            val id = it.isbn ?: it.title ?: ""
            id to likedBookIds.contains(id)
        }
        likedAdapter.setLikedMap(likedMap)
    }

    private fun updateAdapterCompletedState() {
        val completedMap = likedBooks.associate {
            val id = it.isbn ?: it.title ?: ""
            id to completedBookIds.contains(id)
        }
        likedAdapter.setCompletedMap(completedMap)
    }

    private fun removeLikedBook(book: NaverBookItem) {
        val id = book.isbn ?: book.title ?: return
        likedBookIds.remove(id)

        val prefs = requireContext().getSharedPreferences("like_prefs", Context.MODE_PRIVATE)
        prefs.edit().putStringSet("liked_books", likedBookIds).apply()

        likedBooks.remove(book)
        likedAdapter.updateData(likedBooks)
        updateLikedMap()
        updateAdapterCompletedState()
    }

    private fun searchBookByTitle(titleQuery: String, callback: (Boolean) -> Unit) {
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
                        likedBooks.add(items[0])
                        callback(true)
                        return
                    }
                }
                callback(false)
            }

            override fun onFailure(call: Call<NaverBookResponse>, t: Throwable) {
                callback(false)
            }
        })
    }
}

