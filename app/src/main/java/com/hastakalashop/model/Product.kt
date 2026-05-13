package com.hastakalashop.model

import com.google.firebase.firestore.PropertyName

data class Product(
    @get:PropertyName("name") @set:PropertyName("name")
    var productName: String = "",
    val colors: List<String> = emptyList(),
    val price: Int = 0,
    val imageUrl: String = "",
    val costPrice: Int = 0,
    val rating: Float = 5.0f
)
