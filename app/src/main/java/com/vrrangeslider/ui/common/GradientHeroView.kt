package com.vrrangeslider.ui.common

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import com.vr.rangeslider.core.color.GradientColors
import com.vrrangeslider.R
import kotlin.math.cos
import kotlin.math.sin

class GradientHeroView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    constructor(context: Context) : this(context, null)

    private val base = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clip = Path()
    private val bounds = RectF()
    private val colors = GradientColors.smooth(intArrayOf(
        ContextCompat.getColor(context, R.color.hero_start),
        ContextCompat.getColor(context, R.color.hero_middle),
        ContextCompat.getColor(context, R.color.hero_end),
    ))
    private val corner = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 32f, resources.displayMetrics)
    private var phase = 0f
    private val drift = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
        duration = DRIFT_MILLIS
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            phase = it.animatedValue as Float
            invalidate()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        drift.start()
    }

    override fun onDetachedFromWindow() {
        drift.cancel()
        super.onDetachedFromWindow()
    }

    private val shaderMatrix = Matrix()
    private var baseShader: LinearGradient? = null
    private var lightShader: RadialGradient? = null
    private var skyShader: RadialGradient? = null

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(resolveSize(0, widthMeasureSpec), resolveSize(0, heightMeasureSpec))
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bounds.set(0f, 0f, w.toFloat(), h.toFloat())
        clip.reset()
        clip.addRoundRect(bounds, floatArrayOf(0f, 0f, 0f, 0f, corner, corner, corner, corner), Path.Direction.CW)
        baseShader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), colors, null, Shader.TileMode.CLAMP)
        lightShader = RadialGradient(0f, 0f, w * 0.55f, Color.argb(56, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        skyShader = RadialGradient(0f, 0f, w * 0.5f, Color.argb(70, 56, 189, 248), Color.TRANSPARENT, Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.save()
        canvas.clipPath(clip)
        shaderMatrix.setTranslate(w * 0.2f * cos(phase), h * 0.12f * sin(phase))
        base.shader = baseShader?.also { it.setLocalMatrix(shaderMatrix) }
        canvas.drawRect(bounds, base)
        drawBlob(canvas, lightShader, w * (0.82f + 0.06f * sin(phase)), h * (0.18f + 0.05f * cos(phase)), w * 0.55f)
        drawBlob(canvas, skyShader, w * (0.1f + 0.05f * cos(phase)), h * (0.85f + 0.04f * sin(phase)), w * 0.5f)
        canvas.restore()
    }

    private fun drawBlob(canvas: Canvas, shader: RadialGradient?, cx: Float, cy: Float, radius: Float) {
        shader ?: return
        shaderMatrix.setTranslate(cx, cy)
        shader.setLocalMatrix(shaderMatrix)
        glow.shader = shader
        canvas.drawCircle(cx, cy, radius, glow)
    }

    private companion object {
        const val DRIFT_MILLIS = 14_000L
    }
}
