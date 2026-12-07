package com.example.mykmpdemo2.network

import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.content.PartData
import io.ktor.utils.io.ByteReadChannel

/**
 * 通用接口调用门面。
 *
 * 新增业务接口只需调用 get/post/upload 并声明返回类型，
 * 不再为每个接口单独编写 Api 接口、Envelope 类和 Ktor 实现类。
 */
class ApiClient(val executor: ApiRequestExecutor) {

    suspend inline fun <reified T> get(
        path: String,
        parameters: Map<String, Any?> = emptyMap(),
        authenticated: Boolean = true,
    ): ApiEnvelope<T> = request(
        method = HttpMethod.Get,
        path = path,
        parameters = parameters,
        authenticated = authenticated,
    )

    suspend inline fun <reified T> post(
        path: String,
        body: String? = null,
        parameters: Map<String, Any?> = emptyMap(),
        authenticated: Boolean = true,
    ): ApiEnvelope<T> = request(
        method = HttpMethod.Post,
        path = path,
        parameters = parameters,
        body = body,
        authenticated = authenticated,
    )

    suspend inline fun <reified T> upload(
        path: String,
        files: List<UploadFile>,
        parameters: Map<String, Any?> = emptyMap(),
        description: String? = null,
        partName: String = "files",
        authenticated: Boolean = true,
    ): ApiEnvelope<T> = executor.execute(
        path = path,
        method = HttpMethod.Post,
        parameters = parameters,
        body = buildMultipart(files, description, partName),
        contentType = null,
        authenticated = authenticated,
        logBody = describeUpload(files, description, partName),
    ) { raw -> apiJson.decodeFromString(raw) }

    /** 返回原始响应体，便于测试接口观察服务端返回。 */
    suspend fun getRaw(
        path: String,
        parameters: Map<String, Any?> = emptyMap(),
        authenticated: Boolean = true,
    ): String = executor.execute(
        path = path,
        method = HttpMethod.Get,
        parameters = parameters,
        authenticated = authenticated,
    ) { it }

    /** 返回原始响应体的 POST，便于验证 JSON 请求与非信封响应。 */
    suspend fun postRaw(
        path: String,
        body: String? = null,
        parameters: Map<String, Any?> = emptyMap(),
        authenticated: Boolean = true,
    ): String = executor.execute(
        path = path,
        method = HttpMethod.Post,
        parameters = parameters,
        body = body,
        authenticated = authenticated,
    ) { it }

    /** 返回原始响应体的文件上传，便于测试接口观察服务端返回。 */
    suspend fun uploadRaw(
        path: String,
        files: List<UploadFile>,
        parameters: Map<String, Any?> = emptyMap(),
        description: String? = null,
        partName: String = "files",
        authenticated: Boolean = true,
    ): String = executor.execute(
        path = path,
        method = HttpMethod.Post,
        parameters = parameters,
        body = buildMultipart(files, description, partName),
        contentType = null,
        authenticated = authenticated,
        logBody = describeUpload(files, description, partName),
    ) { it }

    suspend inline fun <reified T> request(
        method: HttpMethod,
        path: String,
        parameters: Map<String, Any?> = emptyMap(),
        body: String? = null,
        authenticated: Boolean = true,
    ): ApiEnvelope<T> = executor.execute(
        path = path,
        method = method,
        parameters = parameters,
        body = body,
        authenticated = authenticated,
    ) { raw -> apiJson.decodeFromString(raw) }

    /** 按参考工程约定组装 multipart：文本字段 description + 多个文件字段 files。 */
    fun buildMultipart(
        files: List<UploadFile>,
        description: String?,
        partName: String,
    ): MultiPartFormDataContent {
        val parts = mutableListOf<PartData>()
        if (!description.isNullOrBlank()) {
            parts += PartData.FormItem(
                value = description,
                dispose = {},
                partHeaders = Headers.build {
                    append(HttpHeaders.ContentDisposition, "form-data; name=\"description\"")
                },
            )
        }
        files.forEach { file ->
            val type = try {
                ContentType.parse(file.contentType)
            } catch (_: Exception) {
                ContentType.Application.OctetStream
            }
            parts += PartData.FileItem(
                provider = { ByteReadChannel(file.bytes) },
                dispose = {},
                partHeaders = Headers.build {
                    append(
                        HttpHeaders.ContentDisposition,
                        "form-data; name=\"${partName.escape()}\"; filename=\"${file.name.escape()}\"",
                    )
                    append(HttpHeaders.ContentType, type.toString())
                },
            )
        }
        return MultiPartFormDataContent(parts)
    }

    /** 文件二进制不适合写入日志，只输出文件名、大小和类型用于定位。 */
    fun describeUpload(
        files: List<UploadFile>,
        description: String?,
        partName: String,
    ): String = buildString {
        append("multipart partName=$partName description=${description.orEmpty()}")
        files.forEach { append("; file=${it.name} size=${it.bytes.size} type=${it.contentType}") }
    }

    fun String.escape(): String = replace("\"", "%22").replace("\n", "%0A").replace("\r", "%0D")
}
