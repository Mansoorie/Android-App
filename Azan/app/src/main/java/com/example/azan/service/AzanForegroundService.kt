package com.example.azan.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.azan.MainActivity
import com.example.azan.R

/**
 * Foreground service to ensure Azan alarms can trigger reliably
 * even when the app is in the background or closed
 */
class AzanForegroundService : Service() {
    private val TAG = "AzanForegroundService"
    private val NOTIFICATION_ID = 1002
    private val CHANNEL_ID = "azan_foreground_service_channel"
    
    private var wakeLock: PowerManager.WakeLock? = null
    private var isServiceRunning = false
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate")
        
        // Create notification channel for the foreground service
        createNotificationChannel()
        
        // Acquire wake lock to keep CPU running
        acquireWakeLock()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand")
        
        if (isServiceRunning) {
            Log.d(TAG, "Service already running")
            return START_STICKY
        }
        
        // Start as a foreground service with notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, createNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, createNotification())
        }
        isServiceRunning = true
        
        // Schedule today's prayer alarms
        val azanAlarmService = AzanAlarmService(this)
        azanAlarmService.scheduleTodayPrayerAlarms()
        
        // Return sticky so service restarts if killed
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy")
        
        // Release wake lock
        releaseWakeLock()
        
        isServiceRunning = false
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null // Not used for this service
    }
    
    /**
     * Create notification channel for Android O and above
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Azan Service"
            val descriptionText = "Keeps Azan alarms running reliably"
            val importance = NotificationManager.IMPORTANCE_LOW // Low importance to minimize disturbance
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            
            Log.d(TAG, "Notification channel created for foreground service")
        }
    }
    
    /**
     * Create notification for foreground service
     */
    private fun createNotification(): Notification {
        // Create an intent to open the app when notification is tapped
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build the notification
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Azan Service Running")
            .setContentText("Ensuring prayer time alarms work reliably")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }
    
    /**
     * Acquire wake lock to keep CPU running
     */
    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "AzanApp:AzanServiceWakeLock"
        )
        
        wakeLock?.let {
            if (!it.isHeld) {
                it.acquire()
                Log.d(TAG, "Wake lock acquired")
            }
        }
    }
    
    /**
     * Release wake lock
     */
    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
                Log.d(TAG, "Wake lock released")
            }
        }
        wakeLock = null
    }
    
    companion object {
        /**
         * Start the foreground service
         */
        fun startService(context: Context) {
            val intent = Intent(context, AzanForegroundService::class.java)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            
            Log.d("AzanForegroundService", "Service start requested")
        }
        
        /**
         * Stop the foreground service
         */
        fun stopService(context: Context) {
            val intent = Intent(context, AzanForegroundService::class.java)
            context.stopService(intent)
            
            Log.d("AzanForegroundService", "Service stop requested")
        }
    }
}