package com.example.azan.audio

import android.content.Context

/**
 * Singleton provider for AzanAudioService
 */
object AzanAudioServiceProvider {
    private var instance: AzanAudioService? = null
    
    /**
     * Get the AzanAudioService instance
     */
    fun getInstance(context: Context): AzanAudioService {
        return instance ?: synchronized(this) {
            instance ?: AzanAudioService(context.applicationContext).also { instance = it }
        }
    }
}