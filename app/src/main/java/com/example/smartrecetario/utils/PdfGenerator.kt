package com.example.smartrecetario.utils

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.smartrecetario.data.local.entity.Ingrediente
import com.example.smartrecetario.data.local.entity.Receta
import java.io.File
import java.io.FileOutputStream

fun generarPdfReceta(
    context: Context,
    receta: Receta,
    ingredientes: List<Ingrediente>
): File {

    val pdfDocument = PdfDocument()
    val paint = Paint()

    val pageInfo = PdfDocument.PageInfo.Builder(
        595,
        842,
        1
    ).create()

    val page = pdfDocument.startPage(pageInfo)
    val canvas = page.canvas

    var y = 50

    paint.textSize = 18f
    paint.isFakeBoldText = true

    canvas.drawText(
        receta.titulo,
        50f,
        y.toFloat(),
        paint
    )

    y += 40

    paint.textSize = 14f
    paint.isFakeBoldText = false

    canvas.drawText(
        "Descripción: ${receta.descripcion}",
        50f,
        y.toFloat(),
        paint
    )

    y += 30

    canvas.drawText(
        "Tiempo: ${receta.tiempoPreparacion} min",
        50f,
        y.toFloat(),
        paint
    )

    y += 30

    canvas.drawText(
        "Coste total: ${"%.2f".format(receta.costeTotal)} €",
        50f,
        y.toFloat(),
        paint
    )

    y += 50

    paint.isFakeBoldText = true

    canvas.drawText(
        "Ingredientes:",
        50f,
        y.toFloat(),
        paint
    )

    y += 30

    paint.isFakeBoldText = false

    ingredientes.forEach { ingrediente ->

        canvas.drawText(
            "- ${ingrediente.nombre} (${ingrediente.cantidad} ${ingrediente.unidad})",
            60f,
            y.toFloat(),
            paint
        )

        y += 25
    }

    pdfDocument.finishPage(page)

    val downloadsFolder = Environment.getExternalStoragePublicDirectory(
        Environment.DIRECTORY_DOWNLOADS
    )

    val file = File(
        downloadsFolder,
        "${receta.titulo}.pdf"
    )

    pdfDocument.writeTo(
        FileOutputStream(file)
    )

    pdfDocument.close()

    return file
}