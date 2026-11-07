package com.example.callrecap.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.callrecap.data.model.YearRecap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.DateFormatSymbols

fun monthName(month: Int?): String =
    month?.let { DateFormatSymbols().months[it - 1] } ?: "—"

fun hourLabel(hour: Int?): String = when (hour) {
    null -> "—"
    0 -> "12 AM"
    12 -> "12 PM"
    else -> if (hour < 12) "$hour AM" else "${hour - 12} PM"
}

// Totals only: contact names belong to other people, so they stay off a public image
private fun drawShareCard(recap: YearRecap): Bitmap {
    val width = 1080
    val height = 1920
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val background = Paint().apply {
        shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(0xFF667EEA.toInt(), 0xFF764BA2.toInt(), Color.BLACK),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), background)

    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }
    fun line(value: String, y: Float, size: Float, bold: Boolean = false, alpha: Int = 255) {
        text.textSize = size
        text.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        text.alpha = alpha
        canvas.drawText(value, width / 2f, y, text)
    }

    line("MY ${recap.year} IN CALLS", 300f, 64f, bold = true, alpha = 220)
    listOf(
        "${recap.conversations}" to "conversations",
        "${recap.totalDuration / 60}" to "minutes talking",
        "${recap.totalUniqueContacts}" to "people",
        monthName(recap.busiestMonth) to "busiest month"
    ).forEachIndexed { index, (value, label) ->
        val y = 620f + index * 300f
        line(value, y, 130f, bold = true)
        line(label, y + 70f, 48f, alpha = 200)
    }
    line("CallRecap", 1800f, 44f, alpha = 170)
    return bitmap
}

suspend fun shareRecap(context: Context, recap: YearRecap) {
    val uri = withContext(Dispatchers.IO) {
        val file = File(context.cacheDir, "share/callrecap-${recap.year}.png")
        file.parentFile?.mkdirs()
        val bitmap = drawShareCard(recap)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(null, uri) // lets the share sheet show a preview
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Share your recap"))
}
