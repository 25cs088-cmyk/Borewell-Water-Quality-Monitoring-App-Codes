package com.example.borewellwaterqualityapp.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.random.Random

object CaptchaUtils {
    private const val CAPTCHA_LENGTH = 6
    private const val CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

    fun generateCaptchaText(): String {
        return (1..CAPTCHA_LENGTH)
            .map { CHARACTERS[Random.nextInt(CHARACTERS.length)] }
            .joinToString("")
    }

    fun createCaptchaBitmap(text: String): Bitmap {
        val width = 200
        val height = 80
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.LTGRAY)

        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 40f
            isAntiAlias = true
            isStrikeThruText = Random.nextBoolean()
        }

        // Draw some random lines for noise
        for (i in 0..5) {
            paint.color = Color.rgb(Random.nextInt(256), Random.nextInt(256), Random.nextInt(256))
            canvas.drawLine(
                Random.nextInt(width).toFloat(), Random.nextInt(height).toFloat(),
                Random.nextInt(width).toFloat(), Random.nextInt(height).toFloat(),
                paint
            )
        }

        paint.color = Color.BLACK
        val x = 20f
        val y = height / 2f + 15f
        canvas.drawText(text, x, y, paint)

        return bitmap
    }
}
