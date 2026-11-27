package com.example.pongkollen.data.remote

import com.google.gson.annotations.SerializedName

data class OpenFoodFactsResponse(
    @SerializedName("status") val status: Int = 0,
    @SerializedName("code") val code: String? = null,
    @SerializedName("product") val product: OpenFoodFactsProductDto? = null
)

data class OpenFoodFactsProductDto(
    @SerializedName("product_name_sv") val productNameSv: String? = null,
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("brands") val brands: String? = null,
    @SerializedName("nutriments") val nutriments: OpenFoodFactsNutrimentsDto? = null
)

data class OpenFoodFactsNutrimentsDto(
    @SerializedName("energy-kcal_100g") val energyKcal100g: Double? = null,
    @SerializedName("energy-kj_100g") val energyKj100g: Double? = null,
    @SerializedName("saturated-fat_100g") val saturatedFat100g: Double? = null,
    @SerializedName("sugars_100g") val sugars100g: Double? = null,
    @SerializedName("proteins_100g") val proteins100g: Double? = null,
    @SerializedName("fiber_100g") val fiber100g: Double? = null
)
