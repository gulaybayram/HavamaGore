package com.example.myfirstapplication.data.model

data class Destination(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val tagline: String,
    val isSki: Boolean = false   // kayak merkezi: "Kar" modunda her zaman sorgulanır
)