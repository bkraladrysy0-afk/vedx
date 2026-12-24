package com.videx.app.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.videx.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class PremiumSyncRequest(
    val phoneE164: String,
    val codeSha256: String,
    val isPremium: Boolean,
    val activatedAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class PremiumStatusResponse(
    val isPremium: Boolean = false,
    val codeSha256: String = "",
    val activatedAtMillis: Long = 0L,
    val message: String = "",
    val alreadyBoundToOtherPhone: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ScriptSplitRequest(
    val prompt: String,
    val durationSec: Int,
    val aspectRatio: String,
    val resolution: String
)

@JsonClass(generateAdapter = true)
data class RemoteSceneDto(
    val index: Int,
    val titleAr: String,
    val narrativePrompt: String,
    val cameraMovement: String,
    val continuityDirective: String
)

@JsonClass(generateAdapter = true)
data class ScriptSplitResponse(
    val characters: String,
    val wardrobe: String,
    val visualFeatures: String,
    val lighting: String,
    val setting: String,
    val colorPaletteHex: String = "#13293D",
    val accentHex: String = "#00E5FF",
    val scenes: List<RemoteSceneDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ClipGenerateRequest(
    val projectId: String,
    val sceneIndex: Int,
    val prompt: String,
    val storyBibleJson: String,
    val aspectRatio: String,
    val resolution: String,
    val referenceFrameBase64: String?,
    val durationSec: Int = 10,
    val priority: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ClipGenerateResponse(
    val clipUrl: String = "",
    val lastFrameUrl: String = ""
)

interface VidexApiService {
    @POST("v1/premium/sync")
    suspend fun syncPremium(@Body request: PremiumSyncRequest): Response<PremiumStatusResponse>

    @GET("v1/premium/status")
    suspend fun checkPremiumStatus(@Query("phone") phoneE164: String): Response<PremiumStatusResponse>

    @POST("v1/video/split-script")
    suspend fun splitScript(@Body request: ScriptSplitRequest): Response<ScriptSplitResponse>

    @POST("v1/video/generate-clip")
    suspend fun generateClip(@Body request: ClipGenerateRequest): Response<ClipGenerateResponse>
}

object VidexApiClient {
    val rawBaseUrl: String
        get() = runCatching { BuildConfig.BACKEND_BASE_URL.trim() }.getOrDefault("")

    val isMockMode: Boolean
        get() = rawBaseUrl.isBlank() ||
            (!rawBaseUrl.startsWith("https://") && !rawBaseUrl.startsWith("http://"))

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val service: VidexApiService? by lazy {
        if (isMockMode) return@lazy null
        val normalizedBase = if (rawBaseUrl.endsWith("/")) rawBaseUrl else "$rawBaseUrl/"
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
            else HttpLoggingInterceptor.Level.NONE
        }
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        runCatching {
            Retrofit.Builder()
                .baseUrl(normalizedBase)
                .client(okHttp)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(VidexApiService::class.java)
        }.getOrNull()
    }
}
