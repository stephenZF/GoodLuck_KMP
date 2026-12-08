package com.example.mykmpdemo2.feature.countrycode

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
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
import com.example.mykmpdemo2.databinding.ActivityCountryCodeBinding
import com.example.mykmpdemo2.di.AppContainer
import com.example.mykmpdemo2.feature.apitest.ApiTestActivity
import com.example.mykmpdemo2.feature.login.LoginActivity
import com.example.mykmpdemo2.feature.playervalue.PlayerValueActivity
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** 国家/国际区号列表页。 */
class CountryCodeActivity : BaseActivity<ActivityCountryCodeBinding>(
    ActivityCountryCodeBinding::inflate,
) {

    override val viewModel: CountryCodeViewModel by viewModels {
        ViewModelFactory {
            CountryCodeViewModel(
                AppContainer.dataManager,
                getString(R.string.country_code_initial_type_default),
            )
        }
    }

    private lateinit var adapter: CountryCodeAdapter

    override fun setupViews() {
        intent.getStringExtra(LoginActivity.EXTRA_USER_NAME)
            ?.takeIf { it.isNotBlank() }
            ?.let { binding.welcomeText.text = getString(R.string.list_welcome, it) }

        adapter = CountryCodeAdapter(preferEnglishName = viewModel.initialType.value == "en")
        binding.countryRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@CountryCodeActivity)
            this.adapter = this@CountryCodeActivity.adapter
            setHasFixedSize(true)
            itemAnimator = null
        }

        binding.keywordEditText.setOnEditorActionListener { _, actionId, event ->
            val isSearch = actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event?.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_ENTER)
            if (isSearch) {
                performSearch()
                true
            } else {
                false
            }
        }

        val checkedId = if (viewModel.initialType.value == "en") {
            R.id.initialEnButton
        } else {
            R.id.initialZhButton
        }
        binding.initialTypeGroup.check(checkedId)
        binding.initialTypeGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val type = if (checkedId == R.id.initialEnButton) {
                getString(R.string.country_code_initial_en)
            } else {
                getString(R.string.country_code_initial_zh)
            }
            viewModel.setInitialType(type)
            viewModel.load(currentKeyword())
        }

        binding.loadNetworkButton.setOnClickListener { performSearch() }
        binding.simulateErrorButton.setOnClickListener {
            viewModel.failNextLoad()
            viewModel.load(currentKeyword())
        }
        binding.apiTestButton.setOnClickListener {
            startActivity(Intent(this@CountryCodeActivity, ApiTestActivity::class.java))
        }
        binding.playerValueButton.setOnClickListener {
            startActivity(Intent(this@CountryCodeActivity, PlayerValueActivity::class.java))
        }
    }

    override fun observeData() {
        lifecycleScope.launch {
            viewModel.uiState
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collect { renderState(it) }
        }
    }

    private fun renderState(state: CountryCodeUiState) {
        when (state) {
            is CountryCodeUiState.Loading -> {
                hideList()
                binding.stateView.showLoading()
            }
            is CountryCodeUiState.Empty -> {
                hideList()
                binding.stateView.showEmpty(getString(R.string.country_code_empty))
            }
            is CountryCodeUiState.Error -> {
                hideList()
                if (!handleSessionExpired(state.error.code)) {
                    binding.stateView.showError(
                        content = state.error.displayMessage(this),
                        onRetry = { viewModel.retry() },
                    )
                }
            }
            is CountryCodeUiState.Success -> {
                adapter.preferEnglishName =
                    viewModel.initialType.value == getString(R.string.country_code_initial_en)
                val items = state.result.toUiItems(viewModel.initialType.value)
                binding.totalText.text = getString(R.string.country_code_total, state.total)
                adapter.submitList(items) {
                    binding.stateView.hide()
                    binding.countryRecyclerView.isVisible = true
                    binding.totalText.isVisible = true
                    binding.countryRecyclerView.scrollToPosition(0)
                }
            }
        }
    }

    /** 加载/空/错误态先清空旧数据，避免列表重新显示时闪现上一批内容。 */
    private fun hideList() {
        binding.countryRecyclerView.isVisible = false
        binding.totalText.isVisible = false
        adapter.submitList(emptyList())
    }

    private fun currentKeyword(): String? =
        binding.keywordEditText.text?.toString()?.trim().takeUnless { it.isNullOrBlank() }

    /** 触发搜索：收起软键盘并重新加载，成功后列表回到第一项。 */
    private fun performSearch() {
        hideKeyboard()
        viewModel.load(currentKeyword())
    }

    /** 点击输入框以外区域时收起软键盘并清除输入框焦点。 */
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN && currentFocus == binding.keywordEditText) {
            val rect = Rect()
            binding.keywordInputLayout.getGlobalVisibleRect(rect)
            if (!rect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                hideKeyboard()
            }
        }
        return super.dispatchTouchEvent(event)
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
        imm.hideSoftInputFromWindow(binding.keywordEditText.windowToken, 0)
        binding.keywordEditText.clearFocus()
    }

    // 加载态和错误态都由页面自身 UiState 渲染，不需要额外全局提示。
    override fun showLoading(isLoading: Boolean) = Unit

    override fun showError(error: UiError) = Unit
}
