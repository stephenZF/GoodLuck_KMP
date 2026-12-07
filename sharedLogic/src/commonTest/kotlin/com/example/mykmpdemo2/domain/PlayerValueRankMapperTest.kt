package com.example.mykmpdemo2.domain

import com.example.mykmpdemo2.domain.model.transfer.PageResult
import com.example.mykmpdemo2.domain.model.transfer.PlayerValueRankMapper
import com.example.mykmpdemo2.domain.model.transfer.TransferBean
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 球员身价排行转换逻辑测试。 */
class PlayerValueRankMapperTest {

    @Test
    fun `null 列表返回空集合`() {
        val result = PlayerValueRankMapper.map(PageResult<TransferBean>(), nowSeconds = 1_700_000_000L)
        assertTrue(result.list.isNullOrEmpty())
    }

    @Test
    fun `排名大于零且身价变化时更新名次`() {
        val source = PageResult(
            list = listOf(
                TransferBean(ranking = 5, market_value = 90_000_000L),
                TransferBean(ranking = 0, market_value = 90_000_000L),
                TransferBean(ranking = 3, market_value = 50_000_000L),
            ),
        )
        val result = PlayerValueRankMapper.map(source, nowSeconds = 1_700_000_000L)
        val items = result.list.orEmpty()
        assertEquals(5, items[0].position)
        assertEquals(5, items[1].position)
        assertEquals(3, items[2].position)
    }

    @Test
    fun `身价转换为亿和万单位`() {
        assertEquals("1 亿欧", PlayerValueRankMapper.formatMarketValue(100_000_000L))
        assertEquals("5000 万欧", PlayerValueRankMapper.formatMarketValue(50_000_000L))
        assertEquals("-", PlayerValueRankMapper.formatMarketValue(null))
    }

    @Test
    fun `映射保留分页元信息`() {
        val source = PageResult<TransferBean>(page_num = 2, page_size = 30, total = 40, total_page = 2)
        val result = PlayerValueRankMapper.map(source, nowSeconds = 1_700_000_000L)
        assertEquals(2, result.page_num)
        assertEquals(40, result.total)
    }
}
