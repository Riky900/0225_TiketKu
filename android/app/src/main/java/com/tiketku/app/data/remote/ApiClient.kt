package com.tiketku.app.data.remote

import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.tiketku.app.BuildConfig
import com.tiketku.app.data.local.TokenStore
import com.tiketku.app.data.model.RefreshReq
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    val gson: Gson = GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create()

    private val lock = Any()

    private fun retrofit(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(ApiService::class.java)

    private fun baseClient() = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            // BASIC: tidak mencetak header/body agar token tidak bocor ke logcat
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        })

    /**
     * @param onSessionExpired dipanggil ketika Refresh Token ditolak server (REQ-NAV-4).
     */
    fun create(tokens: TokenStore, onSessionExpired: () -> Unit): ApiService {
        // Klien tanpa Authenticator khusus untuk memanggil /auth/refresh
        val plainApi = retrofit(baseClient().build())

        val bearer = Interceptor { chain ->
            val builder = chain.request().newBuilder()
            tokens.access?.let { builder.header("Authorization", "Bearer $it") }
            chain.proceed(builder.build())
        }

        // REQ 3.1.2 (3): Access Token kedaluwarsa -> minta token baru otomatis lalu ulangi request.
        val authenticator = Authenticator { _, response ->
            if (response.request.url.encodedPath.startsWith("/auth/") || response.priorResponse != null) {
                return@Authenticator null
            }
            synchronized(lock) {
                val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
                val current = tokens.access
                // Request lain sudah memperbarui token -> cukup ulangi dengan token terbaru
                if (current != null && current != sentToken) {
                    return@Authenticator response.request.newBuilder().header("Authorization", "Bearer $current").build()
                }
                val refresh = tokens.refresh ?: return@Authenticator null
                val result = try {
                    runBlocking { plainApi.refresh(RefreshReq(refresh)) }
                } catch (e: Exception) {
                    return@Authenticator null // gagal jaringan: jangan hapus sesi
                }
                val body = result.body()
                if (result.isSuccessful && body != null) {
                    tokens.save(body.accessToken, body.refreshToken, body.user)
                    response.request.newBuilder().header("Authorization", "Bearer ${body.accessToken}").build()
                } else {
                    tokens.clear()
                    onSessionExpired()
                    null
                }
            }
        }

        return retrofit(baseClient().addInterceptor(bearer).authenticator(authenticator).build())
    }
}
