package com.hastakalashop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ArtisanProduct(val name: String, val icon: ImageVector)

@Composable
fun ProductGridScreen() {
    val screenBackground = Color(0xFF121212)
    val cardColor = Color(0xFF2A2A2A)
    val brownAccent = Color(0xFF8D6E63)

    val products = listOf(
        ArtisanProduct("Banana Fiber Bag", Icons.Default.ShoppingBag),
        ArtisanProduct("Keychain", Icons.Default.VpnKey),
        ArtisanProduct("Basket", Icons.Default.ShoppingBasket),
        ArtisanProduct("Hand Purse", Icons.Default.AccountBalanceWallet),
        ArtisanProduct("Wall Hanging", Icons.Default.Image),
        ArtisanProduct("Pen Stand", Icons.Default.Edit),
        ArtisanProduct("Flower Vase", Icons.Default.LocalFlorist),
        ArtisanProduct("Decorative Plate", Icons.Default.DataUsage)
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
    ) {
        items(products) { product ->
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f) // Makes the card square
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = product.icon,
                        contentDescription = product.name,
                        tint = brownAccent,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = product.name,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
