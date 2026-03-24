package com.mjprime.shiftalarm.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val active: Boolean = false
)

@Entity(tableName = "schedule", primaryKeys = ["day"])
data class ScheduleEntity(
    val day: String,
    val profileId: Long
)

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true
)
