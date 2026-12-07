package com.example.mykmpdemo2.domain

import com.example.mykmpdemo2.domain.model.CountryCodeBean
import com.example.mykmpdemo2.domain.model.toLetterCountryCodeList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 国家/区号 Map 转分组模型的测试。 */
class CountryCodeMapperTest {

    @Test
    fun nullMapReturnsEmptyResult() {
        val result = null.toLetterCountryCodeList("zh")

        assertEquals(emptyList(), result.letters)
        assertEquals(emptyList(), result.countries)
    }

    @Test
    fun nullListsAndNullItemsAreSkipped() {
        val source = mapOf<String, List<CountryCodeBean?>?>(
            "A" to listOf(null, CountryCodeBean(id = 1, name_zh = "阿根廷")),
            "B" to null,
            "C" to emptyList(),
        )

        val result = source.toLetterCountryCodeList("zh")

        assertEquals(listOf("A"), result.letters)
        assertEquals(listOf(1), result.countries.map { it.id })
    }

    @Test
    fun groupsAreSortedAndMissingInitialsAreFilled() {
        val source = linkedMapOf<String, List<CountryCodeBean?>?>(
            "B" to listOf(CountryCodeBean(id = 2, initial_zh = "B", name_zh = "巴西")),
            "A" to listOf(CountryCodeBean(id = 1, initial_zh = "null", name_zh = "阿根廷")),
            "#" to listOf(CountryCodeBean(id = 3, name_zh = "其他地区")),
            "1" to listOf(CountryCodeBean(id = 4, name_zh = "数字分组")),
        )

        val result = source.toLetterCountryCodeList("zh")

        assertEquals(listOf("1", "A", "B", "#"), result.letters)
        assertEquals(listOf(4, 1, 2, 3), result.countries.map { it.id })
        assertEquals("A", result.countries[1].initial_zh)
    }

    @Test
    fun englishInitialTypeFillsEnglishFieldOnly() {
        val source = mapOf(
            "US" to listOf(CountryCodeBean(id = 1, name_en = "United States")),
        )

        val result = source.toLetterCountryCodeList("en")

        assertEquals("US", result.countries.single().initial_en)
        assertNull(result.countries.single().initial_zh)
    }
}
