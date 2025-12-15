package com.example.kmpwithktor

import io.ktor.client.HttpClient

data class Country(val name: String)

class ClientAPI(certificatePinning: CertificatePinning) {
    private val httpClient: HttpClient
    init {
        println("--- Will create httpClient")
        httpClient = createHttpClient(certificatePinning)
        println("--- Did create httpClient")
    }

    fun close() {
        println("--- Will close httpClient")
        httpClient.close()
        println("--- Did close httpClient")
    }

    //Pretend there is a call (it does not matter for our issue)
    suspend fun getCountries(): List<Country> {
        return listOf(Country(name = "Poland"), Country(name = "Russia"), Country(name = "Germany"))
    }
}