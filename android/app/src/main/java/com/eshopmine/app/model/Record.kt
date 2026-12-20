package com.eshopmine.app.model

data class Record(
    val id: String,
    val userId: String,
    val name: String,
    val contact: String,
    val service: String,
    val serviceType: String,
    val govtFee: Int?,
    val serviceCharge: Int?,
    val totalAmount: Int?,
    val month: String,
    val createdAt: String,
    val applicationId: String,
    val due: Int,
)

data class SummaryBlock(
    val id: String,
    val month: String,
    val govtFee: Int,
    val serviceCharge: Int,
    val totalAmount: Int,
    val due: Int,
)
