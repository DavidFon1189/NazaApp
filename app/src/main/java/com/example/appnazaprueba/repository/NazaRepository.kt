package com.example.appnazaprueba.repository

import com.example.appnazaprueba.data.Api
import com.example.appnazaprueba.model.NazaResponse
import retrofit2.Call
import javax.inject.Inject

class NazaRepository @Inject constructor(private val api: Api) {

    fun getNazaFromApi(): Call<List<NazaResponse>> {
        return getDataNaza()
    }

    private fun getDataNaza(): Call<List<NazaResponse>> {
        return api.getNaza("XBPj5dNcEayI5BeJ3todCQ3ZHuRTJi8kEJa3svLd",true, 1)
    }
}