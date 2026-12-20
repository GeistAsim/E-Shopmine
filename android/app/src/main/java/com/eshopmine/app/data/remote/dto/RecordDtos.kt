package com.eshopmine.app.data.remote.dto

import com.eshopmine.app.model.Record
import com.eshopmine.app.model.SummaryBlock
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecordDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("Name") val name: String,
    @SerialName("Contact") val contact: String,
    @SerialName("Service") val service: String,
    @SerialName("Service_Type") val serviceType: String,
    @SerialName("Govt_Fee") val govtFee: Int? = null,
    @SerialName("Service_Charge") val serviceCharge: Int? = null,
    @SerialName("Total_Amount") val totalAmount: Int? = null,
    @SerialName("Month") val month: String,
    @SerialName("Created_At") val createdAt: String,
    @SerialName("Application_ID") val applicationId: String,
    @SerialName("Due") val due: Int,
) {
    fun toDomain(): Record = Record(
        id = id,
        userId = userId,
        name = name,
        contact = contact,
        service = service,
        serviceType = serviceType,
        govtFee = govtFee,
        serviceCharge = serviceCharge,
        totalAmount = totalAmount,
        month = month,
        createdAt = createdAt,
        applicationId = applicationId,
        due = due,
    )
}

@Serializable
data class CreateLogRequest(
    @SerialName("Name") val name: String,
    @SerialName("Contact") val contact: String,
    @SerialName("Service") val service: String,
    @SerialName("Service_Type") val serviceType: String,
    @SerialName("Govt_Fee") val govtFee: Int,
    @SerialName("Service_Charge") val serviceCharge: Int,
    @SerialName("Created_At") val createdAt: String = "Default",
    @SerialName("Application_ID") val applicationId: String = "NA",
    @SerialName("Due") val due: Int,
)

@Serializable
data class UpdateLogRequest(
    @SerialName("id") val id: String,
    @SerialName("Name") val name: String,
    @SerialName("Contact") val contact: String,
    @SerialName("Service") val service: String,
    @SerialName("Service_Type") val serviceType: String,
    @SerialName("Govt_Fee") val govtFee: Int,
    @SerialName("Service_Charge") val serviceCharge: Int,
    @SerialName("Month") val month: String,
    @SerialName("Created_At") val createdAt: String = "Default",
    @SerialName("Application_ID") val applicationId: String = "NA",
    @SerialName("Due") val due: Int,
)

@Serializable
data class DeleteRequest(
    @SerialName("id") val id: String,
)

@Serializable
data class SummaryBlockDto(
    @SerialName("id") val id: String,
    @SerialName("Month") val month: String,
    @SerialName("Govt_Fee") val govtFee: Int,
    @SerialName("Service_Charge") val serviceCharge: Int,
    @SerialName("Total_Amount") val totalAmount: Int,
    @SerialName("Due") val due: Int,
) {
    fun toDomain(): SummaryBlock = SummaryBlock(
        id = id,
        month = month,
        govtFee = govtFee,
        serviceCharge = serviceCharge,
        totalAmount = totalAmount,
        due = due,
    )
}
