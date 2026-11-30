package com.studynotes.assistant.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Local debug: Uvicorn running on your machine with `--host 0.0.0.0`.
    // 0.0.0.0 is a BIND address (Uvicorn listening on all interfaces) - it's
    // not something a client can connect to. From the Android emulator,
    // 10.0.2.2 is the special alias that routes to your host machine's
    // localhost. (If testing on a REAL physical device instead of the
    // emulator, replace this with your machine's LAN IP, e.g.
    // "http://192.168.1.23:8000/" - 10.0.2.2 only works inside the emulator.)
    private const val BASE_URL = "http://10.0.2.2:8000/"

    // Render (production) - swap back to this when done with local testing:
    // private const val BASE_URL = "https://study-notes-rag-cku8.onrender.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor())
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(300, TimeUnit.SECONDS)   // large PDFs can take a while to ingest/embed
        .writeTimeout(300, TimeUnit.SECONDS)  // large PDFs can take a while to upload
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    /** Exposes the raw OkHttpClient + base URL for the streaming client,
     *  which needs lower-level access than Retrofit's suspend functions. */
    val rawOkHttpClient: OkHttpClient get() = okHttpClient
    val baseUrl: String get() = BASE_URL
}
