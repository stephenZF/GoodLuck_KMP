package com.example.mykmpdemo2.data

import com.example.mykmpdemo2.domain.model.CountryCodeBean
import com.example.mykmpdemo2.domain.model.LetterCountryCodeListBean
import com.example.mykmpdemo2.domain.model.toLetterCountryCodeList
import com.example.mykmpdemo2.domain.model.transfer.PageResult
import com.example.mykmpdemo2.domain.model.transfer.PlayerValueRankMapper
import com.example.mykmpdemo2.domain.model.transfer.TransferBean
import com.example.mykmpdemo2.network.ApiClient
import com.example.mykmpdemo2.network.ApiEndpoints

/**
 * 共享数据层门面，对应参考工程中的 DataManager 职责。
 *
 * 直接调用通用 [ApiClient]，无需为每个接口定义 Api/Envelope/Impl；
 * 本类只暴露业务语义方法与数据转换。
 */
class DataManager(private val api: ApiClient) {

    suspend fun getCountryCodes(
        initialType: String = DEFAULT_INITIAL_TYPE,
        keyword: String? = null,
    ): LetterCountryCodeListBean {
        val response = api.get<Map<String, List<CountryCodeBean?>?>>(
            path = ApiEndpoints.CountryCode.PATH,
            parameters = mapOf(
                "initial_type" to initialType,
                "keyword" to keyword,
            ),
        )
        return response.data.toLetterCountryCodeList(initialType)
    }

    /** 获取球员身价排行榜第一页，continentId 为 0 表示全部大洲。 */
    suspend fun getPlayerValueRanks(
        page: Int = 1,
        pageSize: Int = PlayerValueRankMapper.DEFAULT_PAGE_SIZE,
        continentId: Long = PlayerValueRankMapper.ALL_CONTINENT_ID,
    ): PageResult<TransferBean> {
        val response = api.get<PageResult<TransferBean>>(
            path = ApiEndpoints.PlayerValue.PATH,
            parameters = mapOf(
                "page_num" to page,
                "page_size" to pageSize,
                "continent_id" to continentId,
            ),
        )
        return PlayerValueRankMapper.map(response.data ?: PageResult())
    }

    companion object {
        const val DEFAULT_INITIAL_TYPE = "zh"
    }
}
