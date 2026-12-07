package com.example.mykmpdemo2.feature.start

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mykmpdemo2.di.AppContainer
import com.example.mykmpdemo2.feature.countrycode.CountryCodeActivity
import com.example.mykmpdemo2.feature.login.LoginActivity

/**
 * 冷启动路由页：本身无界面。
 *
 * 本地存在有效登录会话且 token 可用时直接进入主页，否则进入登录页；
 * 首次安装或登录态失效时都会落到登录页。
 */
class StartActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = if (AppContainer.hasValidSession()) {
            CountryCodeActivity::class.java
        } else {
            LoginActivity::class.java
        }
        startActivity(Intent(this, target))
        finish()
    }
}
