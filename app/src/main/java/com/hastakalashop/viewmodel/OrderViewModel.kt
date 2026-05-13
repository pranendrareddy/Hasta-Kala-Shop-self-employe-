package com.hastakalashop.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class Order(
    val orderId: String = "",
    val userId: String = "",
    val productId: String = "",
    val productName: String = "",
    val price: Long = 0L,
    val deliveryFee: Int = 0,
    val address: String = "",
    val deliveryDays: Int = 0,
    val status: String = "Confirmed",
    val timestamp: Long = System.currentTimeMillis()
)

class OrderViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _selectedProduct = MutableStateFlow<CustomerProduct?>(null)
    val selectedProduct: StateFlow<CustomerProduct?> = _selectedProduct.asStateFlow()

    private val _deliveryAddress = MutableStateFlow("")
    val deliveryAddress: StateFlow<String> = _deliveryAddress.asStateFlow()

    private val _deliveryDays = MutableStateFlow(0)
    val deliveryDays: StateFlow<Int> = _deliveryDays.asStateFlow()

    private val _deliveryFee = MutableStateFlow(0)
    val deliveryFee: StateFlow<Int> = _deliveryFee.asStateFlow()

    private val _orderState = MutableStateFlow<OrderState>(OrderState.Idle)
    val orderState: StateFlow<OrderState> = _orderState.asStateFlow()

    fun selectProduct(product: CustomerProduct) {
        _selectedProduct.value = product
    }

    fun setDeliveryDetails(address: String, days: Int, fee: Int) {
        _deliveryAddress.value = address
        _deliveryDays.value = days
        _deliveryFee.value = fee
    }

    fun placeOrder(userId: String) {
        val product = _selectedProduct.value ?: return
        val address = _deliveryAddress.value
        val days = _deliveryDays.value
        val fee = _deliveryFee.value

        _orderState.value = OrderState.Loading
        
        val orderData = mapOf(
            "userId" to userId,
            "productId" to product.id,
            "productName" to product.productName,
            "price" to product.price,
            "deliveryFee" to fee,
            "address" to address,
            "deliveryDays" to days,
            "status" to "Confirmed",
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("orders").add(orderData)
            .addOnSuccessListener {
                _orderState.value = OrderState.Success("Order placed successfully. It will be delivered in $days days.")
            }
            .addOnFailureListener {
                _orderState.value = OrderState.Error("Failed to place order: ${it.message}")
            }
    }

    fun resetOrderState() {
        _orderState.value = OrderState.Idle
    }
}

sealed class OrderState {
    object Idle : OrderState()
    object Loading : OrderState()
    data class Success(val message: String) : OrderState()
    data class Error(val error: String) : OrderState()
}
