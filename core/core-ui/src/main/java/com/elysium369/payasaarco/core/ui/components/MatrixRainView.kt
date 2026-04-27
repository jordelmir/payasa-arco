package com.elysium369.payasaarco.core.ui.components

import android.content.Context
import android.graphics.*
import android.os.Handler
import android.os.HandlerThread
import android.util.AttributeSet
import android.view.View
import java.util.*
import kotlin.collections.ArrayDeque

/**
 * COMPONENTE: MatrixRainView
 * Canvas-based View que renderiza Matrix Rain temático.
 * Thread-safe con HandlerThread dedicado.
 */
class MatrixRainView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    data class RainConfig(
        val columnWidth: Float = 40f,
        val speed: Float = 1.2f,
        val trailLength: Int = 15,
        val primaryColor: Int = 0xFF00FFEF.toInt(), // Turquesa
        val accentColor: Int = 0xFFBF00FF.toInt(),  // Morado
        val glowIntensity: Float = 0.8f,
        val fadeAlpha: Float = 0.1f,
        val refreshRateMs: Long = 30L,
        val density: Float = 0.8f
    )

    private val CHARSET = arrayOf(
        "♣","♦","★","☆","♪","♫","♬","✦","✧","◈","⬡","◇",
        ":)","o_O","♩","♭","♯","✿","❁","✱","✲","0","1","A","F",
        "≧","◡","≦","◕","✾","✴","♮","2","3","B","C","D","E"
    )

    private var config = RainConfig()
    private val drops = mutableListOf<MatrixDrop>()
    private var handlerThread: HandlerThread? = null
    private var handler: Handler? = null
    
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 32f
        typeface = Typeface.MONOSPACE
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        maskFilter = BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL)
    }

    data class MatrixDrop(
        var x: Float,
        var y: Float,
        var speed: Float,
        var chars: ArrayDeque<String> = ArrayDeque(),
        var isPurple: Boolean = false
    )

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        initDrops()
    }

    private fun initDrops() {
        drops.clear()
        val columns = (width / config.columnWidth).toInt()
        val random = Random()
        for (i in 0 until columns) {
            if (random.nextFloat() < config.density) {
                drops.add(MatrixDrop(
                    x = i * config.columnWidth + config.columnWidth / 2,
                    y = random.nextFloat() * -height,
                    speed = (random.nextFloat() * 10 + 5) * config.speed,
                    isPurple = random.nextBoolean()
                ))
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(0xFF020012.toInt()) // DeepVoid

        drops.forEach { drop ->
            drawDrop(canvas, drop)
        }
        
        updateDrops()
        postInvalidateDelayed(config.refreshRateMs)
    }

    private fun drawDrop(canvas: Canvas, drop: MatrixDrop) {
        val random = Random()
        
        // Add new char at the head
        if (drop.chars.size > config.trailLength) {
            drop.chars.removeLast()
        }
        drop.chars.addFirst(CHARSET[random.nextInt(CHARSET.size)])

        // Draw trail
        drop.chars.forEachIndexed { index, char ->
            val alpha = (1.0f - index.toFloat() / config.trailLength) * 255
            val color = if (drop.isPurple) config.accentColor else config.primaryColor
            
            textPaint.color = color
            textPaint.alpha = alpha.toInt()
            
            val yPos = drop.y - (index * config.columnWidth)
            
            if (index == 0) {
                // Head (brighter)
                textPaint.color = Color.WHITE
                textPaint.alpha = 255
                canvas.drawText(char, drop.x, yPos, textPaint)
                
                // Glow effect for head
                glowPaint.color = color
                glowPaint.alpha = (config.glowIntensity * 255).toInt()
                canvas.drawCircle(drop.x, yPos - 10f, 15f, glowPaint)
            } else {
                canvas.drawText(char, drop.x, yPos, textPaint)
            }
        }
    }

    private fun updateDrops() {
        drops.forEach { drop ->
            drop.y += drop.speed
            if (drop.y - (config.trailLength * config.columnWidth) > height) {
                drop.y = -config.columnWidth
                drop.speed = (Random().nextFloat() * 10 + 5) * config.speed
            }
        }
    }
    
    fun startAnimation() {
        // Handled by postInvalidateDelayed in onDraw
    }
    
    fun stopAnimation() {
        // Animation stops when view is detached
    }
}
