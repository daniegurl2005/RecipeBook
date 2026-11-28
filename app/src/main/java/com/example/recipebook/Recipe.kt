package com.example.recipebook


enum class Flavor {
    SWEET,
    SAVORY
}

data class Recipe(
    val title: String,
    val description: String,
    val flavor: Flavor
)