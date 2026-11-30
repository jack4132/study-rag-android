package com.studynotes.assistant.data.api

import com.studynotes.assistant.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Environment-based instead of hardcoded: debug builds point at your
    // local Uvicorn (via the 10.0.2.2 emulator alias), release builds point
    // at the real Render deployment. Configured per build type in
    // app/build.gradle.kts (buildConfigField "API_BASE_URL") - switching
    // between local/prod now just means picking debug vs release build,
    // nothing to remember to edit by hand here.
    //
    // NOTE: 10.0.2.2 only works from the EMULATOR. If testing on a real
    // physical device instead, override this by changing the debug
    // buildConfigField in build.gradle.kts to your machine's LAN IP, e.g.
    // "http://192.168.1.23:8000/" - Uvicorn must run with --host 0.0.0.0.
    private val BASE_URL = BuildConfig.API_BASE_URL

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
