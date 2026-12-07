package com.example.mykmpdemo2.network

/**
 * 纯 Kotlin 实现的 MD5，仅用于生成 token 接口的 Basic 凭据：
 * `Base64(clientId + ":" + md5(clientSecret))`。
 *
 * 纯 Kotlin 实现可直接被 Android 与 iOS 复用，无需各端分别接入加密 API。
 */
internal object Md5 {
    private val S = intArrayOf(
        7, 12, 17, 22, 7, 12, 17, 22, 7, 12, 17, 22, 7, 12, 17, 22,
        5, 9, 14, 20, 5, 9, 14, 20, 5, 9, 14, 20, 5, 9, 14, 20,
        4, 11, 16, 23, 4, 11, 16, 23, 4, 11, 16, 23, 4, 11, 16, 23,
        6, 10, 15, 21, 6, 10, 15, 21, 6, 10, 15, 21, 6, 10, 15, 21,
    )

    private val K = IntArray(64) { i ->
        // floor(abs(sin(i+1)) * 2^32)；必须先转 Long，Double.toInt() 会在超出 Int 范围时饱和。
        kotlin.math.floor(kotlin.math.abs(kotlin.math.sin((i + 1).toDouble())) * 4294967296.0)
            .toLong().toInt()
    }

    fun hex(input: String): String {
        val bytes = digest(input.encodeToByteArray())
        val hex = "0123456789abcdef"
        return buildString(32) {
            for (byte in bytes) {
                val value = byte.toInt() and 0xff
                append(hex[value ushr 4])
                append(hex[value and 0x0f])
            }
        }
    }

    private fun digest(input: ByteArray): ByteArray {
        val bitLength = input.size.toLong() * 8L
        val paddedSize = ((input.size + 8) / 64 + 1) * 64
        val message = ByteArray(paddedSize)
        input.copyInto(message)
        message[input.size] = 0x80.toByte()
        for (i in 0 until 8) {
            message[paddedSize - 8 + i] = (bitLength ushr (8 * i)).toByte()
        }

        var a0 = 0x67452301
        var b0 = -0x10325477
        var c0 = -0x67452302
        var d0 = 0x10325476

        val words = IntArray(16)
        var offset = 0
        while (offset < paddedSize) {
            for (i in 0 until 16) {
                val p = offset + i * 4
                words[i] = (message[p].toInt() and 0xff) or
                    ((message[p + 1].toInt() and 0xff) shl 8) or
                    ((message[p + 2].toInt() and 0xff) shl 16) or
                    ((message[p + 3].toInt() and 0xff) shl 24)
            }

            var a = a0
            var b = b0
            var c = c0
            var d = d0
            for (i in 0 until 64) {
                val f: Int
                val g: Int
                when {
                    i < 16 -> {
                        f = (b and c) or (b.inv() and d)
                        g = i
                    }
                    i < 32 -> {
                        f = (d and b) or (d.inv() and c)
                        g = (5 * i + 1) and 15
                    }
                    i < 48 -> {
                        f = b xor c xor d
                        g = (3 * i + 5) and 15
                    }
                    else -> {
                        f = c xor (b or d.inv())
                        g = (7 * i) and 15
                    }
                }
                val next = a + f + K[i] + words[g]
                a = d
                d = c
                c = b
                b = b + rotateLeft(next, S[i])
            }
            a0 += a
            b0 += b
            c0 += c
            d0 += d
            offset += 64
        }

        val result = ByteArray(16)
        val state = intArrayOf(a0, b0, c0, d0)
        for (i in 0 until 4) {
            for (j in 0 until 4) {
                result[i * 4 + j] = (state[i] ushr (8 * j)).toByte()
            }
        }
        return result
    }

    private fun rotateLeft(value: Int, bits: Int): Int = (value shl bits) or (value ushr (32 - bits))
}
