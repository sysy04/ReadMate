package com.example.termproject

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

//api 호출 위한 인터페이스
interface NaverBookApi {
    @GET("v1/search/book.json")
    fun searchBooks(
        @Header("X-Naver-Client-Id") clientId: String,           // 네이버 책 API 클라이언트 ID
        @Header("X-Naver-Client-Secret") clientSecret: String,   // 네이버 책 API 시크릿
        @Query("query") query: String,                           // 검색어 (UTF-8 인코딩 필수)
        @Query("display") display: Int,                          // 검색 결과 수 (기본값: 10, 최대: 100)
        @Query("start") start: Int,                              // 검색 시작 위치 (기본값: 1, 최대: 1000)
        @Query("sort") sort: String                              // 정렬 방식 (sim: 정확도순, date: 출간일순)
    ): Call<NaverBookResponse>
}