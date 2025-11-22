package com.example.azan.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import com.example.azan.audio.AzanAudioServiceProvider
import com.example.azan.data.PrayerTime
import com.example.azan.data.PrayerTimeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Service to schedule and handle alarms for prayer times
 */
class AzanAlarmService(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val prayerTimeRepository = PrayerTimeRepository(context)
    private val TAG = "AzanAlarmService"
    
    /**
     * Check if the app has permission to schedule exact alarms
     */
    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true // Before Android 12, permission was granted by default
        }
    }
    
    /**
     * Schedule alarms for today's prayer times
     */
    fun scheduleTodayPrayerAlarms() {
        // Check for exact alarm permission first
        if (!canScheduleExactAlarms()) {
            Log.e(TAG, "Cannot schedule exact alarms - permission not granted")
            return
        }
        
        // Cancel any existing alarms before scheduling new ones
        cancelAllAlarms()
        
        Log.d(TAG, "Starting to schedule today's prayer alarms")
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val today = LocalDate.now()
                val prayerTime = prayerTimeRepository.getPrayerTimeForDate(kotlinx.datetime.LocalDate(
                    today.year, today.monthValue, today.dayOfMonth
                ))
                
                if (prayerTime != null) {
                    Log.d(TAG, "Retrieved prayer times for today: $prayerTime")
                    scheduleAlarmsForDate(today, prayerTime)
                } else {
                    Log.w(TAG, "No prayer times available for today")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error scheduling prayer alarms: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Schedule alarms for a specific date's prayer times
     */
    fun scheduleAlarmsForDate(date: LocalDate, prayerTime: PrayerTime) {
        // Check for exact alarm permission first
        if (!canScheduleExactAlarms()) {
            Log.e(TAG, "Cannot schedule exact alarms - permission not granted")
            return
        }
        
        Log.d(TAG, "Scheduling alarms for date: $date")
        
        val prayers = mapOf(
            "Fajr" to prayerTime.fajr,
            "Dhuhr" to prayerTime.dhuhr,
            "Asr" to prayerTime.asr,
            "Maghrib" to prayerTime.maghrib,
            "Isha" to prayerTime.isha
        )
        
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val currentDateTime = LocalDateTime.now()
        
        Log.d(TAG, "Current date/time: $currentDateTime, scheduling alarms for date: $date")
        
        prayers.forEach { (prayerName, timeString) ->
            try {
                val prayerTime = LocalTime.parse(timeString, formatter)
                val alarmDateTime = date.atTime(prayerTime)
                
                // Only schedule if the alarm time is in the future
                if (alarmDateTime.isAfter(currentDateTime)) {
                    val alarmTimeMillis = alarmDateTime
                        .atZone(ZoneId.systemDefault())
                        .toInstant().toEpochMilli()
                    
                    Log.d(TAG, "Setting alarm for $prayerName at $date $timeString (${alarmTimeMillis}ms)")
                    
                    val intent = Intent(context, AzanBroadcastReceiver::class.java).apply {
                        putExtra("PRAYER_NAME", prayerName)
                        action = "com.example.azan.AZAN_ALARM_$prayerName"
                    }
                    
                    val pendingIntent = PendingIntent.getBroadcast(
                        context,
                        prayerName.hashCode(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            // For Android 12+ (API 31+)
                            if (alarmManager.canScheduleExactAlarms()) {
                                alarmManager.setExactAndAllowWhileIdle(
                                    AlarmManager.RTC_WAKEUP,
                                    alarmTimeMillis,
                                    pendingIntent
                                )
                                Log.d(TAG, "Successfully scheduled exact alarm for $prayerName using setExactAndAllowWhileIdle")
                                Log.d(TAG, "Alarm time: ${java.util.Date(alarmTimeMillis)}, Current time: ${java.util.Date()}")
                            } else {
                                // Fallback to inexact alarm if permission not granted
                                alarmManager.setAndAllowWhileIdle(
                                    AlarmManager.RTC_WAKEUP,
                                    alarmTimeMillis,
                                    pendingIntent
                                )
                                Log.w(TAG, "Using inexact alarm for $prayerName as exact alarm permission not granted")
                                Log.d(TAG, "Alarm time: ${java.util.Date(alarmTimeMillis)}, Current time: ${java.util.Date()}")
                            }
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            // For Android 6-11 (API 23-30)
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                alarmTimeMillis,
                                pendingIntent
                            )
                            Log.d(TAG, "Successfully scheduled exact alarm for $prayerName using setExactAndAllowWhileIdle")
                            Log.d(TAG, "Alarm time: ${java.util.Date(alarmTimeMillis)}, Current time: ${java.util.Date()}")
                        } else {
                            // For Android 5 and below (API 22 and below)
                            alarmManager.setExact(
                                AlarmManager.RTC_WAKEUP,
                                alarmTimeMillis,
                                pendingIntent
                            )
                            Log.d(TAG, "Successfully scheduled exact alarm for $prayerName using setExact")
                            Log.d(TAG, "Alarm time: ${java.util.Date(alarmTimeMillis)}, Current time: ${java.util.Date()}")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to schedule alarm for $prayerName: ${e.message}")
                        e.printStackTrace()
                    }
                } else {
                    Log.d(TAG, "Skipping $prayerName for $date as time has already passed")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error scheduling alarm for $prayerName: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Schedule alarms for a specific prayer time
     */
    private fun scheduleAlarmsForPrayerTime(prayerTime: PrayerTime) {
        val prayers = mapOf(
            "Fajr" to prayerTime.fajr,
            "Dhuhr" to prayerTime.dhuhr,
            "Asr" to prayerTime.asr,
            "Maghrib" to prayerTime.maghrib,
            "Isha" to prayerTime.isha
        )
        
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val currentTime = LocalTime.now()
        
        Log.d(TAG, "Current time: $currentTime, scheduling alarms for remaining prayers")
        
        prayers.forEach { (prayerName, timeString) ->
            try {
                val prayerTime = LocalTime.parse(timeString, formatter)
                
                Log.d(TAG, "Checking $prayerName time: $timeString (${prayerTime})")
                
                // Only schedule alarms for prayers that haven't occurred yet today
                if (prayerTime.isAfter(currentTime)) {
                    val alarmTime = today.atTime(prayerTime)
                        .atZone(ZoneId.systemDefault())
                        .toInstant().toEpochMilli()
                    
                    Log.d(TAG, "Setting alarm for $prayerName at $timeString (${alarmTime}ms)")
                    
                    val intent = Intent(context, AzanBroadcastReceiver::class.java).apply {
                        putExtra("PRAYER_NAME", prayerName)
                        action = "com.example.azan.AZAN_ALARM_$prayerName"
                    }
                    
                    val pendingIntent = PendingIntent.getBroadcast(
                        context,
                        prayerName.hashCode(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            // For Android 12+ (API 31+)
                            if (alarmManager.canScheduleExactAlarms()) {
                                alarmManager.setExactAndAllowWhileIdle(
                                    AlarmManager.RTC_WAKEUP,
                                    alarmTime,
                                    pendingIntent
                                )
                                Log.d(TAG, "Successfully scheduled exact alarm for $prayerName using setExactAndAllowWhileIdle")
                                Log.d(TAG, "Alarm time: ${java.util.Date(alarmTime)}, Current time: ${java.util.Date()}")
                            } else {
                                // Fallback to inexact alarm if permission not granted
                                alarmManager.setAndAllowWhileIdle(
                                    AlarmManager.RTC_WAKEUP,
                                    alarmTime,
                                    pendingIntent
                                )
                                Log.w(TAG, "Using inexact alarm for $prayerName as exact alarm permission not granted")
                                Log.d(TAG, "Alarm time: ${java.util.Date(alarmTime)}, Current time: ${java.util.Date()}")
                            }
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            // For Android 6-11 (API 23-30)
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                alarmTime,
                                pendingIntent
                            )
                            Log.d(TAG, "Successfully scheduled exact alarm for $prayerName using setExactAndAllowWhileIdle")
                            Log.d(TAG, "Alarm time: ${java.util.Date(alarmTime)}, Current time: ${java.util.Date()}")
                        } else {
                            // For Android 5 and below (API 22 and below)
                            alarmManager.setExact(
                                AlarmManager.RTC_WAKEUP,
                                alarmTime,
                                pendingIntent
                            )
                            Log.d(TAG, "Successfully scheduled exact alarm for $prayerName using setExact")
                            Log.d(TAG, "Alarm time: ${java.util.Date(alarmTime)}, Current time: ${java.util.Date()}")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to schedule alarm for $prayerName: ${e.message}")
                        e.printStackTrace()
                    }
                } else {
                    Log.d(TAG, "Skipping $prayerName as time has already passed")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error scheduling alarm for $prayerName: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Cancel all scheduled prayer alarms
     */
    fun cancelAllAlarms() {
        val prayers = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
        
        prayers.forEach { prayerName ->
            val intent = Intent(context, AzanBroadcastReceiver::class.java).apply {
                action = "com.example.azan.AZAN_ALARM_$prayerName"
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                prayerName.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            
            Log.d(TAG, "Cancelled alarm for $prayerName")
        }
    }
}

/**
 * BroadcastReceiver to handle azan alarms
 */
class AzanBroadcastReceiver : BroadcastReceiver() {
    private val TAG = "AzanBroadcastReceiver"
    
    /**
     * Schedule alarms for the next day
     */
    private fun scheduleNextDayAlarms(context: Context) {
        Log.d(TAG, "Scheduling alarms for the next day")
        
        // Create an alarm service instance
        val alarmService = AzanAlarmService(context)
        
        // Schedule tomorrow's prayer alarms
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get tomorrow's date
                val tomorrow = LocalDate.now().plusDays(1)
                val tomorrowKotlinxDate = kotlinx.datetime.LocalDate(
                    tomorrow.year, tomorrow.monthValue, tomorrow.dayOfMonth
                )
                
                // Get prayer repository
                val prayerTimeRepository = PrayerTimeRepository(context)
                
                // Get prayer times for tomorrow
                val prayerTime = prayerTimeRepository.getPrayerTimeForDate(tomorrowKotlinxDate)
                
                if (prayerTime != null) {
                    Log.d(TAG, "Retrieved prayer times for tomorrow: $prayerTime")
                    
                    // Schedule alarms for tomorrow's prayers
                    alarmService.scheduleAlarmsForDate(tomorrow, prayerTime)
                    Log.d(TAG, "Successfully scheduled alarms for tomorrow")
                } else {
                    Log.w(TAG, "No prayer times available for tomorrow")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error scheduling next day's prayer alarms: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        // Acquire a wake lock to ensure device stays awake during processing
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "AzanApp:AzanBroadcastWakeLock"
        )
        wakeLock.acquire(60000) // 60 seconds max
        
        Log.d(TAG, "Wake lock acquired in broadcast receiver")
        
        // Variable to store prayer name
        var prayerName: String? = null
        
        try {
            // Extract prayer name from intent
            prayerName = intent.action?.replace("com.example.azan.AZAN_ALARM_", "") ?: 
                        intent.getStringExtra("PRAYER_NAME")
            
            if (prayerName == null) {
                Log.e(TAG, "Received alarm with null prayer name, action: ${intent.action}")
                return
            }
            
            Log.d(TAG, "Received alarm for $prayerName, action: ${intent.action}")
            
            // Ensure foreground service is running
            AzanForegroundService.startService(context)
            
            // Play the azan
            val azanService = AzanAudioServiceProvider.getInstance(context)
            
            // Check if azan is enabled for this prayer
            if (azanService.isAzanEnabledForPrayer(prayerName)) {
                Log.d(TAG, "Starting azan playback for $prayerName")
                azanService.playAzan(prayerName)
            } else {
                Log.d(TAG, "Azan is disabled for $prayerName, not playing")
            }
            
            // Always schedule alarms for the next day when the last prayer (Isha) is triggered
            val lastPrayerOfDay = "Isha"
            
            // If this is the last prayer of the day, schedule alarms for tomorrow
            if (prayerName == lastPrayerOfDay) {
                Log.d(TAG, "Last prayer of the day triggered, scheduling alarms for tomorrow")
                scheduleNextDayAlarms(context)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error playing azan: ${e.message}")
            e.printStackTrace()
        } finally {
            // Release the wake lock
            if (wakeLock.isHeld) {
                wakeLock.release()
                Log.d(TAG, "Wake lock released in broadcast receiver")
            }
        }
    }
}