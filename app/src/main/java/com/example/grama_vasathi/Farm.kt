package com.example.grama_vasathi

data class Farm(
    val name: String = "",
    val location: String = "",
    val activities: String = "",
    val price: String = "",
    val guests: String = "",
    val hygiene: String = "",
    val bathroom: String = "",
    val images: List<Int> = emptyList()
)