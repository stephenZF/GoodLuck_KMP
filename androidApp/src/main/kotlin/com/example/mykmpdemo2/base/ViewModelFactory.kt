package com.example.mykmpdemo2.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * 通用 ViewModel 工厂：通过 lambda 创建 ViewModel，避免为每个页面编写专用 Factory。
 *
 * 用法：by viewModels { ViewModelFactory { XxxViewModel(dependency) } }
 */
class ViewModelFactory(
    private val creator: () -> ViewModel,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
