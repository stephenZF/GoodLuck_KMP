package com.example.mykmpdemo2.domain.model

/**
 * 把接口返回的 Map<String, List<CountryCodeBean>> 转换为 UI 可直接使用的分组模型。
 *
 * - Map 为 null、分组列表为 null、列表元素为 null 时均安全跳过；
 * - 空分组不进入结果，避免出现只有标题没有内容的区域；
 * - 分组按“数字 -> 字母 -> 特殊分组”的顺序排列，组内条目保持接口原始顺序；
 * - 条目缺失首字母时，用所在分组的 key 补齐，保证首字母分组不丢失。
 */
fun Map<String, List<CountryCodeBean?>?>?.toLetterCountryCodeList(
    initialType: String,
): LetterCountryCodeListBean {
    val useEnglishInitial = initialType.equals("en", ignoreCase = true)
    val grouped = linkedMapOf<String, MutableList<CountryCodeBean>>()

    this.orEmpty()
        .entries
        .sortedBy { (letter, _) -> letter.groupSortKey() }
        .forEach { (letter, rawItems) ->
            val key = letter.cleanGroupKey()
            val items = rawItems.orEmpty().mapNotNull { item ->
                item?.let { normalizeInitial(it, key, useEnglishInitial) }
            }
            if (items.isNotEmpty()) grouped[key] = items.toMutableList()
        }

    return LetterCountryCodeListBean(
        letters = grouped.keys.toList(),
        countries = grouped.values.flatten(),
    )
}

private fun normalizeInitial(
    item: CountryCodeBean,
    groupKey: String,
    useEnglishInitial: Boolean,
): CountryCodeBean {
    val chinese = item.initial_zh.cleanField() ?: if (!useEnglishInitial) groupKey else item.initial_zh
    val english = item.initial_en.cleanField() ?: if (useEnglishInitial) groupKey else item.initial_en
    return if (chinese != item.initial_zh || english != item.initial_en) {
        item.copy(initial_zh = chinese, initial_en = english)
    } else {
        item
    }
}

private fun String.cleanGroupKey(): String =
    trim().takeIf { it.isNotEmpty() && it != "null" } ?: "#"

private fun String?.cleanField(): String? =
    this?.trim()?.takeIf { it.isNotEmpty() && it != "null" }

private fun String.groupSortKey(): String {
    val value = cleanGroupKey()
    val upper = value.uppercase()
    return when {
        value == "#" || value == "其他" || upper == "OTHER" -> "zzzz_$value"
        upper.firstOrNull()?.isDigit() == true -> "0_$upper"
        else -> "1_$upper"
    }
}
