package com.hastakalashop.model

data class Review(
    val id: String = "",
    val rating: Int = 0,
    val feedback: String = "",
    val date: Long = System.currentTimeMillis(),
    val customerName: String = ""
)
