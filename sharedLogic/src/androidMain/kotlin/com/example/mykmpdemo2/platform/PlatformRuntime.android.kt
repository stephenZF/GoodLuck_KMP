package com.example.mykmpdemo2.platform

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.util.Log
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.okhttp.OkHttp
import java.io.File
import java.util.UUID

/**
 * Android 平台实现。
 *
 * 时间基准使用 SystemClock.elapsedRealtime()（开机后单调递增，含深度睡眠时间），
 * 只在进程启动时读取一次 System.currentTimeMillis() 计算偏移；这样既保留 expires_at
 * 所需的 Unix 时间语义，又避免运行中修改系统时间造成 token 提前过期或长期不过期。
 */
private val wallClockOffsetMillis: Long by lazy {
    System.currentTimeMillis() - SystemClock.elapsedRealtime()
}

/** 由宿主 Application 注入平台开关，共享模块自身不读取 Android BuildConfig。 */
object AndroidPlatformConfig {
    @Volatile
    var applicationContext: Context? = null

    @Volatile
    var isDebug: Boolean = false

    /** 允许调用 android.util.Log；宿主未初始化时保持 false，便于纯 JVM 单元测试。 */
    @Volatile
    var enablePlatformLog: Boolean = false
}

/** 安装标识与设备信息按需初始化，避免单元测试触发 Android 文件/系统 API。 */
private object AndroidRequestHeaders {
    @Volatile
    private var cached: PlatformRequestHeaders? = null

    fun current(): PlatformRequestHeaders = cached ?: synchronized(this) {
        cached ?: build().also { cached = it }
    }

    private fun build(): PlatformRequestHeaders {
        val context = AndroidPlatformConfig.applicationContext
        return PlatformRequestHeaders(
            platform = "Android",
            uuid = context?.let { installId(it) } ?: "unknown",
            acceptLanguage = context?.let { language(it) } ?: "zh",
            deviceBrand = Build.BRAND,
            deviceModel = Build.MODEL,
        )
    }

    /** 与参考工程 DeviceUidGenerator 一致：首次生成无横线 UUID 并写入 filesDir/install。 */
    private fun installId(context: Context): String {
        val file = File(context.applicationContext.filesDir, "install")
        if (file.exists()) {
            val existing = file.readText().trim()
            if (existing.isNotEmpty()) return existing
        }
        val id = UUID.randomUUID().toString().replace("-", "")
        file.writeText(id)
        return id
    }

    private fun language(context: Context): String =
        context.resources.configuration.locales.get(0).language.ifBlank { "zh" }
}

actual val httpEngineFactory: HttpClientEngineFactory<*> = OkHttp

actual val platformName: String = "Android ${Build.VERSION.RELEASE}"

actual val platformRequestHeaders: PlatformRequestHeaders
    get() = AndroidRequestHeaders.current()

actual val isDebugBuild: Boolean get() = AndroidPlatformConfig.isDebug

actual fun monotonicMillis(): Long = SystemClock.elapsedRealtime()

actual fun currentEpochSeconds(): Long = (wallClockOffsetMillis + monotonicMillis()) / 1000

actual fun platformLog(
    level: PlatformLogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
) {
    if (!AndroidPlatformConfig.enablePlatformLog) return
    when (level) {
        PlatformLogLevel.DEBUG -> if (isDebugBuild) Log.d(tag, message)
        PlatformLogLevel.INFO -> if (isDebugBuild) Log.i(tag, message)
        PlatformLogLevel.ERROR -> if (throwable != null) {
            Log.e(tag, message, throwable)
        } else {
            Log.e(tag, message)
        }
    }
}
