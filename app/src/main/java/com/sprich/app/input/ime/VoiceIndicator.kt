package com.sprich.app.input.ime

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.sprich.app.R

/** The bar owns the tap. The icon conveys the action even without color. */
internal class VoiceIndicator(context: Context) : View(context) {
    private enum class Symbol { MIC, STOP, CANCEL, SETUP, LOCK }
    private var symbol = Symbol.MIC
    private var tint = Color.BLACK
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeWidth = 2f }

    init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO }

    fun render(title: Int, api: Boolean, dark: Boolean) {
        val next = when (title) {
            R.string.ime_listening, R.string.ime_whisper_listening -> Symbol.STOP
            R.string.ime_preparing, R.string.ime_loading, R.string.ime_transcribing -> Symbol.CANCEL
            R.string.ime_password -> Symbol.LOCK
            else -> if (ImeBarAction.opensSetup(title)) Symbol.SETUP else Symbol.MIC
        }
        val color = when {
            next == Symbol.STOP -> if (api) 0xff244fba.toInt() else 0xffb21e50.toInt()
            dark -> Color.WHITE
            else -> 0xff221c21.toInt()
        }
        if (next == symbol && color == tint) return
        symbol = next
        tint = color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) = with(canvas) {
        save()
        scale(width / 40f, height / 40f)
        paint.color = tint
        paint.style = Paint.Style.FILL
        drawCircle(20f, 20f, 20f, paint)
        paint.color = if (tint == Color.WHITE) Color.BLACK else Color.WHITE
        when (symbol) {
            Symbol.MIC -> {
                drawRoundRect(16.5f, 9f, 23.5f, 22f, 4f, 4f, paint)
                paint.style = Paint.Style.STROKE
                drawArc(12.5f, 11f, 27.5f, 26f, 0f, 180f, false, paint)
                drawLine(20f, 26f, 20f, 30f, paint)
            }
            Symbol.STOP -> drawRoundRect(13f, 13f, 27f, 27f, 3f, 3f, paint)
            Symbol.CANCEL -> {
                drawLine(14f, 14f, 26f, 26f, paint)
                drawLine(26f, 14f, 14f, 26f, paint)
            }
            Symbol.SETUP -> {
                drawLine(12f, 20f, 28f, 20f, paint)
                drawLine(21f, 13f, 28f, 20f, paint)
                drawLine(21f, 27f, 28f, 20f, paint)
            }
            Symbol.LOCK -> {
                drawRoundRect(12f, 17f, 28f, 29f, 3f, 3f, paint)
                paint.style = Paint.Style.STROKE
                drawRoundRect(15f, 10f, 25f, 22f, 5f, 5f, paint)
            }
        }
        restore()
    }
}
