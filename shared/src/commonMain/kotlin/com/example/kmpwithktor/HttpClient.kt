package com.example.kmpwithktor

import io.ktor.client.HttpClient

interface CertificatePinning {
    fun isHostKnown(host: String): Boolean
}

expect fun createHttpClient(certificatePinning: CertificatePinning): HttpClient
