package com.hastakalashop.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import com.hastakalashop.data.SaleEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfHelper {

    fun generateInvoice(context: Context, sales: List<SaleEntity>) {
        if (sales.isEmpty()) return

        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint()

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Header
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        titlePaint.textSize = 24f
        titlePaint.color = Color.BLACK
        canvas.drawText("HastaKala Shop", 40f, 60f, titlePaint)

        paint.textSize = 12f
        canvas.drawText("Invoice Date: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())}", 40f, 90f, paint)
        canvas.drawText("Customer: ${sales[0].customerName}", 40f, 110f, paint)

        // Table Header
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Product", 40f, 160f, paint)
        canvas.drawText("Price", 300f, 160f, paint)
        canvas.drawText("Qty", 400f, 160f, paint)
        canvas.drawText("Total", 500f, 160f, paint)

        canvas.drawLine(40f, 170f, 550f, 170f, paint)

        // Table Content
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        var yPos = 200f
        var grandTotal = 0

        for (sale in sales) {
            canvas.drawText(sale.productName, 40f, yPos, paint)
            canvas.drawText("₹ ${sale.price}", 300f, yPos, paint)
            canvas.drawText(sale.quantity.toString(), 400f, yPos, paint)
            canvas.drawText("₹ ${sale.price * sale.quantity}", 500f, yPos, paint)
            
            grandTotal += (sale.price * sale.quantity)
            yPos += 30f
        }

        canvas.drawLine(40f, yPos, 550f, yPos, paint)
        yPos += 40f
        
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Grand Total:", 400f, yPos, paint)
        canvas.drawText("₹ $grandTotal", 500f, yPos, paint)

        pdfDocument.finishPage(page)

        val fileName = "Invoice_${System.currentTimeMillis()}.pdf"
        val filePath = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

        try {
            pdfDocument.writeTo(FileOutputStream(filePath))
            Toast.makeText(context, "Invoice generated: $fileName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
        }

        pdfDocument.close()
    }
}
