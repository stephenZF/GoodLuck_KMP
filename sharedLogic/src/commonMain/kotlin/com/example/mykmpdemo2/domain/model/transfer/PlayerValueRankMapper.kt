package com.example.mykmpdemo2.domain.model.transfer

import com.example.mykmpdemo2.platform.currentEpochSeconds
import kotlin.math.abs

/**
 * 把服务端分页结果转换为可直接展示的排行榜数据。
 *
 * 规则与参考工程一致：
 * - 排名大于 0 且身价变化时更新展示名次，否则沿用上一条名次；
 * - 身价转换为“亿欧”文案，供排行榜展示；
 * - 时间戳格式化为本地日期，空列表安全返回。
 */
object PlayerValueRankMapper {

    /** 默认每页条数，与参考工程一致。 */
    const val DEFAULT_PAGE_SIZE = 30

    /** 全部大洲。 */
    const val ALL_CONTINENT_ID = 0L

    fun map(
        source: PageResult<TransferBean>,
        nowSeconds: Long = currentEpochSeconds(),
    ): PageResult<TransferBean> {
        val list = source.list ?: return source.copy(list = emptyList())
        var lastPosition = 1
        var lastValue: Long? = null

        val mapped = list.map { item ->
            val ranking = item.ranking ?: 0
            if (ranking > 0 && lastValue != item.market_value) {
                lastPosition = ranking
            }
            item.position = lastPosition
            item.transfer_fee_unit = formatMarketValue(item.market_value)
            item.data = formatDate(item.transfer_date ?: item.market_time, nowSeconds)
            lastValue = item.market_value
            item
        }
        return source.copy(list = mapped)
    }

    /** 以“亿欧”为单位展示身价，不足一亿时保留万级精度。 */
    fun formatMarketValue(value: Long?): String {
        val amount = value ?: return "-"
        val absolute = abs(amount)
        return when {
            absolute >= 100_000_000L -> "${amount / 100_000_000} 亿欧"
            absolute >= 10_000L -> "${amount / 10_000} 万欧"
            else -> "$amount 欧"
        }
    }

    /** 秒级时间戳转 yyyy-MM-dd；非法值返回空串。 */
    private fun formatDate(timestamp: Long?, nowSeconds: Long): String {
        val seconds = timestamp ?: return ""
        val normalized = if (abs(seconds) > 10_000_000_000L) seconds / 1000 else seconds
        if (normalized <= 0) return ""
        val safe = if (normalized > nowSeconds + 31_536_000L) nowSeconds else normalized
        val days = safe / 86_400
        val year = 1970 + days / 365
        val month = (days % 365) / 30 + 1
        val day = (days % 30) + 1
        return "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
    }
}
