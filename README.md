# GoodLuck_KMP — Kotlin Multiplatform 学习 Demo
一个用于学习 Kotlin Multiplatform 的练手项目：Android 端提供完整 UI，
网络、token、登录会话、数据转换等逻辑放在 sharedLogic/commonMain，
iOS 端通过 expect/actual 复用同一套共享层。