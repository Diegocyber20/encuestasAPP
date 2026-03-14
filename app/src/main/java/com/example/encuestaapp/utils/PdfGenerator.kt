package com.example.encuestaapp.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.encuestaapp.model.SurveyResponse

object PdfGenerator {

    fun generatePdf(context: Context, surveyList: List<SurveyResponse>) {
        if (surveyList.isEmpty()) {
            Toast.makeText(context, "No hay datos para exportar", Toast.LENGTH_SHORT).show()
            return
        }

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Tamaño A4
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Configuración de la "tinta" (Paint)
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 24f
            isFakeBoldText = true
        }
        val normalPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 14f
        }

        // Dibujar el contenido en el PDF
        var yPosition = 50f
        canvas.drawText("REPORTE DE ENCUESTAS - CONSUMO DIGITAL", 50f, yPosition, titlePaint)
        yPosition += 40f
        
        canvas.drawText("Total de respuestas: ${surveyList.size}", 50f, yPosition, normalPaint)
        yPosition += 40f

        // Calcular algunas estadísticas rápidas para el PDF
        val instagramUsers = surveyList.count { it.favoriteSocialMedia.contains("Instagram") }
        canvas.drawText("Usuarios de Instagram: $instagramUsers", 50f, yPosition, normalPaint)
        yPosition += 40f

        canvas.drawText("--- DETALLE DE RESPUESTAS ---", 50f, yPosition, titlePaint)
        yPosition += 40f

        for (survey in surveyList.take(20)) { // Mostramos max 20 en la primera página por simplicidad
            canvas.drawText("ID: ${survey.id.takeLast(6)} | Horas: ${survey.usageHours}", 50f, yPosition, normalPaint)
            yPosition += 20f
            canvas.drawText("Redes: ${survey.favoriteSocialMedia.joinToString()}", 50f, yPosition, normalPaint)
            yPosition += 30f
            
            // Si nos acercamos al final de la página, paramos (lógica simplificada)
            if (yPosition > 800f) break
        }

        pdfDocument.finishPage(page)

        // Guardar el PDF en el dispositivo usando MediaStore
        val fileName = "Reporte_Encuestas_${System.currentTimeMillis()}.pdf"
        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
            }

            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
                Toast.makeText(context, "PDF Guardado en Descargas", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error al guardar el PDF", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }
}