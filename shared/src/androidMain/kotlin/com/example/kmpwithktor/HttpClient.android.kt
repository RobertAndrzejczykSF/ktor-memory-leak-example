package com.example.kmpwithktor

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

actual fun createHttpClient(certificatePinning: CertificatePinning): HttpClient {
    return HttpClient(OkHttp) {
    }
}