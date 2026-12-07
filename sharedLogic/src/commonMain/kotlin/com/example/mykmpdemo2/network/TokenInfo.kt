package com.example.mykmpdemo2.network

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.encoding.encodeStructure
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * token 接口返回的数据结构，与现有 TokenInfo 约定保持一致。
 *
 * 服务端字段类型不稳定：expires_at 可能是数字、数字字符串或缺失；
 * expires_in 可能缺失或为非数字字符串。自定义序列化器负责兼容这些情况。
 */
@Serializable(with = TokenInfoSerializer::class)
data class TokenInfo(
    var token: String? = null,
    var expires_at: Long? = null,
    var expires_in: String? = null,
)

/** 兼容数字/字符串/缺失字段的 token 序列化器。 */
object TokenInfoSerializer : KSerializer<TokenInfo> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("TokenInfo") {
        element("token", String.serializer().descriptor, isOptional = true)
        element("expires_at", String.serializer().descriptor, isOptional = true)
        element("expires_in", String.serializer().descriptor, isOptional = true)
    }

    override fun serialize(encoder: Encoder, value: TokenInfo) {
        encoder.encodeStructure(descriptor) {
            value.token?.let { encodeStringElement(descriptor, 0, it) }
            value.expires_at?.let { encodeStringElement(descriptor, 1, it.toString()) }
            value.expires_in?.let { encodeStringElement(descriptor, 2, it) }
        }
    }

    override fun deserialize(decoder: Decoder): TokenInfo {
        val obj = JsonObject.serializer().deserialize(decoder)
        return TokenInfo(
            token = obj.primitive("token")?.content?.takeIf { it.isNotBlank() && it != "null" },
            expires_at = obj.primitive("expires_at")?.asLongOrNull(),
            expires_in = obj.primitive("expires_in")?.content?.takeIf { it.isNotBlank() && it != "null" },
        )
    }

    private fun JsonObject.primitive(name: String): JsonPrimitive? = this[name] as? JsonPrimitive

    private fun JsonPrimitive.asLongOrNull(): Long? =
        content.trim().takeIf { it.isNotEmpty() && it != "null" }
            ?.let { it.toLongOrNull() ?: it.toDoubleOrNull()?.toLong() }
}
