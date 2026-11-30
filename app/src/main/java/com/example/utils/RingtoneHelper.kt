package com.example.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings

data class AlarmSoundOption(
    val title: String,
    val uriString: String?
)

object RingtoneHelper {

    fun getAvailableAlarmSounds(context: Context): List<AlarmSoundOption> {
        val options = mutableListOf(
            AlarmSoundOption("Default Alarm", null)
        )
        try {
            val manager = RingtoneManager(context).apply {
                setType(RingtoneManager.TYPE_ALARM)
            }
            val cursor = manager.cursor
            cursor?.use { c ->
                while (c.moveToNext()) {
                    val title = c.getString(RingtoneManager.TITLE_COLUMN_INDEX) ?: "Alarm Tone"
                    val uri = manager.getRingtoneUri(c.position)?.toString()
                    if (uri != null) {
                        options.add(AlarmSoundOption(title = title, uriString = uri))
                    }
                }
            }
        } catch (_: Exception) {
            // Ignore ringtone query failures on restricted devices/emulators
        }

        if (options.size == 1) {
            // Add standard system fallbacks if device alarm list is empty
            options.add(
                AlarmSoundOption(
                    title = "System Notification",
                    uriString = Settings.System.DEFAULT_NOTIFICATION_URI?.toString()
                )
            )
            options.add(
                AlarmSoundOption(
                    title = "System Ringtone",
                    uriString = Settings.System.DEFAULT_RINGTONE_URI?.toString()
                )
            )
        }
        return options.distinctBy { it.title to it.uriString }
    }

    fun resolveAlarmUri(uriString: String?): Uri {
        return uriString?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: Settings.System.DEFAULT_RINGTONE_URI
    }

    fun createLoopingAlarmPlayer(context: Context, uriString: String?): MediaPlayer? {
        val candidateUris = listOfNotNull(
            uriString?.let { Uri.parse(it) },
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        )

        for (uri in candidateUris) {
            try {
                return MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(context, uri)
                    isLooping = true
                    prepare()
                    start()
                }
            } catch (_: Exception) {
                // Try next fallback URI
            }
        }
        return null
    }
}
