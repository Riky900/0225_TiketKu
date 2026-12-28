package com.tiketku.app.data.remote

import com.tiketku.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // --- Auth ---
    @POST("auth/register") suspend fun register(@Body body: RegisterReq): MessageRes
    @POST("auth/login") suspend fun login(@Body body: LoginReq): TokenRes
    @POST("auth/refresh") suspend fun refresh(@Body body: RefreshReq): Response<TokenRes>
    @POST("auth/logout") suspend fun logout(@Body body: RefreshReq): MessageRes
    @POST("auth/change-password") suspend fun changePassword(@Body body: Map<String, String>): MessageRes

    // --- Rute ---
    @GET("rute") suspend fun getRute(@Query("q") q: String?, @Query("jenis") jenis: String?): List<Rute>
    @GET("rute/{id}") suspend fun getRuteById(@Path("id") id: Int): Rute
    @POST("rute") suspend fun addRute(@Body body: RuteReq): Rute
    @PUT("rute/{id}") suspend fun updateRute(@Path("id") id: Int, @Body body: RuteReq): Rute
    @DELETE("rute/{id}") suspend fun deleteRute(@Path("id") id: Int): MessageRes

    // --- Jadwal ---
    @GET("jadwal") suspend fun getJadwal(
        @Query("q") q: String?, @Query("asal") asal: String?, @Query("tujuan") tujuan: String?,
        @Query("tanggal") tanggal: String?, @Query("jenis") jenis: String?,
        @Query("min_harga") minHarga: Int?, @Query("max_harga") maxHarga: Int?,
    ): List<Jadwal>
    @GET("jadwal/{id}") suspend fun getJadwalById(@Path("id") id: Int): Jadwal
    @POST("jadwal") suspend fun addJadwal(@Body body: JadwalReq): Jadwal
    @PUT("jadwal/{id}") suspend fun updateJadwal(@Path("id") id: Int, @Body body: JadwalReq): Jadwal
    @DELETE("jadwal/{id}") suspend fun deleteJadwal(@Path("id") id: Int): MessageRes

    // --- Pesanan ---
    @GET("pesanan") suspend fun getPesanan(
        @Query("q") q: String?, @Query("status") status: String?, @Query("tanggal") tanggal: String?,
    ): List<Pesanan>
    @GET("pesanan/{id}") suspend fun getPesananById(@Path("id") id: Int): Pesanan
    @POST("pesanan") suspend fun addPesanan(@Body body: PesananReq): Pesanan
    @PUT("pesanan/{id}") suspend fun updatePenumpang(@Path("id") id: Int, @Body body: PenumpangReq): Pesanan
    @POST("pesanan/{id}/bayar") suspend fun bayar(@Path("id") id: Int): Pesanan
    @DELETE("pesanan/{id}") suspend fun batalkan(@Path("id") id: Int): Pesanan

    // --- Users ---
    @GET("users/me") suspend fun me(): User
    @PUT("users/me") suspend fun updateMe(@Body body: ProfileReq): User
    @GET("users") suspend fun getUsers(@Query("q") q: String?): List<User>
    @POST("users") suspend fun addUser(@Body body: UserReq): User
    @PUT("users/{id}") suspend fun updateUser(@Path("id") id: Int, @Body body: UserReq): User
    @DELETE("users/{id}") suspend fun deleteUser(@Path("id") id: Int): MessageRes

    // --- Dashboard admin ---
    @GET("stats") suspend fun stats(): Stats
}
