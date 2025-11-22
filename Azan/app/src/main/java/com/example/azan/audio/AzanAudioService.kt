package com.example.azan.audio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.azan.MainActivity
import com.example.azan.R

/**
 * Service to handle Azan audio playback
 */
class AzanAudioService(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private val TAG = "AzanAudioService"
    
    // Notification constants
    private val CHANNEL_ID = "azan_notification_channel"
    private val NOTIFICATION_ID = 1001
    
    // Audio focus variables
    private val audioManager: AudioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var audioFocusRequest: AudioFocusRequest? = null
    private var hasAudioFocus = false
    
    // StateFlow to track enabled/disabled state for each prayer
    private val _prayerAzanEnabledState = MutableStateFlow(
        mapOf(
            "Fajr" to true,
            "Dhuhr" to true,
            "Asr" to true,
            "Maghrib" to true,
            "Isha" to true
        )
    )
    val prayerAzanEnabledState: StateFlow<Map<String, Boolean>> = _prayerAzanEnabledState.asStateFlow()
    
    /**
     * Toggle azan enabled/disabled for a specific prayer
     */
    fun toggleAzanForPrayer(prayerName: String) {
        val currentState = _prayerAzanEnabledState.value
        val newState = currentState.toMutableMap()
        
        // Toggle the state for the specified prayer
        if (newState.containsKey(prayerName)) {
            newState[prayerName] = !newState[prayerName]!!
            _prayerAzanEnabledState.value = newState
            
            Log.d(TAG, "Azan for $prayerName is now ${if (newState[prayerName] == true) "enabled" else "disabled"}")
        }
    }
    
    /**
     * Check if azan is enabled for a specific prayer
     */
    fun isAzanEnabledForPrayer(prayerName: String): Boolean {
        return _prayerAzanEnabledState.value[prayerName] ?: false
    }
    
    /**
     * Create notification channel for Android O and above
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Azan Notifications"
            val descriptionText = "Notifications for prayer times"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                setSound(null, null) // No sound from channel as we play azan separately
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            
            Log.d(TAG, "Notification channel created")
        }
    }
    
    /**
     * Show notification for azan
     */
    private fun showAzanNotification(prayerName: String) {
        // Create notification channel if needed
        createNotificationChannel()
        
        // Create an intent to open the app when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build the notification
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("$prayerName Prayer Time")
            .setContentText("It's time for $prayerName prayer")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
        
        // Show the notification
        try {
            with(NotificationManagerCompat.from(context)) {
                notify(NOTIFICATION_ID, builder.build())
                Log.d(TAG, "Notification shown for $prayerName")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission denied for showing notification: ${e.message}")
        }
    }
    
    /**
     * Request audio focus
     */
    private fun requestAudioFocus(): Boolean {
        Log.d(TAG, "Requesting audio focus")
        
        // Release any previous audio focus
        abandonAudioFocus()
        
        // For Android O and above, use AudioFocusRequest
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
                
            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(audioAttributes)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener { focusChange ->
                    when (focusChange) {
                        AudioManager.AUDIOFOCUS_LOSS,
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                            Log.d(TAG, "Audio focus lost, stopping playback")
                            releaseMediaPlayer()
                        }
                    }
                }
                .build()
                
            val result = audioManager.requestAudioFocus(audioFocusRequest!!)
            hasAudioFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            
            Log.d(TAG, "Audio focus request result: $hasAudioFocus")
            return hasAudioFocus
        } else {
            // For older Android versions
            val result = audioManager.requestAudioFocus(
                { focusChange ->
                    if (focusChange <= 0) {
                        Log.d(TAG, "Audio focus lost, stopping playback")
                        releaseMediaPlayer()
                    }
                },
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            )
            
            hasAudioFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            Log.d(TAG, "Audio focus request result: $hasAudioFocus")
            return hasAudioFocus
        }
    }
    
    /**
     * Abandon audio focus
     */
    private fun abandonAudioFocus() {
        if (hasAudioFocus) {
            Log.d(TAG, "Abandoning audio focus")
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let {
                    audioManager.abandonAudioFocusRequest(it)
                }
            } else {
                audioManager.abandonAudioFocus(null)
            }
            
            hasAudioFocus = false
        }
    }
    
    /**
     * Play azan for a specific prayer
     */
    fun playAzan(prayerName: String) {
        // Check if azan is enabled for this prayer
        if (!isAzanEnabledForPrayer(prayerName)) {
            Log.d(TAG, "Azan for $prayerName is disabled, not playing")
            return
        }
        
        // Show notification for the prayer time
        showAzanNotification(prayerName)
        
        // Request audio focus before playing
        if (!requestAudioFocus()) {
            Log.e(TAG, "Could not get audio focus, cannot play azan")
            return
        }
        
        try {
            // Release any existing MediaPlayer
            releaseMediaPlayer()
            
            // Create a new MediaPlayer
            mediaPlayer = MediaPlayer()
            
            // Set the audio resource based on prayer name
            val resourceId = if (prayerName == "Fajr") {
                R.raw.fajr_azan  // Fajr has a different azan
            } else {
                R.raw.regular_azan  // All other prayers use the same azan
            }
            
            Log.d(TAG, "Setting up MediaPlayer with resource ID: $resourceId")
            
            // Set up the MediaPlayer with proper audio attributes
            mediaPlayer?.apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    val audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                    setAudioAttributes(audioAttributes)
                } else {
                    setAudioStreamType(AudioManager.STREAM_MUSIC)
                }
                
                // Set maximum volume
                audioManager.setStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
                    0
                )
                
                // Set the data source and prepare
                setDataSource(context.resources.openRawResourceFd(resourceId))
                prepare()
                start()
                
                // Release resources when playback completes
                setOnCompletionListener {
                    Log.d(TAG, "Azan playback completed for $prayerName")
                    releaseMediaPlayer()
                    abandonAudioFocus()
                }
                
                // Set error listener
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error: what=$what, extra=$extra")
                    releaseMediaPlayer()
                    abandonAudioFocus()
                    true
                }
            }
            
            Log.d(TAG, "Playing azan for $prayerName")
        } catch (e: Exception) {
            Log.e(TAG, "Error playing azan: ${e.message}")
            e.printStackTrace()
            releaseMediaPlayer()
            abandonAudioFocus()
        }
    }
    
    /**
     * Stop azan playback
     */
    fun stopAzan() {
        releaseMediaPlayer()
    }
    
    /**
     * Release MediaPlayer resources
     */
    private fun releaseMediaPlayer() {
        Log.d(TAG, "Releasing MediaPlayer resources")
        try {
            mediaPlayer?.apply {
                if (isPlaying) {
                    Log.d(TAG, "Stopping currently playing MediaPlayer")
                    stop()
                }
                release()
                Log.d(TAG, "MediaPlayer released successfully")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing MediaPlayer: ${e.message}")
            e.printStackTrace()
        } finally {
            mediaPlayer = null
        }
    }
}