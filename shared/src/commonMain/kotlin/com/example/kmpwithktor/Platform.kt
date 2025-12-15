package com.example.kmpwithktor

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform