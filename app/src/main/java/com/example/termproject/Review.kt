package com.example.termproject

data class Review(
    val bookId: String = "",      // Firestore의 document ID
    val title: String = "",      // 책 제목 (key)
    val content: String = "",
    val rating: Float = 0f
)
