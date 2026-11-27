package com.example.pongkollen.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenFoodFactsApi {

    @GET("api/v2/product/{barcode}.json")
    suspend fun getProduct(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String =
            "status,code,product_name_sv,product_name,brands,nutriments"
    ): OpenFoodFactsResponse
}
