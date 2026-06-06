package com.aarogyam7r.test.models.reset_password

data class CodeVerifyData(
    val `data`: Data,
    val status: String,
    val message: String?
) {
    data class Data(
        val token: String
    )
}