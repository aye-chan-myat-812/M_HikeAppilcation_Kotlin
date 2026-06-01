package com.example.m_hikeappilcation

import android.os.Parcelable
import kotlinx.parcelize.Parcelize


@Parcelize
data class ObservationClass(
    val id:Int,
    val observation:String,
    val observationType: String,
    val time:String,
    val comments:String,
    val hikeID: Int
):Parcelable
