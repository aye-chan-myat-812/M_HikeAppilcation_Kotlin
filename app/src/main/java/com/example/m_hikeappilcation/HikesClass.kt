package com.example.m_hikeappilcation

data class HikesClass(
    val id:Int,
    val name: String,

    val latitude :String,
    val longtitude: String,
    val address:String,
    val city:String,
    val country:String,
    val dateOfHike: String,
    val startTime:String,
    val estimatedDuration:String,
    val parkingAvailability:String,
    val length:Int,
    val lvlOfDifficulty:String,
    val desc:String,
)
