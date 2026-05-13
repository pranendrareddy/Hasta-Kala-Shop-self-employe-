package com.hastakalashop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.hastakalashop.viewmodel.CustomerHomeViewModel
import com.hastakalashop.viewmodel.CustomerProduct
import com.hastakalashop.viewmodel.CartViewModel
import com.hastakalashop.ui.components.ProductImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    viewModel: CustomerHomeViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
    userId: String = "",
    onNavigateBack: () -> Unit = {},
    onNavigateToAddress: (CustomerProduct) -> Unit = {},
    onNavigateToMyOrders: () -> Unit = {},
    onNavigateToCart: () -> Unit = {}
) {
    val products by viewModel.products.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()
    val cartCount = cartItems.sumOf { it.quantity }

    var showScanner by remember { mutableStateOf(false) }
    var showStoreQR by remember { mutableStateOf(false) }
    var selectedProductForDetails by remember { mutableStateOf<CustomerProduct?>(null) }
    val scannerContext = LocalContext.current

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            viewModel.fetchOrders(userId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Our Products") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge { Text(cartCount.toString()) }
                            }
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        IconButton(onClick = onNavigateToCart) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        }
                    }
                    IconButton(onClick = { showStoreQR = true }) {
                        Icon(Icons.Default.QrCode, contentDescription = "Store QR", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    IconButton(onClick = onNavigateToMyOrders) {
                        Icon(Icons.Default.ListAlt, contentDescription = "My Orders")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showScanner = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Product")
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No products available.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Search products...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                // Category Chips
                androidx.compose.foundation.lazy.LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    items(viewModel.categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { viewModel.onCategorySelected(category) },
                            label = { Text(category) },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == category,
                                borderColor = Color.Transparent,
                                selectedBorderColor = Color.Transparent
                            )
                        )
                    }
                }

                if (orders.isNotEmpty() && searchQuery.isEmpty() && selectedCategory == "All") {
                    Text(
                        "My Orders",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
                    )
                    
                    androidx.compose.foundation.lazy.LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(orders) { order ->
                            OrderTimelineCard(order)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    if (searchQuery.isNotEmpty() || selectedCategory != "All") "Search Results" else "Our Products",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (products.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No products found", color = MaterialTheme.colorScheme.outline)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        items(products) { product ->
                            CustomerProductCard(
                                product = product,
                                onClick = { selectedProductForDetails = product },
                                onBuyNowClick = { onNavigateToAddress(product) },
                                onAddToCartClick = { cartViewModel.addToCart(product) }
                            )
                        }
                    }
                }
            }

            if (showScanner) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { showScanner = false },
                    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)) {
                        com.hastakalashop.utils.BarcodeScanner(
                            onBarcodeDetected = { scannedData ->
                                if (showScanner) { // Prevent multiple scans
                                    showScanner = false
                                    val scannedProduct = products.find { it.id == scannedData || it.productName.contains(scannedData, ignoreCase = true) }
                                    if (scannedProduct != null) {
                                        onNavigateToAddress(scannedProduct)
                                    } else {
                                        android.widget.Toast.makeText(scannerContext, "Product not found: $scannedData", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                        
                        // Close button for scanner
                        IconButton(
                            onClick = { showScanner = false },
                            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }

            if (selectedProductForDetails != null) {
                CustomerProductDetailsDialog(
                    product = selectedProductForDetails!!,
                    onDismiss = { selectedProductForDetails = null }
                )
            }

            if (showStoreQR) {
                AlertDialog(
                    onDismissRequest = { showStoreQR = false },
                    confirmButton = {
                        Button(onClick = { showStoreQR = false }, modifier = Modifier.fillMaxWidth()) {
                            Text("Close")
                        }
                    },
                    title = {
                        Text("Scan to Pay", fontWeight = FontWeight.ExtraBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.size(220.dp).padding(8.dp),
                                shadowElevation = 8.dp
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = painterResource(id = com.hastakalashop.R.drawable.payment_qr),
                                    contentDescription = "Payment QR",
                                    modifier = Modifier.fillMaxSize().padding(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Accepts all UPI Apps", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun CustomerProductDetailsDialog(
    product: CustomerProduct,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Close")
            }
        },
        title = {
            Text(text = "Product Details", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProductImage(
                    imageUrl = product.imageUrl,
                    productName = product.productName,
                    contentDescription = product.productName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                
                Text(
                    text = product.productName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                
                Text(
                    text = "₹${product.price}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color(0xFF8D6E63)
                )

                if (product.colors.isNotEmpty()) {
                    Text(
                        text = "Available Colors: ${product.colors.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                var showQR by remember { mutableStateOf(false) }

                if (!showQR) {
                    Button(
                        onClick = { showQR = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF6A1B9A))
                    ) {
                        Icon(Icons.Default.QrCode, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFFFFCC80))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("GET PRODUCT QR CODE", fontWeight = FontWeight.ExtraBold, color = androidx.compose.ui.graphics.Color(0xFFFFCC80))
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Product QR Code",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(200.dp).padding(8.dp),
                            shadowElevation = 8.dp
                        ) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(id = com.hastakalashop.R.drawable.payment_qr),
                                contentDescription = "Product QR",
                                modifier = Modifier.fillMaxSize().padding(12.dp)
                            )
                        }
                        
                        TextButton(onClick = { showQR = false }) {
                            Text("Hide QR Code", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                
                Text(
                    text = "ID: ${product.id.take(8)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
fun CustomerProductCard(
    product: CustomerProduct,
    onClick: () -> Unit = {},
    onBuyNowClick: () -> Unit = {},
    onAddToCartClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF2A2A2A)),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            val icon = when {
                product.productName.contains("Bag", ignoreCase = true) -> Icons.Default.ShoppingBag
                product.productName.contains("Keychain", ignoreCase = true) -> Icons.Default.VpnKey
                product.productName.contains("Basket", ignoreCase = true) -> Icons.Default.ShoppingBasket
                product.productName.contains("Purse", ignoreCase = true) -> Icons.Default.Wallet
                product.productName.contains("Wall Hanging", ignoreCase = true) -> Icons.Default.FilterVintage
                product.productName.contains("Stand", ignoreCase = true) -> Icons.Default.Edit
                product.productName.contains("Vase", ignoreCase = true) -> Icons.Default.LocalFlorist
                product.productName.contains("Plate", ignoreCase = true) -> Icons.Default.Star
                else -> Icons.Default.ShoppingCart
            }
            
            ProductImage(
                imageUrl = product.imageUrl,
                productName = product.productName,
                contentDescription = product.productName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = product.productName,
                color = androidx.compose.ui.graphics.Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "₹${product.price}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.ui.graphics.Color(0xFF8D6E63)
            )
            
            if (product.colors.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.colors.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = androidx.compose.ui.graphics.Color.LightGray,
                    maxLines = 1
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAddToCartClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF8D6E63))
                ) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp), tint = androidx.compose.ui.graphics.Color(0xFF8D6E63))
                }
                
                Button(
                    onClick = onBuyNowClick,
                    modifier = Modifier.weight(2f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF8D6E63))
                ) {
                    Text(
                        text = "Buy Now",
                        color = androidx.compose.ui.graphics.Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
@Composable
fun OrderTimelineCard(order: com.hastakalashop.viewmodel.CustomerOrder) {
    Card(
        modifier = Modifier.width(300.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = order.productName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(text = "Total: ₹${order.price + order.deliveryFee}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(text = "Delivery in " + order.deliveryDays + " days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            
            val statuses = listOf("Placed", "Packed", "Dispatched", "Delivered")
            val currentIndex = statuses.indexOf(order.status).takeIf { it >= 0 } ?: 0
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                statuses.forEachIndexed { index, statusName ->
                    val isActive = index <= currentIndex
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                        )
                        Text(
                            text = statusName,
                            fontSize = 10.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (index < statuses.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.weight(0.5f),
                            color = if (index < currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            thickness = 2.dp
                        )
                    }
                }
            }
        }
    }
}
