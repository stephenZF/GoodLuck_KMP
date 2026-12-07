package com.example.mykmpdemo2.base

/**
 * 可命名封装的 suspend 任务单元。
 *
 * launchWithLoading 直接执行 block（Ktor 等网络客户端本身已在子线程挂起），
 * 仅把可选的 ioBlock 调度到 Dispatchers.IO。
 */
fun interface IoBlock<T> {
    suspend fun execute(): T
}
