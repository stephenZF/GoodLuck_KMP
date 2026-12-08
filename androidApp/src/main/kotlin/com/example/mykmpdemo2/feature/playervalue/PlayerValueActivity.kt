package com.example.mykmpdemo2.feature.playervalue

import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mykmpdemo2.R
import com.example.mykmpdemo2.base.BaseActivity
import com.example.mykmpdemo2.base.UiError
import com.example.mykmpdemo2.base.ViewModelFactory
import com.example.mykmpdemo2.base.displayMessage
import com.example.mykmpdemo2.databinding.ActivityPlayerValueBinding
import com.example.mykmpdemo2.di.AppContainer
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** 球员身价排行列表页。 */
class PlayerValueActivity : BaseActivity<ActivityPlayerValueBinding>(
    ActivityPlayerValueBinding::inflate,
) {

    override val viewModel: PlayerValueViewModel by viewModels {
        ViewModelFactory { PlayerValueViewModel(AppContainer.dataManager) }
    }

    private lateinit var adapter: PlayerValueAdapter

    override fun setupViews() {
        adapter = PlayerValueAdapter()
        binding.playerValueRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@PlayerValueActivity)
            this.adapter = this@PlayerValueActivity.adapter
            setHasFixedSize(true)
            itemAnimator = null
        }
    }

    override fun observeData() {
        lifecycleScope.launch {
            viewModel.uiState
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collect { renderState(it) }
        }
    }

    private fun renderState(state: PlayerValueUiState) {
        when (state) {
            is PlayerValueUiState.Loading -> {
                hideList()
                binding.stateView.showLoading()
            }
            is PlayerValueUiState.Empty -> {
                hideList()
                binding.stateView.showEmpty(getString(R.string.player_value_empty))
            }
            is PlayerValueUiState.Error -> {
                hideList()
                if (!handleSessionExpired(state.error.code)) {
                    binding.stateView.showError(
                        content = state.error.displayMessage(this),
                        onRetry = { viewModel.load() },
                    )
                }
            }
            is PlayerValueUiState.Success -> {
                adapter.submitList(state.items) {
                    binding.stateView.hide()
                    binding.playerValueRecyclerView.isVisible = true
                    binding.playerValueRecyclerView.scrollToPosition(0)
                }
            }
        }
    }

    /** 加载/空/错误态先清空旧数据，避免列表重新显示时闪现上一批内容。 */
    private fun hideList() {
        binding.playerValueRecyclerView.isVisible = false
        adapter.submitList(emptyList())
    }

    override fun showLoading(isLoading: Boolean) = Unit

    override fun showError(error: UiError) = Unit
}
