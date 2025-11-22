package com.example.azan.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.azan.service.AzanForegroundService

/**
 * BroadcastReceiver that listens for device boot completion events
 * and starts the AzanForegroundService to ensure alarms are scheduled
 * after device restart.
 */
class AzanBootReceiver : BroadcastReceiver() {
    private val TAG = "AzanBootReceiver"
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "Device boot completed, starting AzanForegroundService")
            
            // Start the foreground service which will schedule today's alarms
            try {
                AzanForegroundService.startService(context)
                Log.d(TAG, "Successfully started AzanForegroundService after boot")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start AzanForegroundService after boot: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}