package com.vutheanh.baseandroid.core.network

import java.net.URI
import okhttp3.HttpUrl.Companion.toHttpUrl

sealed class ApiEnvironment(open val baseUrl: String) {
    data class Dev(override val baseUrl: String) : ApiEnvironment(baseUrl)
    data class Staging(override val baseUrl: String) : ApiEnvironment(baseUrl)
    data class Production(override val baseUrl: String) : ApiEnvironment(baseUrl)
    data class Custom(override val baseUrl: String) : ApiEnvironment(baseUrl)

    fun validatedBaseUrl(): URI? {
        val uri = runCatching { URI(baseUrl) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (uri.host.isNullOrBlank() || scheme !in setOf("http", "https")) return null
        if (uri.userInfo != null || uri.query != null || uri.fragment != null) return null
        if ((this is Production || this is Staging) && scheme != "https") return null
        // Retrofit rejects base URLs whose path does not end in "/".
        return if (uri.rawPath.orEmpty().endsWith("/")) uri else URI("$uri/")
    }

    internal fun requireBaseUrl() = validatedBaseUrl()?.toString()?.toHttpUrl()
        ?: error("API_BASE_URL must be an absolute URL without credentials, query or fragment, and HTTPS outside dev")

    companion object {
        /** Maps the `API_ENVIRONMENT` build config field of each product flavor. */
        fun from(name: String, baseUrl: String): ApiEnvironment = when (name) {
            "dev" -> Dev(baseUrl)
            "staging" -> Staging(baseUrl)
            "production" -> Production(baseUrl)
            else -> Custom(baseUrl)
        }
    }
}
