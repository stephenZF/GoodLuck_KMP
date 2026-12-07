package com.example.mykmpdemo2.feature.countrycode

import com.example.mykmpdemo2.base.UiError
import com.example.mykmpdemo2.domain.model.LetterCountryCodeListBean

/** 国家/国际区号页面状态。 */
sealed interface CountryCodeUiState {
    data object Loading : CountryCodeUiState
    data object Empty : CountryCodeUiState
    data class Success(val result: LetterCountryCodeListBean, val total: Int) : CountryCodeUiState
    data class Error(val error: UiError) : CountryCodeUiState
}
