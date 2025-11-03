package com.example.canvaswordwrap

import android.graphics.Canvas
import android.graphics.Paint

private const val DEFAULT_HORIZONTAL_PADDING = 48f
private const val DEFAULT_LINE_SPACING_MULTIPLIER = 1.2f

fun Canvas.drawTextWrap(
    text: String,
    paint: Paint,
    startX: Float = DEFAULT_HORIZONTAL_PADDING,
    startY: Float = paint.textSize + DEFAULT_HORIZONTAL_PADDING,
    lineSpacingMultiplier: Float = DEFAULT_LINE_SPACING_MULTIPLIER,
    horizontalPadding: Float = DEFAULT_HORIZONTAL_PADDING
) {
    if (text.isEmpty()) {
        return
    }

    val maxWidth = width - (horizontalPadding * 2)
    if (maxWidth <= 0) {
        drawText(text, startX, startY, paint)
        return
    }

    var verticalOffset = startY
    val lineHeight = paint.fontSpacing * lineSpacingMultiplier
    val paragraphs = text.split('\n')

    paragraphs.forEachIndexed { index, paragraph ->
        val words = paragraph.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) {
            drawText("", startX, verticalOffset, paint)
            verticalOffset += lineHeight
            return@forEachIndexed
        }

        val lines = mutableListOf<String>()
        val spaceWidth = paint.measureText(" ")

        var currentLine = StringBuilder()
        var currentLineWidth = 0f

        words.forEachIndexed { wordIndex, word ->
            val wordWidth = paint.measureText(word)
            if (wordWidth > maxWidth) {
                if (currentLineWidth != 0f) {
                    lines.add(currentLine.toString())
                    currentLine = StringBuilder()
                    currentLineWidth = 0f
                }
                var chunk = StringBuilder()
                var chunkWidth = 0f
                word.forEach { ch ->
                    val charString = ch.toString()
                    val charWidth = paint.measureText(charString)
                    if (chunkWidth + charWidth > maxWidth && chunkWidth != 0f) {
                        lines.add(chunk.toString())
                        chunk = StringBuilder()
                        chunkWidth = 0f
                    }
                    chunk.append(ch)
                    chunkWidth += charWidth
                }
                if (chunk.isNotEmpty()) {
                    lines.add(chunk.toString())
                }
            } else {
                val additionalWidth = if (currentLineWidth == 0f) wordWidth else wordWidth + spaceWidth
                if (currentLineWidth + additionalWidth > maxWidth && currentLineWidth != 0f) {
                    lines.add(currentLine.toString())
                    currentLine = StringBuilder(word)
                    currentLineWidth = wordWidth
                } else {
                    if (currentLineWidth != 0f) {
                        currentLine.append(' ')
                        currentLineWidth += spaceWidth
                    }
                    currentLine.append(word)
                    currentLineWidth += wordWidth
                }

                if (wordIndex == words.lastIndex) {
                    lines.add(currentLine.toString())
                }
            }
        }

        lines.forEach { line ->
            drawText(line, startX, verticalOffset, paint)
            verticalOffset += lineHeight
        }

        if (index != paragraphs.lastIndex) {
            verticalOffset += lineHeight
        }
    }
}
