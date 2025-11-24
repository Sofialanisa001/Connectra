package com.example.connectra.data.remoto
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Luz IP
    private const val BASE_URL = "http://192.168.1.10/"

    // Sofia IP
    // private const val BASE_URL = "http://192.168.68.113/"

    val api: ConnectraApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ConnectraApi::class.java)
    }
}