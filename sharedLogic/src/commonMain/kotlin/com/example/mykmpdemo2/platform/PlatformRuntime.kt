package com.example.mykmpdemo2.platform

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import com.example.mykmpdemo2.network.apiJson

/**
 * 平台运行时能力统一入口。
 *
 * 所有 expect/actual 声明集中在本包，按“网络引擎、时钟、日志开关、平台信息、日志输出”分类，
 * 避免各业务模块各自声明平台能力。
 */

/** 平台网络引擎：Android 使用 OkHttp，iOS 使用 Darwin。 */
expect val httpEngineFactory: HttpClientEngineFactory<*>

/** 当前平台的单调时钟（毫秒），用于耗时统计和派生稳定的 Unix 时间。 */
expect fun monotonicMillis(): Long

/**
 * 当前 Unix 时间戳（秒）。
 *
 * Android 不直接使用 System.currentTimeMillis()：该值会随用户修改系统时间跳变，
 * 导致 token 过期判断不稳定；实现中以单调时钟为基准，仅用系统时间计算一次偏移。
 */
expect fun currentEpochSeconds(): Long

/** 当前是否为可调试构建，release 下不输出完整网络报文。 */
expect val isDebugBuild: Boolean

/** 平台名称，供模板层展示。 */
expect val platformName: String

/**
 * 接口公共 Header 所需的平台信息。
 *
 * 对应参考工程 AppContext.setHeader() 中的 Platform / UUID / Accept-Language /
 * Device-Brand / Device-Model；Authorization 由 token 层单独注入。
 */
data class PlatformRequestHeaders(
    val platform: String,
    val uuid: String,
    val acceptLanguage: String,
    val deviceBrand: String,
    val deviceModel: String,
)

/** 平台公共请求头信息；UUID 需做持久化，保证与获取 token 时一致。 */
expect val platformRequestHeaders: PlatformRequestHeaders

/** 日志级别。 */
enum class PlatformLogLevel { DEBUG, INFO, ERROR }

/** 平台日志输出，iOS/Android 各自桥接系统日志。 */
expect fun platformLog(
    level: PlatformLogLevel,
    tag: String,
    message: String,
    throwable: Throwable? = null,
)

/**
 * 构建共享 HTTP 客户端；网络引擎由平台提供，其余配置双端一致。
 *
 * @param baseUrl 环境服务地址，由宿主注入，例如 https://api.test.example/；
 *                可带路径前缀，末尾斜杠会自动补齐。
 */
fun createHttpClient(baseUrl: String): HttpClient {
    val normalizedBaseUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
    return HttpClient(httpEngineFactory) {
        // 关闭默认的状态码异常：业务码统一由 ApiRequestExecutor 解析并映射错误码。
        expectSuccess = false
        install(ContentNegotiation) {
            json(apiJson)
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 15_000
        }
        defaultRequest {
            url(normalizedBaseUrl)
        }
    }
}
