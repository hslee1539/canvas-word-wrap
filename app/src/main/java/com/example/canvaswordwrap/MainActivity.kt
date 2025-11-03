package com.example.canvaswordwrap

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.WindowInsets
import android.view.WindowMetrics
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var bitmapView: ImageView
    private lateinit var bitmap: Bitmap
    private val handler = Handler(Looper.getMainLooper())
    private var currentIndex = 0

    private val sentences = listOf(
        "첫 번째 문장은 사색적인 아침 공기를 묘사합니다.",
        "두 번째 문장은 향긋한 커피 향에 대한 짧은 찬사입니다.",
        "세 번째 문장은 고요한 호수 위를 미끄러지는 바람을 담았습니다.",
        "네 번째 문장은 친구와 나눈 따뜻한 대화를 떠올리게 합니다.",
        "다섯 번째 문장은 낯선 도시의 저녁 노을을 소개합니다.",
        "여섯 번째 문장은 오래된 책에서 풍겨 오는 잉크 냄새를 묘사합니다.",
        "일곱 번째 문장은 느릿하게 흐르는 시간을 사랑스럽게 표현합니다.",
        "여덟 번째 문장은 밤하늘의 별빛이 주는 위로를 담았습니다.",
        "아홉 번째 문장은 빗소리와 함께 찾아오는 평온함을 이야기합니다.",
        "열 번째 문장은 새로운 시작을 기다리는 설렘을 전합니다."
    )

    private val updateRunnable = object : Runnable {
        override fun run() {
            drawSentence(sentences[currentIndex])
            currentIndex = (currentIndex + 1) % sentences.size
            handler.postDelayed(this, 1_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bitmapView = findViewById(R.id.bitmapView)

        val (width, height) = resolveDisplaySize()
        bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        drawSentence(sentences.first())
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }

    private fun drawSentence(sentence: String) {
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 48f
        }

        canvas.drawTextWrap(sentence, paint)
        bitmapView.setImageBitmap(bitmap)
    }

    private fun resolveDisplaySize(): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics: WindowMetrics = windowManager.currentWindowMetrics
            val insets = metrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.navigationBars() or WindowInsets.Type.displayCutout()
            )
            val width = (metrics.bounds.width() - insets.left - insets.right).coerceAtLeast(1)
            val height = (metrics.bounds.height() - insets.top - insets.bottom).coerceAtLeast(1)
            Pair(width, height)
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getMetrics(metrics)
            Pair(
                metrics.widthPixels.coerceAtLeast(1),
                metrics.heightPixels.coerceAtLeast(1)
            )
        }
    }
}
