package com.example.mykmpdemo2.domain.model.transfer

import kotlinx.serialization.Serializable

/**
 * 球员转会/身价条目，字段与参考工程保持一致并全部可空。
 * 仅保留列表展示与排序所需字段，本地派生字段用 var 标注。
 */
@Serializable
data class TransferBean(
    /** 服务端排名，大于 0 时作为展示名次的依据。 */
    val ranking: Int? = null,
    val from_team_id: Long? = null,
    val from_team_logo: String? = null,
    var from_team_name: String? = null,
    val id: Long? = null,
    val player_id: Long? = null,
    val player_logo: String? = null,
    val player_name: String? = null,
    val to_team_id: Long? = null,
    val to_team_logo: String? = null,
    var to_team_name: String? = null,
    val transfer_date: Long? = null,
    /** 本地格式化后的转会时间。 */
    var data: String? = null,
    var transfer_fee: String? = null,
    /** 排行榜专用：以“亿”为单位的身价文案。 */
    var transfer_fee_unit: String? = null,
    val type_id: Int? = null,
    var transferType: String? = null,
    var transferTypeResId: Int? = null,
    val country_logo: String? = null,
    val country_name: String? = null,
    val external_id: Long? = null,
    val market_time: Long? = null,
    var date: String? = null,
    /** 身价值，单位欧元。 */
    val market_value: Long? = null,
    val market_value_currency: String? = null,
    val player_name_short: String? = null,
    val team_id: Long? = null,
    val team_logo: String? = null,
    val team_name: String? = null,
    val team_name_short: String? = null,
    val update_time: String? = null,
    /** 本地展示名次。 */
    var position: Int? = null,
) {
    val playerNameDisplay: String
        get() = player_name_short?.takeIf { it.isNotBlank() } ?: player_name ?: "-"

    val teamNameDisplay: String
        get() = team_name_short?.takeIf { it.isNotBlank() } ?: team_name ?: "-"
}
