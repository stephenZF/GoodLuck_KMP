package com.example.mykmpdemo2.feature.playervalue

import com.example.mykmpdemo2.base.UiError
import com.example.mykmpdemo2.domain.model.transfer.TransferBean

/** 球员身价列表页面状态。 */
sealed interface PlayerValueUiState {
    data object Loading : PlayerValueUiState
    data object Empty : PlayerValueUiState
    data class Success(val items: List<TransferBean>) : PlayerValueUiState
    data class Error(val error: UiError) : PlayerValueUiState
}
