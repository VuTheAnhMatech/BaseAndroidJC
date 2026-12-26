package com.vutheanh.baseandroid.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApiEnvironmentTest {
    @Test fun acceptsSafeCustomHttpsUrl() {
        assertEquals("api.example.com", ApiEnvironment.Custom("https://api.example.com").validatedBaseUrl()?.host)
    }

    @Test fun rejectsCredentialsQueryAndFragment() {
        assertNull(ApiEnvironment.Custom("https://user:pass@api.example.com").validatedBaseUrl())
        assertNull(ApiEnvironment.Custom("https://api.example.com?token=secret").validatedBaseUrl())
        assertNull(ApiEnvironment.Custom("https://api.example.com#fragment").validatedBaseUrl())
    }

    @Test fun productionRequiresHttps() {
        assertNull(ApiEnvironment.Production.validatedBaseUrl())
    }
}
