package cz.utb.meteodenik.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface MeteoApi {

    @GET("v1/forecast")
    suspend fun pocasi(
        @Query("latitude") sirka: Double,
        @Query("longitude") delka: Double,
        @Query("current") promenne: String =
            "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"
    ): MeteoOdpovedDto
}