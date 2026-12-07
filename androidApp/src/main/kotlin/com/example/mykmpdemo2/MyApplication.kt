package com.example.mykmpdemo2

import android.app.Application
import com.example.mykmpdemo2.di.AppContainer
import com.example.mykmpdemo2.platform.AndroidPlatformConfig

/** 进程启动时注入平台调试开关并初始化共享网络与 token 依赖。 */
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidPlatformConfig.applicationContext = applicationContext
        AndroidPlatformConfig.isDebug = BuildConfig.DEBUG
        AndroidPlatformConfig.enablePlatformLog = true
        AppContainer.init(this)
    }
}
