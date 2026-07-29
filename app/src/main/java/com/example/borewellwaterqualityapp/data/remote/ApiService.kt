package com.example.borewellwaterqualityapp.data.remote

import com.example.borewellwaterqualityapp.data.models.SensorData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("api/sensors/upload")
    suspend fun uploadSensorData(@Body data: SensorData): Response<Unit>

    @GET("api/sensors/{userId}/history")
    suspend fun getSensorHistory(@Path("userId") userId: String): Response<List<SensorData>>
}
