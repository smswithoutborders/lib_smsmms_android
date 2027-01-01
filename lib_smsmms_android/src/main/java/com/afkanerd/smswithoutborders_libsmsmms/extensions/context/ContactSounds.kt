package com.afkanerd.smswithoutborders_libsmsmms.extensions.context

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import com.afkanerd.lib_smsmms_android.R
import com.afkanerd.smswithoutborders_libsmsmms.activities.NotificationsInitializer
import java.util.UUID

// Use the aggregate contact, never a display name or a reusable thread ID.
// Keep numbers and lookup keys out of system channel IDs and preference keys.
internal fun contactSoundId(lookupKey: String?, normalizedAddress: String): String {
    val key = if (lookupKey.isNullOrBlank()) "sender:$normalizedAddress" else "contact:$lookupKey"
    return "messages." + UUID.nameUUIDFromBytes(key.toByteArray())
}

internal fun Context.contactSoundFor(address: String, lookupKey: String?) =
    ContactSound(this, address, lookupKey)

internal class ContactSound(private val context: Context, address: String, lookupKey: String?) {
    val savedContact = !lookupKey.isNullOrBlank()
    val id = contactSoundId(lookupKey, if (savedContact) address else context.makeE16PhoneNumber(address))
    private val preferences = context.getSharedPreferences("contact_sounds", Context.MODE_PRIVATE)
    private val setting get() = preferences.getString(id, null)
    val isCustom get() = setting != null

    fun reset() = preferences.edit { remove(id) }

    @RequiresApi(Build.VERSION_CODES.O)
    fun openChannelSettings(): Boolean {
        val manager = NotificationsInitializer.create(context)
        val incoming = manager.getNotificationChannel(context.getString(R.string.incoming_messages_channel_id))
        if (incoming == null || incoming.importance == NotificationManager.IMPORTANCE_NONE) {
            return false
        }

        // Android owns the sound once created. Reuse the same category after a reset
        // instead of creating a new one each time a user changes the tone.
        if (manager.getNotificationChannel(id) == null) {
            val label = context.getString(R.string.contact_sound_channel, id.takeLast(6))
            manager.createNotificationChannel(NotificationChannel(id, label, incoming.importance).apply {
                setSound(incoming.sound, incoming.audioAttributes)
                enableLights(incoming.shouldShowLights())
                lightColor = incoming.lightColor
                vibrationPattern = incoming.vibrationPattern
                enableVibration(incoming.shouldVibrate())
                setShowBadge(incoming.canShowBadge())
                lockscreenVisibility = incoming.lockscreenVisibility
            })
        }

        context.startActivity(Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            putExtra(Settings.EXTRA_CHANNEL_ID, id)
        })
        preferences.edit { putString(id, id) }
        return true
    }

    // Android 7 reads the tone directly from the notification. An empty value is
    // an explicit choice of Silence, distinct from using the system default.
    fun pickerIntent() = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
        val current = when (val value = setting) {
            null -> Settings.System.DEFAULT_NOTIFICATION_URI
            "" -> null
            else -> value.toUri()
        }
        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, current)
    }

    fun selectTone(tone: Uri?) {
        if (tone != null && RingtoneManager.isDefault(tone)) reset()
        else preferences.edit { putString(id, tone?.toString().orEmpty()) }
    }

    fun applyTo(builder: NotificationCompat.Builder, manager: NotificationManager) {
        val value = setting ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val incoming = manager.getNotificationChannel(context.getString(R.string.incoming_messages_channel_id))
            if (incoming != null && incoming.importance != NotificationManager.IMPORTANCE_NONE &&
                manager.getNotificationChannel(id) != null
            ) {
                builder.setChannelId(id)
            }
        } else {
            builder.setDefaults(Notification.DEFAULT_ALL and Notification.DEFAULT_SOUND.inv())
            builder.setSound(if (value.isEmpty()) null else value.toUri())
        }
    }
}
