package com.example.mykmpdemo2.feature.login

import com.example.mykmpdemo2.base.BaseViewModel
import com.example.mykmpdemo2.base.IoBlock
import com.example.mykmpdemo2.domain.usecase.LoginUseCase
import com.example.mykmpdemo2.domain.usecase.LoginValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class LoginViewModel(private val loginUseCase: LoginUseCase) : BaseViewModel() {

    private val _formState = MutableStateFlow(LoginFormUiState())
    val formState: StateFlow<LoginFormUiState> = _formState.asStateFlow()

    // Channel 保证配置变更期间导航事件不会丢失，直到页面开始收集。
    private val _effect = Channel<LoginEffect>(Channel.BUFFERED)
    val effect: Flow<LoginEffect> = _effect.receiveAsFlow()

    fun submit(account: String, password: String) {
        val validation = LoginValidator.validate(account.trim(), password)
        _formState.value = LoginFormUiState(
            accountError = validation.accountError.toMessageRes(),
            passwordError = validation.passwordError.toMessageRes(),
        )
        if (!validation.isValid) return

        launchWithLoading(
            block = IoBlock { loginUseCase(account.trim(), password) },
            onSuccess = { user -> _effect.trySend(LoginEffect.NavigateToCountryCodes(user)) },
        )
    }

    fun clearValidationErrors() {
        if (_formState.value.isValid.not()) {
            _formState.value = LoginFormUiState()
        }
    }
}
