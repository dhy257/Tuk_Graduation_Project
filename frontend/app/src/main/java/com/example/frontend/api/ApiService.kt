package com.example.frontend.api

import com.example.frontend.model.LoginRequest
import com.example.frontend.model.LoginResponse
import com.example.frontend.model.RegisterRequest
import com.example.frontend.model.RegisterResponse
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/user/register")
    fun registerUser(@Body request: RegisterRequest): Call<ResponseBody>
    //fun registerUser(@Body request: RegisterRequest): Call<RegisterResponse>

    @POST("api/user/login")
    fun loginUser(@Body request: LoginRequest): Call<ResponseBody>
    //fun loginUser(@Body request: LoginRequest): Call<LoginResponse>


}