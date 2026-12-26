package com.vutheanh.baseandroid.core.network

import java.net.URI

sealed class ApiEnvironment(open val baseUrl: String) {
    data object Dev : ApiEnvironment("")
    data object Staging : ApiEnvironment("")
    data object Production : ApiEnvironment("")
    data class Custom(override val baseUrl: String) : ApiEnvironment(baseUrl)

    fun validatedBaseUrl(): URI? {
        val uri = runCatching { URI(baseUrl) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (uri.host.isNullOrBlank() || scheme !in setOf("http", "https")) return null
        if (uri.userInfo != null || uri.query != null || uri.fragment != null) return null
        if ((this is Production || this is Staging) && scheme != "https") return null
        return uri
    }
}
