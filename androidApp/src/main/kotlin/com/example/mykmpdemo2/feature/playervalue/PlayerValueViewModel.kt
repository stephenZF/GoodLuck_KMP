package com.example.mykmpdemo2.feature.playervalue

import com.example.mykmpdemo2.base.BaseViewModel
import com.example.mykmpdemo2.base.IoBlock
import com.example.mykmpdemo2.base.UiError
import com.example.mykmpdemo2.data.DataManager
import com.example.mykmpdemo2.domain.model.transfer.PlayerValueRankMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 球员身价列表 ViewModel，当前只加载第一页、全部大洲。 */
class PlayerValueViewModel(
    private val dataManager: DataManager,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow<PlayerValueUiState>(PlayerValueUiState.Loading)
    val uiState: StateFlow<PlayerValueUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = PlayerValueUiState.Loading
        launchWithLoading(
            block = IoBlock {
                dataManager.getPlayerValueRanks(
                    page = 1,
                    pageSize = PlayerValueRankMapper.DEFAULT_PAGE_SIZE,
                    continentId = PlayerValueRankMapper.ALL_CONTINENT_ID,
                )
            },
            showLoading = false,
            onSuccess = { result ->
                val items = result.list.orEmpty()
                _uiState.value = if (items.isEmpty()) {
                    PlayerValueUiState.Empty
                } else {
                    PlayerValueUiState.Success(items)
                }
            },
            onError = { throwable ->
                _uiState.value = PlayerValueUiState.Error(UiError.from(throwable))
            },
        )
    }
}
