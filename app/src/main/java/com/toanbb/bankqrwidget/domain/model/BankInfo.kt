package com.toanbb.bankqrwidget.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class BankInfo(
    val code: String,
    val shortName: String,
    val fullName: String,
    val napasBin: String,
    val logoAssetPath: String = "bank_logos/${code.lowercase()}.png"
)
