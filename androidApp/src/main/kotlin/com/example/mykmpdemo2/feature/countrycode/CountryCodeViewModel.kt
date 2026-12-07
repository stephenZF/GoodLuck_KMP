package com.example.mykmpdemo2.feature.countrycode

import com.example.mykmpdemo2.base.BaseViewModel
import com.example.mykmpdemo2.base.IoBlock
import com.example.mykmpdemo2.base.UiError
import com.example.mykmpdemo2.data.DataManager
import com.example.mykmpdemo2.network.ApiErrorCode
import com.example.mykmpdemo2.network.ApiException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/** 国家/国际区号列表 ViewModel。 */
class CountryCodeViewModel(
    private val dataManager: DataManager,
    defaultInitialType: String,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow<CountryCodeUiState>(CountryCodeUiState.Loading)
    val uiState: StateFlow<CountryCodeUiState> = _uiState.asStateFlow()

    private val _initialType = MutableStateFlow(defaultInitialType)
    val initialType: StateFlow<String> = _initialType.asStateFlow()

    private var loadJob: Job? = null
    private var lastKeyword: String? = null
    private val failNext = AtomicBoolean(false)

    init {
        load()
    }

    fun setInitialType(value: String) {
        if (value != _initialType.value) _initialType.value = value
    }

    fun load(keyword: String? = lastKeyword) {
        loadJob?.cancel()
        lastKeyword = keyword
        _uiState.value = CountryCodeUiState.Loading
        loadJob = launchWithLoading(
            // Ktor 的 suspend 请求本身在子线程执行，这里无需再切 IO。
            block = IoBlock {
                if (failNext.getAndSet(false)) {
                    throw ApiException(ApiErrorCode.BUSINESS_ERROR, "模拟请求失败")
                }
                dataManager.getCountryCodes(_initialType.value, keyword?.takeIf { it.isNotBlank() })
            },
            showLoading = false,
            onSuccess = { result ->
                _uiState.value = if (result.countries.isEmpty()) {
                    CountryCodeUiState.Empty
                } else {
                    CountryCodeUiState.Success(result, result.countries.size)
                }
            },
            onError = { throwable ->
                _uiState.value = CountryCodeUiState.Error(UiError.from(throwable))
            },
        )
    }

    fun retry() = load()

    /** 演示页用于触发错误态，错误码会被映射为本地化文案。 */
    fun failNextLoad() {
        failNext.set(true)
    }
}
