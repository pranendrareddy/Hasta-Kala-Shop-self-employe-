package com.hastakalashop.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ProductImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    productName: String = ""
) {
    if (imageUrl.isNotBlank()) {
        if (imageUrl.startsWith("preset://")) {
            val resourceName = imageUrl.removePrefix("preset://")
            val context = LocalContext.current
            val resId = context.resources.getIdentifier(resourceName, "drawable", context.packageName)
            if (resId != 0) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = contentScale
                )
            } else {
                ProductIconPlaceholder(productName, contentDescription, modifier)
            }
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                error = painterResource(id = android.R.drawable.ic_menu_report_image)
            )
        }
    } else {
        ProductIconPlaceholder(productName, contentDescription, modifier)
    }
}

@Composable
fun ProductIconPlaceholder(
    productName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resourceName = when {
        productName.contains("Bag", ignoreCase = true) -> "bag"
        productName.contains("Keychain", ignoreCase = true) -> "keychain"
        productName.contains("Basket", ignoreCase = true) -> "basket" // We can add this too
        productName.contains("Purse", ignoreCase = true) -> "purse"
        productName.contains("Wall Hanging", ignoreCase = true) -> "wall_hanging"
        productName.contains("Vase", ignoreCase = true) -> "flower_vase"
        productName.contains("Plate", ignoreCase = true) -> "decorative_plate"
        else -> null
    }

    val resId = resourceName?.let { context.resources.getIdentifier(it, "drawable", context.packageName) } ?: 0

    if (resId != 0) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        val icon = when {
            productName.contains("Bag", ignoreCase = true) -> Icons.Default.ShoppingBag
            productName.contains("Keychain", ignoreCase = true) -> Icons.Default.VpnKey
            productName.contains("Basket", ignoreCase = true) -> Icons.Default.ShoppingBasket
            productName.contains("Purse", ignoreCase = true) -> Icons.Default.Wallet
            productName.contains("Wall Hanging", ignoreCase = true) -> Icons.Default.FilterVintage
            productName.contains("Stand", ignoreCase = true) -> Icons.Default.Edit
            productName.contains("Vase", ignoreCase = true) -> Icons.Default.LocalFlorist
            productName.contains("Plate", ignoreCase = true) -> Icons.Default.Star
            else -> Icons.Default.ShoppingCart
        }

        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(if (modifier.toString().contains("height(200.dp)")) 64.dp else 48.dp)
            )
        }
    }
}
