package com.example.mykmpdemo2.domain.model

/**
 * 首字母分组后的国家/区号列表。
 *
 * [letters] 是按排序规则整理后的分组首字母；[countries] 是按相同顺序展开的扁平列表，
 * UI 可据此直接渲染“字母标题 + 该组国家”的结构。
 */
data class LetterCountryCodeListBean(
    val letters: List<String>,
    val countries: List<CountryCodeBean>,
)
