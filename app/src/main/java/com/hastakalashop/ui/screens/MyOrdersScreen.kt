package com.hastakalashop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

data class Order(
    val orderId: String = "",
    val productName: String = "",
    val price: Long = 0L,
    val deliveryFee: Int = 0,
    val address: String = "",
    val deliveryDays: Long = 0L,
    val status: String = "",
    val timestamp: Long = 0L,
    val userId: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOrdersScreen(nav: NavController) {

    val db = FirebaseFirestore.getInstance()
    val orders = remember { mutableStateListOf<Order>() }
    val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(userId) {
        if (userId.isEmpty()) return@LaunchedEffect
        db.collection("orders")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { value, _ ->
                orders.clear()
                value?.forEach {
                    orders.add(it.toObject(Order::class.java))
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Orders") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            items(orders) { order ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(order.productName, color = Color.White)
                        Text("Price: ₹${order.price}", color = Color.White)
                        Text("Delivery Fee: ₹${order.deliveryFee}", color = Color.White)
                        Text("Total: ₹${order.price + order.deliveryFee}", color = Color.Yellow, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text("Address: ${order.address}", color = Color.White)
                        Text("Delivery in: ${order.deliveryDays} days", color = Color.Green)
                        Text("Status: ${order.status}", color = Color.Cyan)
                    }
                }
            }
        }
    }
}
