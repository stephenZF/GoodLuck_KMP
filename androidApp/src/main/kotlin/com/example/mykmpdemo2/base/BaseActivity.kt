package com.example.mykmpdemo2.base

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.example.mykmpdemo2.di.AppContainer
import com.example.mykmpdemo2.feature.login.LoginActivity
import com.example.mykmpdemo2.network.ApiErrorCode
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Activity 基类：管理 ViewBinding 生命周期，并按生命周期安全地观察 ViewModel 状态。
 */
abstract class BaseActivity<VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> VB,
) : AppCompatActivity() {

    private var _binding: VB? = null

    protected val binding: VB
        get() = requireNotNull(_binding) { "Binding 仅在 onCreate 与 onDestroy 之间有效" }

    protected open val viewModel: BaseViewModel? = null

    /** 可选通用进度条；各页面可重写 showLoading。 */
    protected open val loadingView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = bindingInflater(layoutInflater, null, false)
        setContentView(binding.root)
        setupViews()
        observeData()
        observeViewModel()
    }

    protected open fun setupViews() = Unit

    protected open fun observeData() = Unit

    protected open fun showLoading(isLoading: Boolean) {
        loadingView?.isVisible = isLoading
    }

    protected open fun showError(error: UiError) {
        Snackbar.make(binding.root, error.displayMessage(this), Snackbar.LENGTH_LONG).show()
    }

    private fun observeViewModel() {
        val vm = viewModel ?: return
        lifecycleScope.launch {
            vm.loading
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collect { showLoading(it) }
        }
        lifecycleScope.launch {
            vm.error
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collect { error ->
                    if (!handleSessionExpired(error.code)) showError(error)
                }
        }
    }

    /** 错误码为 token 失效时清除本地会话并跳登录页，返回 true 表示已处理。 */
    protected fun handleSessionExpired(code: ApiErrorCode?): Boolean {
        if (code != ApiErrorCode.TOKEN_INVALID && code != ApiErrorCode.TOKEN_REFRESH_FAILED) {
            return false
        }
        redirectToLogin()
        return true
    }

    /** token 彻底失效：清除本地登录态并回到登录页。 */
    private fun redirectToLogin() {
        lifecycleScope.launch {
            AppContainer.clearSession()
            startActivity(
                Intent(this@BaseActivity, LoginActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
        }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }
}
