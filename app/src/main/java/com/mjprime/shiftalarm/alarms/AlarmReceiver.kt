package com.mjprime.shiftalarm.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Toast.makeText(context, "Shift alarm fired", Toast.LENGTH_LONG).show()
    }
}
