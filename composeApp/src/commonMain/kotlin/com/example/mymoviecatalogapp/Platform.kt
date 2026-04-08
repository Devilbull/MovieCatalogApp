package com.example.mymoviecatalogapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform