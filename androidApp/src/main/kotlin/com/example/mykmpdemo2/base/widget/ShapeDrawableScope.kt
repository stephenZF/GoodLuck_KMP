package com.example.mykmpdemo2.base.widget

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.View

/** View 扩展：用 DSL 动态生成 shape 背景。 */
fun View.shapeBg(block: ShapeDrawableScope.() -> Unit) {
    background = ShapeDrawableScope().apply(block).build(context)
}

/** shape 背景配置域。 */
class ShapeDrawableScope {
    enum class ShapeType { RECT, OVAL }

    var shapeType: ShapeType = ShapeType.RECT
    var solidColor: Int? = null

    // 渐变配置，solidColor 与 gradientColors 同时存在时以渐变优先。
    var gradientColors: IntArray? = null
    var gradientOrientation: GradientDrawable.Orientation = GradientDrawable.Orientation.TOP_BOTTOM

    // 统一圆角；四角独立圆角时优先使用 cornerRadii。
    var radiusDp: Float = 0f
    private var cornerRadiiDp: FloatArray? = null

    var strokeWidthDp: Float = 0f
    var strokeColor: Int = 0

    /** 顺序：topLeft, topRight, bottomRight, bottomLeft。 */
    fun cornersDp(topLeft: Float, topRight: Float, bottomRight: Float, bottomLeft: Float) {
        cornerRadiiDp = floatArrayOf(topLeft, topRight, bottomRight, bottomLeft)
    }

    /** 纯色 + 胶囊圆角，常用于按钮背景。 */
    fun maxRadius(bgColor: Int) {
        solidColor = bgColor
        radiusDp = 100f
    }

    fun build(context: Context): GradientDrawable = GradientDrawable().apply {
        shape = when (shapeType) {
            ShapeType.RECT -> GradientDrawable.RECTANGLE
            ShapeType.OVAL -> GradientDrawable.OVAL
        }
        gradientColors?.let {
            colors = it
            orientation = gradientOrientation
        } ?: solidColor?.let(::setColor)

        cornerRadiiDp?.let { dpArr ->
            cornerRadii = floatArrayOf(
                dpArr[0].dpToPx(context), dpArr[0].dpToPx(context),
                dpArr[1].dpToPx(context), dpArr[1].dpToPx(context),
                dpArr[2].dpToPx(context), dpArr[2].dpToPx(context),
                dpArr[3].dpToPx(context), dpArr[3].dpToPx(context),
            )
        } ?: run {
            cornerRadius = radiusDp.dpToPx(context)
        }

        if (strokeWidthDp > 0f) {
            setStroke(strokeWidthDp.dpToPx(context).toInt(), strokeColor)
        }
    }
}

/** dp 转 px，替代参考工程中依赖 AppContext 的私有扩展。 */
fun Float.dpToPx(context: Context): Float = TypedValue.applyDimension(
    TypedValue.COMPLEX_UNIT_DIP,
    this,
    context.resources.displayMetrics,
)
