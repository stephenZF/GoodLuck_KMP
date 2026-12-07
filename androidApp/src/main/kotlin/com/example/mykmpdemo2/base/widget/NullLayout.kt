package com.example.mykmpdemo2.base.widget

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.mykmpdemo2.R
import com.example.mykmpdemo2.databinding.ViewNullLayoutBinding

/**
 * 通用状态视图：加载中、空数据、错误重试。
 *
 * 从参考工程的 NullLayout 提取核心交互，去掉业务跳转/网络判断等外部依赖，
 * 保留加载点旋转动画和 shapeBg 按钮样式，供各列表页复用。
 */
class NullLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {

    enum class State { HIDE, LOADING, EMPTY, ERROR }

    private val binding = ViewNullLayoutBinding.inflate(LayoutInflater.from(context), this, true)
    private var rotateAnim: ObjectAnimator? = null
    private var retryListener: (() -> Unit)? = null
    private var currentState: State = State.HIDE

    private var defaultTip: String? = null
    private var defaultIcon: Int = R.mipmap.comment_no_comment

    init {
        val array = context.obtainStyledAttributes(attrs, R.styleable.NullLayout, defStyleAttr, 0)
        try {
            defaultTip = array.getString(R.styleable.NullLayout_nl_tip)
            defaultIcon = array.getResourceId(R.styleable.NullLayout_nl_icon, defaultIcon)
            val bottom = array.getDimension(R.styleable.NullLayout_nl_bottom, 0f)
            if (bottom != 0f) {
                val params = binding.stateTip.layoutParams as? ViewGroup.MarginLayoutParams
                if (params != null) {
                    params.bottomMargin = bottom.toInt()
                    binding.stateTip.layoutParams = params
                }
            }
        } finally {
            array.recycle()
        }

        val primary = ContextCompat.getColor(context, R.color.primary)
        binding.stateRefresh.shapeBg {
            radiusDp = 50f
            strokeWidthDp = 1f
            strokeColor = primary
        }
        binding.stateRefresh.setTextColor(primary)
        binding.stateRefresh.setOnClickListener { retryListener?.invoke() }

        showEmpty(defaultTip, defaultIcon)
    }

    /** 显示加载点旋转动画。 */
    fun showLoading() {
        cancelAnimation()
        currentState = State.LOADING
        isVisible = true
        binding.stateLoading.isVisible = true
        binding.stateIcon.isVisible = false
        binding.stateTip.isVisible = false
        binding.stateRefresh.isVisible = false
        startAnimation()
    }

    /** 显示空状态插图与提示。 */
    fun showEmpty(
        content: String? = defaultTip,
        iconRes: Int = defaultIcon,
    ) {
        cancelAnimation()
        currentState = State.EMPTY
        isVisible = true
        binding.stateLoading.isVisible = false
        binding.stateIcon.isVisible = true
        binding.stateIcon.setImageResource(iconRes)
        binding.stateTip.isVisible = true
        binding.stateTip.text = content ?: context.getString(R.string.common_no_data)
        binding.stateRefresh.isVisible = false
    }

    /** 显示错误提示，可选重试按钮。 */
    fun showError(
        content: String?,
        onRetry: (() -> Unit)? = null,
        iconRes: Int = defaultIcon,
    ) {
        cancelAnimation()
        currentState = State.ERROR
        isVisible = true
        binding.stateLoading.isVisible = false
        binding.stateIcon.isVisible = true
        binding.stateIcon.setImageResource(iconRes)
        binding.stateTip.isVisible = true
        binding.stateTip.text = content ?: context.getString(R.string.error_unknown)
        retryListener = onRetry
        binding.stateRefresh.isVisible = onRetry != null
    }

    /** 隐藏整个状态视图。 */
    fun hide() {
        cancelAnimation()
        currentState = State.HIDE
        isVisible = false
    }

    fun loading() = showLoading()
    fun loadingOnly() = showLoading()
    fun setNoData(content: String? = null, iconRes: Int = defaultIcon) = showEmpty(content, iconRes)
    fun setError(content: String?, onRetry: (() -> Unit)? = null) = showError(content, onRetry)

    /** 每次展示都新建动画实例，避免复用已 cancel 的 ObjectAnimator。 */
    private fun startAnimation() {
        cancelAnimation()
        rotateAnim = ObjectAnimator.ofFloat(binding.stateLoading, View.ROTATION, 0f, 360f).apply {
            duration = 1000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            binding.stateLoading.setLayerType(View.LAYER_TYPE_HARDWARE, null)
            start()
        }
    }

    private fun cancelAnimation() {
        rotateAnim?.cancel()
        rotateAnim = null
        binding.stateLoading.rotation = 0f
        binding.stateLoading.setLayerType(View.LAYER_TYPE_NONE, null)
    }

    override fun onDetachedFromWindow() {
        cancelAnimation()
        super.onDetachedFromWindow()
    }
}
