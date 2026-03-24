package com.mjprime.shiftalarm.domain

enum class WeekDay { MON, TUE, WED, THU, FRI, SAT, SUN }

data class Profile(
    val id: Long = 0,
    val name: String,
    val active: Boolean = false
)
