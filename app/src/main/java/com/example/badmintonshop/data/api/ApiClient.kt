package com.example.badmintonshop.data.api

import com.google.gson.JsonParser
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    /**
     * Default Android Emulator -> host machine localhost:3000.
     * If testing on a physical phone over Wi-Fi, change to your PC's LAN IP (e.g. "http://192.168.1.10:3000/").
     */
    const val BASE_URL = "http://127.0.0.1:3000/"

    @Volatile
    var authToken: String? = null

    private val authInterceptor = Interceptor { chain ->
        val token = authToken
        val request = if (!token.isNullOrBlank()) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val apiService: BadmintonApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BadmintonApiService::class.java)
    }

    /**
     * Resolve relative backend image paths (e.g. "/uploads/prod_123.png") into a full URL
     * pointing at BASE_URL so Coil AsyncImage can load them on Emulator or LAN devices.
     */
    fun resolveImageUrl(imageUrl: String): String {
        val trimmed = imageUrl.trim()
        if (trimmed.isEmpty() || trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }
        val base = BASE_URL.trimEnd('/')
        val path = if (trimmed.startsWith("/")) trimmed else "/$trimmed"
        return "$base$path"
    }

    /** Extract the Vietnamese error message from backend JSON `{"error": "..."}`. */
    fun extractErrorMessage(response: Response<*>, fallback: String = "Lỗi kết nối máy chủ"): String {
        val raw = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (!raw.isNullOrBlank()) {
            try {
                val obj = JsonParser.parseString(raw).asJsonObject
                val msg = obj.get("error")?.asString
                if (!msg.isNullOrBlank()) return msg
            } catch (_: Exception) {
                // Non-JSON error body
            }
        }
        return "$fallback (HTTP ${response.code()})"
    }
}
