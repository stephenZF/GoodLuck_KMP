package com.example.mykmpdemo2.feature.apitest

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.mykmpdemo2.R
import com.example.mykmpdemo2.base.BaseActivity
import com.example.mykmpdemo2.base.UiError
import com.example.mykmpdemo2.base.ViewModelFactory
import com.example.mykmpdemo2.base.displayMessage
import com.example.mykmpdemo2.databinding.ActivityApiTestBinding
import com.example.mykmpdemo2.di.AppContainer
import com.example.mykmpdemo2.network.UploadFile
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** 通用请求层测试页：验证 GET、JSON POST 与多文件上传。 */
class ApiTestActivity : BaseActivity<ActivityApiTestBinding>(
    ActivityApiTestBinding::inflate,
) {

    override val viewModel: ApiTestViewModel by viewModels {
        ViewModelFactory { ApiTestViewModel(AppContainer.apiClient) }
    }

    private val pickFiles = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.upload(uris.mapNotNull { uri -> readUploadFile(uri) })
        }
    }

    override fun setupViews() {
        binding.countryCodesButton.setOnClickListener { viewModel.getCountryCodes() }
        binding.playerValueRankButton.setOnClickListener { viewModel.getPlayerValueRanks() }
        binding.jsonPostButton.setOnClickListener { viewModel.postJson() }
        binding.multiUploadButton.setOnClickListener { pickFiles.launch("*/*") }
    }

    override fun observeData() {
        lifecycleScope.launch {
            viewModel.uiState
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collect { state ->
                    binding.apiTestProgressBar.isVisible = state.isLoading
                    binding.resultText.text = when {
                        state.error != null -> "${state.result}\n\n${state.error.displayMessage(this@ApiTestActivity)}"
                        state.result.isNotBlank() -> state.result
                        else -> getString(R.string.api_test_result_hint)
                    }
                }
        }
    }

    /** 从系统文件选择器返回的 Uri 中读取字节、文件名与 MIME 类型。 */
    private fun readUploadFile(uri: Uri): UploadFile? {
        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val name = queryDisplayName(uri) ?: uri.lastPathSegment ?: "upload"
        val type = contentResolver.getType(uri) ?: "application/octet-stream"
        return UploadFile(name = name, bytes = bytes, contentType = type)
    }

    private fun queryDisplayName(uri: Uri): String? {
        val cursor: android.database.Cursor? = contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )
        return cursor?.use {
            if (it.moveToFirst()) it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)) else null
        }
    }

    // 测试页的加载态与错误态由自身 UiState 渲染。
    override fun showLoading(isLoading: Boolean) = Unit

    override fun showError(error: UiError) = Unit
}
