package com.example.iot_demo_software_test_21625.network

import com.example.iot_demo_software_test_21625.model.*
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @POST("register")
    fun registerUser(@Body user: User): Call<Void>

    @GET("check-email")
    fun checkEmail(@Query("email") email: String): Call<Map<String, Boolean>>

    @POST("login")
    fun loginUser(@Body request: LoginRequest): Call<LoginResponse>

    @Multipart
    @POST("upload-profile-pic")
    fun uploadProfileImage(
        @Header("Authorization") token: String,
        @Part image: MultipartBody.Part
    ): Call<Map<String, String>>

    @POST("api/user/addReminder")
    fun addReminder(
        @Body reminder: ReminderRequest,
        @Header("Authorization") token: String
    ): Call<ResponseBody>

    @GET("api/user/reminders")
    fun getReminders(
        @Header("Authorization") token: String
    ): Call<List<ReminderResponse>>

    @PUT("api/user/updateReminder/{id}")
    fun updateReminder(
        @Path("id") id: String,
        @Body reminder: ReminderRequest,
        @Header("Authorization") token: String
    ): Call<ResponseBody>

    @DELETE("api/user/deleteReminder/{id}")
    fun deleteReminder(
        @Header("Authorization") token: String,
        @Path("id") reminderId: String
    ): Call<Void>

    @PATCH("api/user/removeDay/{id}")
    fun removeDayFromReminder(
        @Header("Authorization") token: String,
        @Path("id") reminderId: String,
        @Query("day") day: String
    ): Call<Void>

    @POST("sendOtp")
    fun sendOtp(@Body request: OtpRequest): Call<ResponseBody>

    @POST("verifyOtp")
    fun verifyOtp(@Body request: OtpVerificationRequest): Call<ResponseBody>

    @POST("resetPassword")
    fun resetPassword(@Body body: Map<String, String>): Call<Void>

}
