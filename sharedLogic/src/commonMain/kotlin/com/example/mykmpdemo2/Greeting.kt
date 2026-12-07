package com.example.mykmpdemo2

import com.example.mykmpdemo2.platform.platformName

/** 模板示例：展示统一后的平台信息入口。 */
class Greeting {
    fun greet(): String = sayHello(platformName)
}
