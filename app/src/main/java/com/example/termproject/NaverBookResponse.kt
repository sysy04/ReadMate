package com.example.termproject

import NaverBookItem

//응답 파싱할때 사용
data class NaverBookResponse(
    val items: List<NaverBookItem>
)