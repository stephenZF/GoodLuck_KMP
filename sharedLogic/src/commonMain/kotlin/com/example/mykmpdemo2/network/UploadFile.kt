package com.example.mykmpdemo2.network

/**
 * 平台无关的文件上传模型。
 *
 * Android 从 ContentResolver 读取字节后构造，iOS 可同样传入；
 * 网络层只关心文件名、字节与 MIME 类型。
 */
data class UploadFile(
    val name: String,
    val bytes: ByteArray,
    val contentType: String = "application/octet-stream",
)
