package com.example.mykmpdemo2.feature.login

import android.content.Intent
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.mykmpdemo2.R
import com.example.mykmpdemo2.base.BaseActivity
import com.example.mykmpdemo2.base.UiError
import com.example.mykmpdemo2.base.ViewModelFactory
import com.example.mykmpdemo2.base.displayMessage
import com.example.mykmpdemo2.databinding.ActivityLoginBinding
import com.example.mykmpdemo2.data.repository.DemoAuthRepository
import com.example.mykmpdemo2.di.AppContainer
import com.example.mykmpdemo2.domain.model.toAuthSession
import com.example.mykmpdemo2.domain.usecase.LoginUseCase
import com.example.mykmpdemo2.feature.countrycode.CountryCodeActivity
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class LoginActivity : BaseActivity<ActivityLoginBinding>(ActivityLoginBinding::inflate) {

    override val viewModel: LoginViewModel by viewModels {
        ViewModelFactory { LoginViewModel(LoginUseCase(DemoAuthRepository())) }
    }

    override fun setupViews() {
        binding.loginButton.setOnClickListener {
            binding.loginErrorText.isVisible = false
            viewModel.submit(
                account = binding.accountEditText.text?.toString().orEmpty(),
                password = binding.passwordEditText.text?.toString().orEmpty(),
            )
        }

        binding.accountEditText.doOnTextChanged { _, _, _, _ ->
            viewModel.clearValidationErrors()
            binding.loginErrorText.isVisible = false
        }
        binding.passwordEditText.doOnTextChanged { _, _, _, _ ->
            viewModel.clearValidationErrors()
            binding.loginErrorText.isVisible = false
        }
    }

    override fun observeData() {
        lifecycleScope.launch {
            viewModel.formState
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collect { state ->
                    binding.accountInputLayout.error = state.accountError?.let(::getString)
                    binding.passwordInputLayout.error = state.passwordError?.let(::getString)
                }
        }

        lifecycleScope.launch {
            viewModel.effect
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collect { effect ->
                    when (effect) {
                        is LoginEffect.NavigateToCountryCodes -> {
                            // 登录成功后保存会话，冷启动即可免登录直达主页。
                            AppContainer.sessionStore.save(effect.user.toAuthSession())
                            startActivity(
                                Intent(this@LoginActivity, CountryCodeActivity::class.java)
                                    .putExtra(EXTRA_USER_NAME, effect.user.displayName),
                            )
                            finish()
                        }
                    }
                }
        }
    }

    override fun showLoading(isLoading: Boolean) {
        binding.loginProgressBar.isVisible = isLoading
        binding.loginButton.isEnabled = isLoading.not()
        binding.accountEditText.isEnabled = isLoading.not()
        binding.passwordEditText.isEnabled = isLoading.not()
    }

    override fun showError(error: UiError) {
        binding.loginErrorText.text = error.displayMessage(this)
        binding.loginErrorText.isVisible = true
    }

    companion object {
        const val EXTRA_USER_NAME = "userName"
    }
}
