package com.example.appnazaprueba

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appnazaprueba.model.NazaResponse
import com.example.appnazaprueba.repository.NazaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class NazaViewModel @Inject constructor(
    private val nazaRepository: NazaRepository
): ViewModel() {
    private val _isLoading: MutableLiveData<Boolean> by lazy {
        MutableLiveData<Boolean>(true)
    }

    private val _nazaResponseSuccess: MutableLiveData<Response<List<NazaResponse>>> by lazy {
        MutableLiveData<Response<List<NazaResponse>>>()
    }



    private val _errorServerResponse: MutableLiveData<Int> by lazy {
        MutableLiveData<Int>()
    }

    private val _errorResponse: MutableLiveData<String> by lazy {
        MutableLiveData<String>()
    }

    val nazaResponseSuccess: LiveData<Response<List<NazaResponse>>> get() = _nazaResponseSuccess
    val isLoading: LiveData<Boolean> get() = _isLoading
    val errorServerResponse: LiveData<Int> get() = _errorServerResponse
    val errorResponse: LiveData<String> get() = _errorResponse

    fun getNazaDate() {
        viewModelScope.launch (Dispatchers.IO) {
            _isLoading.postValue(true)
            val nazaResponse: Call<List<NazaResponse>> = nazaRepository.getNazaFromApi()
            nazaResponse.enqueue(object : Callback<List<NazaResponse>> {
                override fun onResponse(
                    call: Call<List<NazaResponse>>,
                    response: Response<List<NazaResponse>>
                ) {
                    if (response.isSuccessful){
                        _nazaResponseSuccess.postValue(response)
                        _isLoading.postValue(false)
                    } else {
                        Log.d("TAG", "ISERROR")
                        val jsonObj = JSONObject(response.errorBody()!!.charStream().readText())
                        val errorCode = jsonObj.getString("codigo")
                        val mensaje = jsonObj.getString("mensaje")
                        _errorResponse.postValue("$errorCode $mensaje")
                        _isLoading.postValue(false)
                    }
                }

                override fun onFailure(call: Call<List<NazaResponse>>, t: Throwable) {
                    Log.d("onFailure", "Fallo")
                    _errorServerResponse.postValue(R.string.error_de_comunicacion_servidor)
                    _isLoading.postValue(false)
                }
            })
        }
    }
}