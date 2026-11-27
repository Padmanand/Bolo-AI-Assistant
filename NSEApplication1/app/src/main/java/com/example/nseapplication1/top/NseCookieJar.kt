package com.example.nseapplication1.top

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class NseCookieJar : CookieJar {

    private val cookieStore =
        mutableMapOf<String, MutableList<Cookie>>()

    override fun saveFromResponse(
        url: HttpUrl,
        cookies: List<Cookie>
    ) {
        cookieStore.getOrPut(url.host) {
            mutableListOf()
        }.apply {
            for (cookie in cookies) {
                removeAll { it.name == cookie.name }
                add(cookie)
            }
        }
    }

    override fun loadForRequest(
        url: HttpUrl
    ): List<Cookie> {
        return cookieStore[url.host]
            ?.filter { it.matches(url) }
            ?: emptyList()
    }
}
