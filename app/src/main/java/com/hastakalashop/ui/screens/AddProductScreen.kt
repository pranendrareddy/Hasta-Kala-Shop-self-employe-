package com.hastakalashop.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import com.hastakalashop.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hastakalashop.viewmodel.AdminViewModel
import com.hastakalashop.ui.components.ProductImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var colorsStr by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var costPriceStr by remember { mutableStateOf("") }
    var initialStockStr by remember { mutableStateOf("") }
    var ratingStr by remember { mutableStateOf("5") }
    var category by remember { mutableStateOf("Bags") }
    val categories = listOf("Bags", "Baskets", "Keychains", "Home Decor", "Other")
    
    val context = LocalContext.current
    val isLoading = viewModel.isLoading

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    LaunchedEffect(viewModel.productAddSuccess) {
        if (viewModel.productAddSuccess) {
            Toast.makeText(context, "Product added successfully", Toast.LENGTH_SHORT).show()
            viewModel.dismissProductStatus()
            onNavigateBack()
        }
    }

    LaunchedEffect(viewModel.productAddError) {
        if (viewModel.productAddError != null) {
            Toast.makeText(context, viewModel.productAddError, Toast.LENGTH_LONG).show()
            viewModel.dismissProductStatus()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Product") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val presetImages = listOf(
                R.drawable.banana_fiber_bag,
                R.drawable.cotton_tote_bag,
                R.drawable.leather_handbag,
                R.drawable.keychain,
                R.drawable.basket,
                R.drawable.pen_stand,
                R.drawable.wall_hanging,
                R.drawable.flower_vase,
                R.drawable.decorative_plate
            )

            Text("Choose a Product Image", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(presetImages) { resId ->
                    val resName = context.resources.getResourceEntryName(resId)
                    val presetUri = Uri.parse("preset://$resName")
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "Preset Image",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { imageUri = presetUri }
                            .border(
                                width = if (imageUri == presetUri) 3.dp else 1.dp,
                                color = if (imageUri == presetUri) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Button(
                onClick = { launcher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
            ) {
                Text("Select Product Image")
            }

            if (imageUri != null) {
                ProductImage(
                    imageUrl = imageUri.toString(),
                    productName = name,
                    contentDescription = "Product Image Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Product Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = colorsStr,
                onValueChange = { colorsStr = it },
                label = { Text("Available Colors (comma separated)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = priceStr,
                onValueChange = { priceStr = it },
                label = { Text("Selling Price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = costPriceStr,
                onValueChange = { costPriceStr = it },
                label = { Text("Cost Price (₹) - For Expense Tracking") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = initialStockStr,
                onValueChange = { initialStockStr = it },
                label = { Text("Initial Stock Quantity") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ratingStr,
                onValueChange = { ratingStr = it },
                label = { Text("Product Rating (1-5)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Select Category", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val colorsList = colorsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val price = priceStr.toIntOrNull() ?: 0
                    val costPrice = costPriceStr.toIntOrNull() ?: 0
                    val initialStock = initialStockStr.toIntOrNull() ?: 0
                    val rating = ratingStr.toFloatOrNull() ?: 5.0f

                    if (name.isNotBlank() && price > 0) {
                        viewModel.addProduct(
                            name = name,
                            colors = colorsList,
                            price = price,
                            imageUri = imageUri,
                            costPrice = costPrice,
                            initialStock = initialStock,
                            rating = rating,
                            category = category
                        )
                    } else {
                        Toast.makeText(context, "Please fill in all required fields correctly", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Text("Publish Product", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }
    }
}
