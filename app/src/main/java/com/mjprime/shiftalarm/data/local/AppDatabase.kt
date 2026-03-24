package com.mjprime.shiftalarm.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ProfileEntity::class, ScheduleEntity::class, AlarmEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun alarmDao(): AlarmDao
}
