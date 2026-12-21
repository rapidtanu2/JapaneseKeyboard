package com.kazumaproject.tenkey.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import androidx.appcompat.widget.AppCompatButton

data class TenKeyFlickGuideLabels(
    val center: String,
    val left: String? = null,
    val top: String? = null,
    val right: String? = null,
    val bottom: String? = null,
)

/**
 * 12キー（TenKey）のフリックガイド文字を Canvas 上の対称座標へ均等配置で描画するボタン。
 * ガイド非表示時は通常の AppCompatButton として動作する。
 */
class TenKeyFlickGuideButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = androidx.appcompat.R.attr.buttonStyle,
) : AppCompatButton(context, attrs, defStyleAttr) {

    private var guideLabels: TenKeyFlickGuideLabels? = null
    private var guideScale: Float = 0.50f
    private var guideTextSizePxOverride: Float? = null

    private val centerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val guidePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }

    fun setFlickGuide(
        labels: TenKeyFlickGuideLabels?,
        scale: Float = 0.50f,
        guideTextSizePx: Float? = null,
    ) {
        guideLabels = labels
        guideScale = scale
        guideTextSizePxOverride = guideTextSizePx
        if (labels != null) {
            if (text.isNotEmpty()) {
                text = ""
            }
        }
        invalidate()
    }

    fun setFlickGuideTextSizePx(sizePx: Float?) {
        if (guideTextSizePxOverride == sizePx) return
        guideTextSizePxOverride = sizePx
        if (guideLabels != null) {
            invalidate()
        }
    }

    fun hasFlickGuide(): Boolean = guideLabels != null

    override fun onDraw(canvas: Canvas) {
        val labels = guideLabels
        if (labels == null) {
            super.onDraw(canvas)
            return
        }

        val availableWidth = width - paddingLeft - paddingRight
        val availableHeight = height - paddingTop - paddingBottom
        if (availableWidth <= 0 || availableHeight <= 0) return

        val centerX = paddingLeft + availableWidth / 2f
        val centerY = paddingTop + availableHeight / 2f

        centerPaint.color = currentTextColor
        centerPaint.textSize = textSize
        centerPaint.typeface = typeface

        val configuredGuidePx = guideTextSizePxOverride ?: (textSize * guideScale)
        val guideTextSize = configuredGuidePx.coerceAtMost(minOf(availableWidth, availableHeight) * 0.24f)
        if (guideTextSize <= 0f) return

        guidePaint.color = currentTextColor
        guidePaint.textSize = guideTextSize
        guidePaint.typeface = typeface

        val centerFm = centerPaint.fontMetrics
        val centerBaseline = centerY - (centerFm.ascent + centerFm.descent) / 2f
        if (labels.center.isNotEmpty()) {
            canvas.drawText(labels.center, centerX, centerBaseline, centerPaint)
        }

        val guideFm = guidePaint.fontMetrics
        val verticalInset = maxOf(dpToPx(3f), availableHeight * 0.06f)
        val topBaseline = paddingTop + verticalInset - guideFm.ascent
        val bottomBaseline = height - paddingBottom - verticalInset - guideFm.descent
        val sideBaseline = centerY - (guideFm.ascent + guideFm.descent) / 2f
        val baseSideInset = maxOf(dpToPx(8f), availableWidth * 0.16f)

        labels.top?.takeIf { it.isNotEmpty() }?.let {
            canvas.drawText(it, centerX, topBaseline, guidePaint)
        }
        labels.bottom?.takeIf { it.isNotEmpty() }?.let {
            canvas.drawText(it, centerX, bottomBaseline, guidePaint)
        }
        labels.left?.takeIf { it.isNotEmpty() }?.let { text ->
            val halfW = guidePaint.measureText(text) / 2f
            val x = maxOf(paddingLeft + baseSideInset, paddingLeft + halfW + dpToPx(2f))
            canvas.drawText(text, x, sideBaseline, guidePaint)
        }
        labels.right?.takeIf { it.isNotEmpty() }?.let { text ->
            val halfW = guidePaint.measureText(text) / 2f
            val x = minOf(width - paddingRight - baseSideInset, width - paddingRight - halfW - dpToPx(2f))
            canvas.drawText(text, x, sideBaseline, guidePaint)
        }
    }

    private fun dpToPx(dp: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.displayMetrics)
}
