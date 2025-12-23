package com.example.campusaplication

data class CampusLocation(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val phone: String,
    val workingHours: String,
    val websiteUrl: String,
    var isFavorite: Boolean
)