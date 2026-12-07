package com.example.mykmpdemo2.platform

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.darwin.Darwin
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform
import kotlin.time.TimeSource
import platform.Foundation.NSDate
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUUID
import platform.UIKit.UIDevice

/**
 * iOS 平台实现。
 *
 * 使用系统单调时钟派生 Unix 时间，语义与 Android 的 SystemClock 方案一致；
 * NSDate 仅用于首次计算系统时间偏移。
 */
private const val APPLE_EPOCH_OFFSET_SECONDS = 978_307_200.0

private fun wallClockMillis(): Long =
    ((NSDate().timeIntervalSinceReferenceDate + APPLE_EPOCH_OFFSET_SECONDS) * 1000).toLong()

private val monotonicOrigin = TimeSource.Monotonic.markNow()

private val wallClockOffsetMillis: Long = wallClockMillis() - monotonicMillis()

/** iOS 安装标识持久化在 NSUserDefaults，与获取 token 时保持一致。 */
private object IosRequestHeaders {
    private const val INSTALL_ID_KEY = "mykmpdemo2_install_id"

    fun current(): PlatformRequestHeaders = PlatformRequestHeaders(
        platform = "iOS",
        uuid = installId(),
        acceptLanguage = preferredLanguage(),
        deviceBrand = "Apple",
        deviceModel = UIDevice.currentDevice.model,
    )

    private fun installId(): String {
        val defaults = NSUserDefaults.standardUserDefaults
        val existing = defaults.stringForKey(INSTALL_ID_KEY)
        if (!existing.isNullOrBlank()) return existing
        val id = NSUUID().UUIDString.replace("-", "")
        defaults.setObject(id, INSTALL_ID_KEY)
        return id
    }

    /** AppleLocale 形如 zh_CN，取下划线前语言码作为 Accept-Language。 */
    private fun preferredLanguage(): String {
        val raw = NSUserDefaults.standardUserDefaults.stringForKey("AppleLocale")
        return raw?.substringBefore('_')?.takeIf { it.isNotBlank() } ?: "en"
    }
}

actual val httpEngineFactory: HttpClientEngineFactory<*> = Darwin

actual val platformName: String =
    UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion

actual val platformRequestHeaders: PlatformRequestHeaders
    get() = IosRequestHeaders.current()

@OptIn(ExperimentalNativeApi::class)
actual val isDebugBuild: Boolean = Platform.isDebugBinary

actual fun monotonicMillis(): Long = monotonicOrigin.elapsedNow().inWholeMilliseconds

actual fun currentEpochSeconds(): Long = (wallClockOffsetMillis + monotonicMillis()) / 1000

actual fun platformLog(
    level: PlatformLogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
) {
    val detail = if (throwable != null) "$message\n${throwable.stackTraceToString()}" else message
    when (level) {
        PlatformLogLevel.DEBUG -> if (isDebugBuild) println("DEBUG/$tag: $detail")
        PlatformLogLevel.INFO -> if (isDebugBuild) println("INFO/$tag: $detail")
        PlatformLogLevel.ERROR -> println("ERROR/$tag: $detail")
    }
}
