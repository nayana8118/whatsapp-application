package com.example.service

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CloudApiTextMessage(
    @Json(name = "preview_url") val previewUrl: Boolean = false,
    @Json(name = "body") val body: String
)

@JsonClass(generateAdapter = true)
data class CloudApiMessageRequest(
    @Json(name = "messaging_product") val messagingProduct: String = "whatsapp",
    @Json(name = "recipient_type") val recipientType: String = "individual",
    @Json(name = "to") val to: String,
    @Json(name = "type") val type: String = "text",
    @Json(name = "text") val text: CloudApiTextMessage
)

@JsonClass(generateAdapter = true)
data class CloudApiMessageContact(
    @Json(name = "input") val input: String,
    @Json(name = "wa_id") val waId: String
)

@JsonClass(generateAdapter = true)
data class CloudApiMessageItem(
    @Json(name = "id") val id: String
)

@JsonClass(generateAdapter = true)
data class CloudApiMessageResponse(
    @Json(name = "messaging_product") val messagingProduct: String?,
    @Json(name = "contacts") val contacts: List<CloudApiMessageContact>?,
    @Json(name = "messages") val messages: List<CloudApiMessageItem>?
)

@JsonClass(generateAdapter = true)
data class CloudApiErrorDetail(
    @Json(name = "message") val message: String,
    @Json(name = "type") val type: String?,
    @Json(name = "code") val code: Int?,
    @Json(name = "error_subcode") val errorSubcode: Int?,
    @Json(name = "fbtrace_id") val fbtraceId: String?
)

@JsonClass(generateAdapter = true)
data class CloudApiErrorResponse(
    @Json(name = "error") val error: CloudApiErrorDetail
)

interface WhatsAppCloudApiRetrofit {
    @POST("{phoneNumberId}/messages")
    suspend fun sendMessage(
        @Path("phoneNumberId") phoneNumberId: String,
        @Header("Authorization") authorization: String,
        @Body request: CloudApiMessageRequest
    ): Response<CloudApiMessageResponse>
}

sealed class CloudApiResult {
    data class Success(val messageId: String, val recipientWaId: String) : CloudApiResult()
    data class Error(val code: Int?, val message: String, val isRateLimit: Boolean = false) : CloudApiResult()
}

class WhatsAppCloudApiClient {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://graph.facebook.com/v21.0/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val apiService = retrofit.create(WhatsAppCloudApiRetrofit::class.java)

    suspend fun sendMessage(
        phoneNumberId: String,
        accessToken: String,
        toPhoneNumber: String,
        textMessage: String
    ): CloudApiResult {
        if (phoneNumberId.isBlank() || accessToken.isBlank()) {
            return CloudApiResult.Error(
                code = 400,
                message = "WhatsApp Cloud API credentials (Phone Number ID or Access Token) are not configured."
            )
        }

        val cleanPhone = WhatsAppIntentHelper.sanitizePhoneNumber(toPhoneNumber)
        val authHeader = if (accessToken.startsWith("Bearer ", ignoreCase = true)) accessToken else "Bearer $accessToken"

        val request = CloudApiMessageRequest(
            to = cleanPhone,
            text = CloudApiTextMessage(body = textMessage)
        )

        return try {
            val response = apiService.sendMessage(
                phoneNumberId = phoneNumberId.trim(),
                authorization = authHeader.trim(),
                request = request
            )

            if (response.isSuccessful) {
                val body = response.body()
                val messageId = body?.messages?.firstOrNull()?.id ?: "wamid.${System.currentTimeMillis()}"
                val waId = body?.contacts?.firstOrNull()?.waId ?: cleanPhone
                CloudApiResult.Success(messageId = messageId, recipientWaId = waId)
            } else {
                val errorBodyStr = response.errorBody()?.string().orEmpty()
                val errorParsed = try {
                    moshi.adapter(CloudApiErrorResponse::class.java).fromJson(errorBodyStr)?.error
                } catch (e: Exception) {
                    null
                }

                val code = errorParsed?.code ?: response.code()
                val isRateLimit = code == 80007 || code == 130429 || code == 429
                val errorMsg = errorParsed?.message ?: "HTTP ${response.code()}: ${response.message()}"

                CloudApiResult.Error(
                    code = code,
                    message = errorMsg,
                    isRateLimit = isRateLimit
                )
            }
        } catch (e: Exception) {
            CloudApiResult.Error(
                code = 500,
                message = e.localizedMessage ?: "Network connection error while connecting to WhatsApp Cloud API."
            )
        }
    }

    companion object {
        suspend fun testConnection(phoneNumberId: String, accessToken: String): Result<Boolean> {
            return try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build()

                val authHeader = if (accessToken.startsWith("Bearer ", ignoreCase = true)) accessToken else "Bearer $accessToken"
                val request = okhttp3.Request.Builder()
                    .url("https://graph.facebook.com/v21.0/${phoneNumberId.trim()}")
                    .header("Authorization", authHeader.trim())
                    .get()
                    .build()

                val response = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    client.newCall(request).execute()
                }

                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    val body = response.body?.string().orEmpty()
                    Result.failure(Exception("Meta API returned HTTP ${response.code}: $body"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
