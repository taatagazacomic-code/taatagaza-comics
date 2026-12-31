package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class HealthResponseDto(
    val status: String? = "ok",
    val version: String? = "1.0.0",
    val database: String? = null,
)

@JsonClass(generateAdapter = true)
data class RemoteComicDto(
    val id: String,
    val title: String,
    val creator: String? = null,
    val genre: String? = null,
    val status: String? = null,
    val rating: Float? = null,
    val synopsis: String? = null,
    @Json(name = "total_chapters") val totalChapters: Int? = null,
    @Json(name = "live_schedule_note") val liveScheduleNote: String? = null,
    @Json(name = "cover_url") val coverUrl: String? = null,
    @Json(name = "is_live_featured") val isLiveFeatured: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class RemoteChapterDto(
    val id: String,
    val number: Int,
    val title: String,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "page_count") val pageCount: Int? = null,
)

interface TaatagazaApiService {
    @GET("api/health")
    suspend fun health(): HealthResponseDto

    @GET("api/comics")
    suspend fun getComics(): List<RemoteComicDto>

    @GET("api/comics/{id}/chapters")
    suspend fun getChapters(@Path("id") comicId: String): List<RemoteChapterDto>
}

object TaatagazaApiFactory {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    fun normalizeAndValidateUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val withTrailingSlash = if (trimmed.endsWith("/")) trimmed else "$trimmed/"
        val parsed = withTrailingSlash.toHttpUrlOrNull() ?: return null
        if (parsed.scheme != "http" && parsed.scheme != "https") return null
        return parsed.toString()
    }

    fun create(baseUrl: String): TaatagazaApiService {
        val validated = normalizeAndValidateUrl(baseUrl)
            ?: throw IllegalArgumentException("Enter a valid http:// or https:// URL")
        return Retrofit.Builder()
            .baseUrl(validated)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TaatagazaApiService::class.java)
    }
}
