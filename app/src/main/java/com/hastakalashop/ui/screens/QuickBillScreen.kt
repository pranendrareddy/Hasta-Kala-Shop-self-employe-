package com.hastakalashop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hastakalashop.utils.BarcodeScanner
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.scale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build
import android.Manifest
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.hastakalashop.viewmodel.QuickBillViewModel
import com.hastakalashop.utils.NotificationHelper
import com.hastakalashop.ui.components.ProductImage
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickBillScreen(
    onNavigateBack: () -> Unit,
    onNavigateToReceipt: (Long) -> Unit,
    viewModel: QuickBillViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var showScanner by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    val products = uiState.products
    val selectedProductProfile = uiState.products.find { it.productName == uiState.selectedProduct }
    val colors = selectedProductProfile?.colors ?: emptyList()
    val originalPrice = uiState.priceInput.toIntOrNull() ?: 0

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ -> }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(uiState.stockAlertMessage) {
        uiState.stockAlertMessage?.let { msg ->
            NotificationHelper.showStockAlert(context, msg)
        }
    }

    LaunchedEffect(uiState.savedSaleId) {
        uiState.savedSaleId?.let { id ->
            viewModel.dismissSuccess()
            onNavigateToReceipt(id)
        }
    }

    LaunchedEffect(uiState.showPublishSuccess) {
        if (uiState.showPublishSuccess) {
            android.widget.Toast.makeText(context, "Published to Customer App!", android.widget.Toast.LENGTH_SHORT).show()
            viewModel.dismissPublishSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quick Bill", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Column {
                    Text(
                        text = "Create New Bill",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Fill in the details below to record a sale",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    onClick = { showScanner = true },
                    color = Color(0xFF6750A4), // Purple from photo
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.width(80.dp).height(120.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan",
                            tint = Color(0xFFFFCC80), // Orangeish tint from photo
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        "SCAN".forEach { char ->
                            Text(
                                text = char.toString(),
                                color = Color(0xFFFFCC80),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }
                    }
                }
            }


            if (showScanner) {
                Dialog(
                    onDismissRequest = { showScanner = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Black
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            BarcodeScanner { code ->
                                val product = uiState.products.find { it.productName.contains(code, ignoreCase = true) }
                                product?.let { 
                                    viewModel.selectProduct(it.productName)
                                    showScanner = false
                                }
                            }
                            
                            // Scanner Overlay
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(250.dp)
                                        .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    "Align barcode inside the frame",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            IconButton(
                                onClick = { showScanner = false },
                                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
            }

            // Stock Status Banner
            uiState.availableStock?.let { stock ->
                val isOutOfStock = stock <= 0
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOutOfStock) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isOutOfStock) Icons.Default.Warning else Icons.Default.Inventory,
                            contentDescription = null,
                            tint = if (isOutOfStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Column {
                            Text(
                                text = if (isOutOfStock) "Out of Stock" else "In Stock",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isOutOfStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Current inventory: $stock units available",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isOutOfStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            // Product Selection Card
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Product Category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val chunkedProducts = products.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        chunkedProducts.forEach { rowProducts ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowProducts.forEach { product ->
                                    val name = product.productName
                                    val icon = when {
                                        name.contains("Bag", ignoreCase = true) -> Icons.Default.ShoppingBag
                                        name.contains("Keychain", ignoreCase = true) -> Icons.Default.VpnKey
                                        name.contains("Basket", ignoreCase = true) -> Icons.Default.ShoppingBasket
                                        name.contains("Purse", ignoreCase = true) -> Icons.Default.Wallet
                                        name.contains("Wall Hanging", ignoreCase = true) -> Icons.Default.FilterVintage
                                        name.contains("Stand", ignoreCase = true) -> Icons.Default.Edit
                                        name.contains("Vase", ignoreCase = true) -> Icons.Default.LocalFlorist
                                        name.contains("Plate", ignoreCase = true) -> Icons.Default.Star
                                        else -> Icons.Default.ShoppingCart
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        ProductGridCard(
                                            label = name,
                                            icon = icon,
                                            imageUrl = product.imageUrl,
                                            isSelected = uiState.selectedProduct == name,
                                            onClick = { viewModel.selectProduct(name) }
                                        )
                                    }
                                }
                                if (rowProducts.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Color Selection Card
            if (colors.isNotEmpty()) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Select Variant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val chunkedColors = colors.chunked(4)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            chunkedColors.forEach { rowColors ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rowColors.forEach { color ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            ColorSelectionCard(
                                                colorName = color,
                                                isSelected = uiState.selectedColor == color,
                                                onClick = { viewModel.selectColor(color) }
                                            )
                                        }
                                    }
                                    repeat(4 - rowColors.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Customer Selection Card
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Customer Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.toggleNewCustomer(false) }
                        ) {
                            RadioButton(
                                selected = !uiState.isNewCustomer,
                                onClick = { viewModel.toggleNewCustomer(false) }
                            )
                            Text("Existing")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.toggleNewCustomer(true) }
                        ) {
                            RadioButton(
                                selected = uiState.isNewCustomer,
                                onClick = { viewModel.toggleNewCustomer(true) }
                            )
                            Text("New Customer")
                        }
                    }

                    if (uiState.isNewCustomer) {
                        OutlinedTextField(
                            value = uiState.newCustomerName,
                            onValueChange = { viewModel.updateNewCustomerInfo(it, uiState.newCustomerPhone) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            placeholder = { Text("Customer Name") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = uiState.newCustomerPhone,
                            onValueChange = { viewModel.updateNewCustomerInfo(uiState.newCustomerName, it) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            placeholder = { Text("Phone Number") },
                            singleLine = true
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.customers) { customer ->
                                SelectionChip(
                                    label = customer.name,
                                    isSelected = uiState.selectedCustomerName == customer.name,
                                    onClick = { viewModel.selectCustomer(customer.name) }
                                )
                            }
                        }
                        
                        if (uiState.selectedCustomerName.isNotBlank()) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                if (uiState.newCustomerPhone.isNotBlank()) {
                                    Text(
                                        text = "Phone: ${uiState.newCustomerPhone}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (uiState.customerTotalDue > 0) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.padding(top = 4.dp).fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Total Outstanding Due: ₹ %,d".format(uiState.customerTotalDue),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Price Input Card
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Transaction Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedTextField(
                        value = uiState.priceInput,
                        onValueChange = { viewModel.updatePrice(it) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("Base Price") },
                        placeholder = { Text("Enter amount in ₹") },
                        prefix = { Text("₹ ") },
                        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.discountInput,
                            onValueChange = { viewModel.updateDiscount(it) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Discount") },
                            placeholder = { Text("₹0") },
                            prefix = { Text("-₹ ") }
                        )
                        
                        Surface(
                            modifier = Modifier.weight(1f).height(64.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (uiState.applyTax) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            onClick = { viewModel.toggleTax(!uiState.applyTax) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Apply GST (18%)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.applyTax) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Switch(
                                    checked = uiState.applyTax,
                                    onCheckedChange = { viewModel.toggleTax(it) },
                                    modifier = Modifier.scale(0.8f)
                                )
                            }
                        }
                    }

                    // Final Total Preview
                    val originalPrice = uiState.priceInput.toIntOrNull() ?: 0
                    val discount = uiState.discountInput.toIntOrNull() ?: 0
                    val discountedPrice = maxOf(0, originalPrice - discount)
                    val taxAmount = if (uiState.applyTax) (discountedPrice * 0.18).toInt() else 0
                    val finalPrice = discountedPrice + taxAmount

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Final Total",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "₹ %,d".format(finalPrice),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    
                    Button(
                        onClick = { viewModel.addToBasket() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        enabled = uiState.selectedProduct.isNotEmpty() && originalPrice > 0
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add to Basket", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.publishToCustomerApp() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        enabled = uiState.selectedProduct.isNotEmpty() && finalPrice > 0
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Publish to Customer App", fontWeight = FontWeight.Bold)
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Payment Status",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Due", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = uiState.isPaid,
                                onCheckedChange = { viewModel.togglePaymentStatus(it) },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Text("Paid", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    // Show Payment QR Button
                    var showPaymentQR by remember { mutableStateOf(false) }
                    OutlinedButton(
                        onClick = { showPaymentQR = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.QrCode, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Show Payment QR Code", fontWeight = FontWeight.Bold)
                    }

                    if (showPaymentQR) {
                        AlertDialog(
                            onDismissRequest = { showPaymentQR = false },
                            confirmButton = {
                                Button(onClick = { showPaymentQR = false }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Close")
                                }
                            },
                            title = {
                                Text("Scan to Pay", fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            },
                            text = {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        modifier = Modifier.size(240.dp).padding(8.dp),
                                        shadowElevation = 8.dp
                                    ) {
                                        Image(
                                            imageVector = Icons.Default.QrCode,
                                            contentDescription = "Payment QR",
                                            modifier = Modifier.fillMaxSize().padding(16.dp),
                                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.Black)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        "Accepts all UPI Apps (GPay, PhonePe, Paytm)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // Basket Section
            if (uiState.basket.isNotEmpty()) {
                Text(
                    text = "Current Basket (${uiState.basket.size} items)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                uiState.basket.forEach { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductImage(
                                imageUrl = item.imageUrl,
                                productName = item.productName,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.productName, fontWeight = FontWeight.Bold)
                                Text("Price: ₹${item.price} | Disc: ₹${item.discount} | Tax: ₹${item.taxAmount}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("₹${item.finalPrice}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            IconButton(onClick = { viewModel.removeFromBasket(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Grand Total", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        Text("₹ ${uiState.basket.sumOf { it.finalPrice }}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Save Button
          Button(onClick = { viewModel.saveSale() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                enabled = (uiState.basket.isNotEmpty() || (uiState.selectedProduct.isNotEmpty() && originalPrice > 0)) && 
                          (if (uiState.isNewCustomer) uiState.newCustomerName.isNotBlank() else uiState.selectedCustomerName.isNotBlank())
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Confirm and Save Bill", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

private fun getComposeColorForName(name: String): Color {
    return when (name.lowercase()) {
        "red" -> Color(0xFFE53935)
        "blue" -> Color(0xFF1E88E5)
        "green" -> Color(0xFF43A047)
        "yellow" -> Color(0xFFFDD835)
        "orange" -> Color(0xFFFB8C00)
        "black" -> Color(0xFF212121)
        "white" -> Color(0xFFFAFAFA)
        "brown" -> Color(0xFF795548)
        "natural" -> Color(0xFFD7CCC8)
        else -> Color.Gray
    }
}

@Composable
fun ColorSelectionCard(
    colorName: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val composeColor = getComposeColorForName(colorName)
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
        border = androidx.compose.foundation.BorderStroke(if (isSelected) 2.dp else 0.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(composeColor, androidx.compose.foundation.shape.CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), androidx.compose.foundation.shape.CircleShape)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = colorName,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProductGridCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    imageUrl: String = "",
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) Color(0xFF8D6E63) else Color(0xFF2A2A2A)
    val textColor = Color.White
    val iconColor = if (isSelected) Color.White else Color(0xFF8D6E63)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f) // Makes the card square
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ProductImage(
                imageUrl = imageUrl,
                productName = label,
                contentDescription = label,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = label,
                color = textColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                minLines = 2,
                maxLines = 2
            )
        }
    }
}

@Composable
fun SelectionChip(
    label: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        shadowElevation = if (isSelected) 4.dp else 0.dp,
        modifier = Modifier
            .height(56.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leadingIcon?.invoke()
                Text(
                    text = label,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}





