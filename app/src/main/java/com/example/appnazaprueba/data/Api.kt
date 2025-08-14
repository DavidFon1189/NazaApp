package com.example.appnazaprueba.data

import com.example.appnazaprueba.model.NazaResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface Api {

    @GET("apod")
    fun getNaza(@Query("api_key") apiKey: String, @Query("thumbs") thumbs: Boolean, @Query("count") count: Int): Call<List<NazaResponse>>
}