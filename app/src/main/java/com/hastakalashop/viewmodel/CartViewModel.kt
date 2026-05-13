package com.hastakalashop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hastakalashop.data.AppDatabase
import com.hastakalashop.data.CartEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {
    private val cartDao = AppDatabase.getDatabase(application).cartDao()

    val cartItems: StateFlow<List<CartEntity>> = cartDao.getAllCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        seedCart()
    }

    private fun seedCart() {
        viewModelScope.launch {
            val currentItems = cartDao.getAllCartItemsOnce()
            if (currentItems.isEmpty()) {
                cartDao.addToCart(
                    CartEntity(
                        productId = "sample1",
                        productName = "Banana Fiber Bag",
                        price = 1200,
                        quantity = 1,
                        imageUrl = "preset://banana_fiber_bag",
                        color = "Natural"
                    )
                )
                cartDao.addToCart(
                    CartEntity(
                        productId = "sample2",
                        productName = "Handwoven Basket",
                        price = 850,
                        quantity = 2,
                        imageUrl = "preset://basket",
                        color = "Straw"
                    )
                )
            }
        }
    }

    fun addToCart(product: CustomerProduct, color: String = "") {
        viewModelScope.launch {
            val existingItem = cartDao.getCartItem(product.id, color)
            if (existingItem != null) {
                cartDao.updateCartItem(existingItem.copy(quantity = existingItem.quantity + 1))
            } else {
                cartDao.addToCart(
                    CartEntity(
                        productId = product.id,
                        productName = product.productName,
                        price = product.price,
                        quantity = 1,
                        imageUrl = product.imageUrl,
                        color = color
                    )
                )
            }
        }
    }

    fun removeFromCart(item: CartEntity) {
        viewModelScope.launch {
            cartDao.removeFromCart(item)
        }
    }

    fun updateQuantity(item: CartEntity, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(item)
        } else {
            viewModelScope.launch {
                cartDao.updateCartItem(item.copy(quantity = newQuantity))
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            cartDao.clearCart()
        }
    }
}
