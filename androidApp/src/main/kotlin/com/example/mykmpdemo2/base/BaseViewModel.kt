package com.example.mykmpdemo2.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 所有页面的 ViewModel 基类。
 *
 * - loading：全局加载状态；
 * - error：一次性错误事件，由 Activity 生命周期安全地收集；
 * - launchWithLoading：统一封装加载态、任务执行、异常处理和主线程回调。
 */
abstract class BaseViewModel : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableSharedFlow<UiError>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val error: SharedFlow<UiError> = _error.asSharedFlow()

    /**
     * @param block 主任务。Ktor 的 suspend 请求本身在子线程执行，这里不强制切 IO。
     * @param ioBlock 可选的后续 IO 任务（例如数据库缓存），仅在需要时切到 Dispatchers.IO。
     */
    fun <T> launchWithLoading(
        block: IoBlock<T>,
        ioBlock: (IoBlock<T>)? = null,
        showLoading: Boolean = true,
        onSuccess: (T) -> Unit = {},
        onError: (Throwable) -> Unit = {},
    ): Job = viewModelScope.launch {
        if (showLoading) _loading.value = true

        var result: T? = null
        var failure: Throwable? = null
        try {
            val primary = block.execute()
            result = ioBlock?.let { withContext(Dispatchers.IO) { it.execute() } } ?: primary
        } catch (cancellation: CancellationException) {
            // ViewModel 取消不应被误报为 UI 错误。
            throw cancellation
        } catch (throwable: Throwable) {
            failure = throwable
        } finally {
            if (showLoading) _loading.value = false
        }

        val error = failure
        if (error != null) {
            handleError(error)
            withContext(Dispatchers.Main.immediate) { onError(error) }
            return@launch
        }

        @Suppress("UNCHECKED_CAST")
        val value = result as T
        withContext(Dispatchers.Main.immediate) { onSuccess(value) }
    }

    protected open fun handleError(throwable: Throwable) {
        _error.tryEmit(UiError.from(throwable))
    }

    /** 加载态由页面自身 UiState 管理时，可通过此方法同步全局状态。 */
    protected fun setLoading(value: Boolean) {
        _loading.value = value
    }
}
