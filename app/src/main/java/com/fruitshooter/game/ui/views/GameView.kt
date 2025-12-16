package com.fruitshooter.game.ui.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.fruitshooter.game.config.GameConfig
import com.fruitshooter.game.config.TargetType
import com.fruitshooter.game.game.GameManager
import com.fruitshooter.game.models.Target
import kotlinx.coroutines.*

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var gameManager: GameManager? = null
    var onShoot: ((Float, Float) -> Unit)? = null

    private val targets = mutableListOf<Target>()
    private val hitEffects = mutableListOf<HitEffect>()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 60f
        textAlign = Paint.Align.CENTER
    }

    private var animationJob: Job? = null
    private var isPaused = false

    data class HitEffect(
        val x: Float,
        val y: Float,
        val text: String,
        val color: Int,
        val startTime: Long
    )

    init {
        // NOTE: Background sẽ set trong XML hoặc code
        // Cần thêm cowboy desert background image
    }

    fun addTarget(target: Target) {
        targets.add(target)
        invalidate()
    }

    fun showHitEffect(target: Target, coinChange: Int) {
        val text = when {
            coinChange > 0 -> "+$coinChange 💰"
            coinChange < 0 -> "$coinChange 💰"
            else -> "💥"
        }

        val color = when (target.type) {
            TargetType.FRUIT -> Color.GREEN
            TargetType.BOMB -> Color.RED
            TargetType.FAKE_TARGET -> Color.YELLOW
        }

        hitEffects.add(HitEffect(target.x, target.y, text, color, System.currentTimeMillis()))
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val currentTime = System.currentTimeMillis()

        // Draw targets
        targets.toList().forEach { target ->
            val elapsed = currentTime - target.spawnTime
            val progress = elapsed.toFloat() / GameConfig.Gameplay.TARGET_RISE_DURATION

            if (progress <= 1f) {
                // Calculate position (parabolic trajectory)
                val currentY = target.startY - (target.maxHeight * progress * (2 - progress))

                drawTarget(canvas, target, target.x, currentY)
            } else {
                targets.remove(target)
            }
        }

        // Draw hit effects
        hitEffects.toList().forEach { effect ->
            val elapsed = currentTime - effect.startTime
            if (elapsed < 1000) {
                val alpha = (255 * (1 - elapsed / 1000f)).toInt()
                textPaint.color = effect.color
                textPaint.alpha = alpha

                val offsetY = elapsed / 3f
                canvas.drawText(effect.text, effect.x, effect.y - offsetY, textPaint)
            } else {
                hitEffects.remove(effect)
            }
        }

        if (!isPaused && (targets.isNotEmpty() || hitEffects.isNotEmpty())) {
            postInvalidateOnAnimation()
        }
    }

    private fun drawTarget(canvas: Canvas, target: Target, x: Float, y: Float) {
        val radius = 60f

        when (target.type) {
            TargetType.FRUIT -> {
                // Draw fruit
                paint.color = getFruitColor(target)
                canvas.drawCircle(x, y, radius, paint)

                // Draw fruit emoji/icon
                textPaint.color = Color.WHITE
                textPaint.alpha = 255
                canvas.drawText(target.fruitType?.icon ?: "🍎", x, y + 20, textPaint)
            }

            TargetType.BOMB -> {
                // Draw bomb
                paint.color = Color.BLACK
                canvas.drawCircle(x, y, radius, paint)
                textPaint.color = Color.WHITE
                textPaint.alpha = 255
                canvas.drawText("💣", x, y + 20, textPaint)
            }

            TargetType.FAKE_TARGET -> {
                // Draw fake target (looks like fruit but different color)
                paint.color = Color.GRAY
                canvas.drawCircle(x, y, radius, paint)
                textPaint.color = Color.WHITE
                textPaint.alpha = 255
                canvas.drawText("❌", x, y + 20, textPaint)
            }
        }
    }

    private fun getFruitColor(target: Target): Int {
        return when (target.fruitType?.name) {
            "WATERMELON" -> Color.rgb(255, 100, 100)
            "APPLE" -> Color.rgb(255, 50, 50)
            "BANANA" -> Color.rgb(255, 220, 50)
            "ORANGE" -> Color.rgb(255, 165, 0)
            "STRAWBERRY" -> Color.rgb(255, 50, 100)
            "PINEAPPLE" -> Color.rgb(255, 200, 50)
            "GRAPE" -> Color.rgb(150, 50, 200)
            "LEMON" -> Color.rgb(255, 255, 50)
            else -> Color.RED
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN && !isPaused) {
            onShoot?.invoke(event.x, event.y)

            // Draw bullet trail effect
            // TODO: Add bullet trail animation

            return true
        }
        return super.onTouchEvent(event)
    }

    fun pause() {
        isPaused = true
    }

    fun resume() {
        isPaused = false
        invalidate()
    }
}