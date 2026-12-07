package com.example.mykmpdemo2.feature.apitest

import com.example.mykmpdemo2.base.UiError

/** 接口测试页状态。 */
data class ApiTestUiState(
    val isLoading: Boolean = false,
    val result: String = "",
    val error: UiError? = null,
)
