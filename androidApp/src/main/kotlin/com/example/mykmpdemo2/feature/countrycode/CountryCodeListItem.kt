package com.example.mykmpdemo2.feature.countrycode

import com.example.mykmpdemo2.domain.model.CountryCodeBean
import com.example.mykmpdemo2.domain.model.LetterCountryCodeListBean

/** 列表中的两种行类型：首字母标题与国家条目。 */
sealed interface CountryCodeListItem {
    data class LetterHeader(val letter: String) : CountryCodeListItem
    data class Country(val bean: CountryCodeBean) : CountryCodeListItem
}

/** 按 conversion 阶段确定的 letters 顺序展开为 UI 行，保持首字母分组。 */
fun LetterCountryCodeListBean.toUiItems(initialType: String): List<CountryCodeListItem> = buildList {
    letters.forEach { letter ->
        add(CountryCodeListItem.LetterHeader(letter))
        countries
            .filter { it.initialFor(initialType).equals(letter, ignoreCase = true) }
            .forEach { add(CountryCodeListItem.Country(it)) }
    }
}

private fun CountryCodeBean.initialFor(initialType: String): String =
    if (initialType.equals("en", ignoreCase = true)) {
        initial_en?.takeIf { it.isNotBlank() } ?: "#"
    } else {
        initial_zh?.takeIf { it.isNotBlank() } ?: "#"
    }
