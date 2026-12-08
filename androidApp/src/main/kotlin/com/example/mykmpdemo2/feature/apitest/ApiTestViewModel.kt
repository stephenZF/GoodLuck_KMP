package com.example.mykmpdemo2.feature.apitest

import com.example.mykmpdemo2.base.BaseViewModel
import com.example.mykmpdemo2.base.IoBlock
import com.example.mykmpdemo2.base.UiError
import com.example.mykmpdemo2.domain.model.CountryCodeBean
import com.example.mykmpdemo2.domain.model.toLetterCountryCodeList
import com.example.mykmpdemo2.domain.model.transfer.PageResult
import com.example.mykmpdemo2.domain.model.transfer.PlayerValueRankMapper
import com.example.mykmpdemo2.domain.model.transfer.TransferBean
import com.example.mykmpdemo2.network.ApiClient
import com.example.mykmpdemo2.network.ApiEndpoints
import com.example.mykmpdemo2.network.UploadFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 接口测试页每种接口展示的条目上限。 */
private const val TEST_PREVIEW_LIMIT = 20

/** 通用请求层验证 ViewModel。 */
class ApiTestViewModel(private val api: ApiClient) : BaseViewModel() {

    private val _uiState = MutableStateFlow(ApiTestUiState())
    val uiState: StateFlow<ApiTestUiState> = _uiState.asStateFlow()

    fun getCountryCodes() = run("GET 国家/国际区号") {
        val response = api.get<Map<String, List<CountryCodeBean?>?>>(
            path = ApiEndpoints.CountryCode.PATH,
            parameters = mapOf("initial_type" to "zh", "keyword" to ""),
        )
        val grouped = response.data.toLetterCountryCodeList("zh")
        val sample = grouped.countries.take(TEST_PREVIEW_LIMIT).joinToString("\n") { item ->
            "${item.name_zh ?: item.name_en ?: item.name_zh_tr.orEmpty()} +${item.phone_code.orEmpty()}"
        }
        "分组数=${grouped.letters.size}，国家数=${grouped.countries.size}\n$sample"
    }

    fun getPlayerValueRanks() = run("GET 球员身价排行") {
        val response = api.get<PageResult<TransferBean>>(
            path = ApiEndpoints.PlayerValue.PATH,
            parameters = mapOf(
                "page_num" to 1,
                "page_size" to 50,
                "continent_id" to 0,
            ),
        )
        val page = PlayerValueRankMapper.map(
            response.data ?: PageResult(),
        )
        val items = page.list.orEmpty()
        val sample = items.take(TEST_PREVIEW_LIMIT).joinToString("\n") { item ->
            "${item.position}. ${item.playerNameDisplay} ${item.transfer_fee_unit.orEmpty()}"
        }
        "总数=${page.total}，当前=${items.size}\n$sample"
    }

    fun postJson() = run("POST JSON（免鉴权回显）") {
        preview(
            api.postRaw(
                path = ApiEndpoints.Test.JSON_POST_URL,
                body = "{\"project\":\"GoodLuck_KMP\",\"test\":true}",
                authenticated = false,
            ),
        )
    }

    fun upload(files: List<UploadFile>) = run("POST 多文件上传") {
        if (files.isEmpty()) throw IllegalArgumentException("未选择文件")
        preview(
            api.uploadRaw(
                path = ApiEndpoints.Attachment.PATH,
                files = files,
                parameters = mapOf("type" to 1),
                description = "KMP 多文件上传测试",
            ),
        )
    }

    private fun run(label: String, block: suspend () -> String) {
        _uiState.value = ApiTestUiState(isLoading = true, result = label)
        launchWithLoading(
            block = IoBlock { "$label\n${block()}" },
            showLoading = false,
            onSuccess = { text ->
                _uiState.value = ApiTestUiState(result = text)
            },
            onError = { throwable ->
                _uiState.value = ApiTestUiState(
                    result = label,
                    error = UiError.from(throwable, "请求失败"),
                )
            },
        )
    }

    /** 测试页只展示响应摘要，完整报文由 ApiLogger 在 debug 下输出。 */
    private fun preview(raw: String): String = raw.take(1200)
}
