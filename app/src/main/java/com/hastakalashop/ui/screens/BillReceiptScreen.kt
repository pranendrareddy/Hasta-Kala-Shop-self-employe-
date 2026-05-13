package com.hastakalashop.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hastakalashop.data.SaleDao
import com.hastakalashop.data.SaleEntity
import com.hastakalashop.data.ShopProfileRepository
import com.hastakalashop.data.ShopProfile
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillReceiptScreen(
    saleId: Long,
    saleDao: SaleDao,
    onNavigateHome: () -> Unit,
    onNavigateToReviews: (String) -> Unit,
    reviewViewModel: com.hastakalashop.viewmodel.ReviewViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    var sale by remember { mutableStateOf<SaleEntity?>(null) }
    var showRateDialog by remember { mutableStateOf(false) }
    val reviewState by reviewViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val shopProfile = remember { ShopProfileRepository(context).getShopProfile() }

    LaunchedEffect(saleId) {
        sale = saleDao.getSaleById(saleId.toInt())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Receipt", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        if (sale == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val saleData = sale!!
            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(saleData.date))
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Transaction Successful",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(32.dp))

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text(
                            text = "RECEIPT",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        HorizontalDivider(thickness = 2.dp)
                        
                        ReceiptRow("Date", dateStr)
                        ReceiptRow("Customer", saleData.customerName.ifEmpty { "N/A" })
                        ReceiptRow("Product", saleData.productName)
                        if (saleData.color.isNotEmpty()) {
                            ReceiptRow("Variant", saleData.color)
                        }
                        if (saleData.discount > 0 || saleData.taxAmount > 0) {
                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                            ReceiptRow("Base Price", "₹${saleData.originalPrice}")
                            if (saleData.discount > 0) {
                                ReceiptRow("Discount", "-₹${saleData.discount}", color = MaterialTheme.colorScheme.error)
                            }
                            if (saleData.taxAmount > 0) {
                                ReceiptRow("GST (18%)", "+₹${saleData.taxAmount}")
                            }
                        }
                        HorizontalDivider(thickness = 2.dp)
                        ReceiptRow("Final Amount", "₹${saleData.price}", isBold = true)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                  Button(onClick = {
                            val shareText = buildString {
                                append("*Receipt from ${shopProfile.name}*\n")
                                append("Date: $dateStr\n")
                                append("Customer: ${saleData.customerName}\n")
                                append("Product: ${saleData.productName} ${if(saleData.color.isNotEmpty()) "(${saleData.color})" else ""}\n")
                                if (saleData.discount > 0 || saleData.taxAmount > 0) {
                                    append("Base Price: ₹${saleData.originalPrice}\n")
                                    if (saleData.discount > 0) append("Discount: -₹${saleData.discount}\n")
                                    if (saleData.taxAmount > 0) append("GST (18%): +₹${saleData.taxAmount}\n")
                                }
                                append("*Final Amount: ₹${saleData.price}*\n\n")
                                append("Thank you for shopping with us!")
                            }
    
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Text Receipt"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Text", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                  Button(onClick = {
                            val pdfFile = generatePdfReceipt(context, saleData, shopProfile, dateStr)
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                setPackage("com.whatsapp")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                intent.setPackage(null)
                                context.startActivity(Intent.createChooser(intent, "Share PDF Receipt"))
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF25D366))
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WhatsApp PDF", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onNavigateHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Back to Home", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedButton(
                    onClick = { showRateDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Rate this Product", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedButton(
                    onClick = { onNavigateToReviews(sale!!.productName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View All Reviews", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    
    if (showRateDialog && sale != null) {
        RateProductDialog(
            productName = sale!!.productName,
            
            onDismiss = { showRateDialog = false },
            onSubmit = { rating, feedback ->
                reviewViewModel.submitReview(sale!!.productName, rating, feedback, sale!!.customerName.ifEmpty { "Anonymous" })
                showRateDialog = false
            }
        )
    }
    
    if (reviewState.submitSuccess) {
        AlertDialog(
            onDismissRequest = { reviewViewModel.resetSubmitSuccess() },
            title = { Text("Thank You!") },
            text = { Text("Your review has been submitted successfully.") },
            confirmButton = {
              Button(onClick = { reviewViewModel.resetSubmitSuccess() }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun RateProductDialog(
    productName: String,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableStateOf(5) }
    var feedback by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate $productName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("How would you rate this product?")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    for (i in 1..5) {
                        IconButton(onClick = { rating = i }) {
                            Icon(
                                imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$i Stars",
                                tint = if (i <= rating) androidx.compose.ui.graphics.Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("Feedback (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
          Button(onClick = { onSubmit(rating, feedback) }) {
                Text("Submit Review")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ReceiptRow(label: String, value: String, isBold: Boolean = false, color: androidx.compose.ui.graphics.Color? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.Medium,
            color = color ?: if (isBold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

fun generatePdfReceipt(context: android.content.Context, sale: SaleEntity, shopProfile: ShopProfile, dateStr: String): File {
    val pdfDocument = android.graphics.pdf.PdfDocument()
    val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(400, 600, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas = page.canvas
    val paint = android.graphics.Paint()

    // Header (Shop Name)
    paint.textAlign = android.graphics.Paint.Align.CENTER
    paint.textSize = 24f
    paint.isFakeBoldText = true
    canvas.drawText(shopProfile.name, 200f, 60f, paint)

    // Shop Details
    paint.textSize = 12f
    paint.isFakeBoldText = false
    if (shopProfile.address.isNotBlank()) {
        canvas.drawText(shopProfile.address, 200f, 80f, paint)
    }
    if (shopProfile.phone.isNotBlank()) {
        canvas.drawText("Phone: ${shopProfile.phone}", 200f, 95f, paint)
    }

    // Receipt Title
    paint.textSize = 18f
    paint.isFakeBoldText = true
    canvas.drawText("RECEIPT", 200f, 130f, paint)

    // Line separator
    canvas.drawLine(40f, 145f, 360f, 145f, paint)

    // Transaction Details
    paint.textAlign = android.graphics.Paint.Align.LEFT
    paint.textSize = 14f
    paint.isFakeBoldText = false
    canvas.drawText("Receipt No: #${sale.id}", 40f, 180f, paint)
    canvas.drawText("Date: $dateStr", 40f, 205f, paint)
    canvas.drawText("Customer: ${sale.customerName.ifEmpty { "Cash" }}", 40f, 230f, paint)

    // Item Details
    paint.isFakeBoldText = true
    canvas.drawText("Item Details", 40f, 270f, paint)
    paint.isFakeBoldText = false
    
    val itemDesc = "${sale.productName} ${if(sale.color.isNotBlank()) "(${sale.color})" else ""}"
    canvas.drawText(itemDesc, 40f, 295f, paint)
    
    paint.textAlign = android.graphics.Paint.Align.RIGHT
    
    var currentY = 295f
    if (sale.discount > 0 || sale.taxAmount > 0) {
        canvas.drawText("₹${sale.originalPrice}", 360f, currentY, paint)
        currentY += 20f
        
        if (sale.discount > 0) {
            paint.textAlign = android.graphics.Paint.Align.LEFT
            canvas.drawText("Discount", 40f, currentY, paint)
            paint.textAlign = android.graphics.Paint.Align.RIGHT
            canvas.drawText("-₹${sale.discount}", 360f, currentY, paint)
            currentY += 20f
        }
        if (sale.taxAmount > 0) {
            paint.textAlign = android.graphics.Paint.Align.LEFT
            canvas.drawText("GST (18%)", 40f, currentY, paint)
            paint.textAlign = android.graphics.Paint.Align.RIGHT
            canvas.drawText("+₹${sale.taxAmount}", 360f, currentY, paint)
            currentY += 20f
        }
    } else {
        canvas.drawText("₹${sale.price}", 360f, currentY, paint)
        currentY += 20f
    }

    // Line separator
    paint.textAlign = android.graphics.Paint.Align.LEFT
    canvas.drawLine(40f, currentY, 360f, currentY, paint)
    currentY += 30f

    // Total
    paint.textSize = 16f
    paint.isFakeBoldText = true
    canvas.drawText("Final Amount", 40f, currentY, paint)
    paint.textAlign = android.graphics.Paint.Align.RIGHT
    canvas.drawText("₹${sale.price}", 360f, currentY, paint)

    // Footer
    paint.textAlign = android.graphics.Paint.Align.CENTER
    paint.textSize = 12f
    paint.isFakeBoldText = false
    canvas.drawText("Thank you for your business!", 200f, currentY + 100f, paint)

    pdfDocument.finishPage(page)

    val file = File(context.cacheDir, "Receipt_${sale.id}.pdf")
    try {
        pdfDocument.writeTo(java.io.FileOutputStream(file))
    } catch (e: Exception) {
        e.printStackTrace()
    }
    pdfDocument.close()
    return file
}





