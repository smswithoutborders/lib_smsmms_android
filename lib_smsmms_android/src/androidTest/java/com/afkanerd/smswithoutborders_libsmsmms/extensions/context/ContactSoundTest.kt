package com.afkanerd.smswithoutborders_libsmsmms.extensions.context

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afkanerd.lib_smsmms_android.R
import com.afkanerd.smswithoutborders_libsmsmms.activities.NotificationsInitializer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContactSoundTest {
    private var launched: Intent? = null
    private val context = object : ContextWrapper(InstrumentationRegistry.getInstrumentation().targetContext) {
        override fun startActivity(intent: Intent) { launched = intent }
    }
    private val manager: NotificationManager = NotificationsInitializer.create(context)
    private val incoming = context.getString(R.string.incoming_messages_channel_id)
    private val first = context.contactSoundFor("+12025550101", "sound-test-1")
    private val second = context.contactSoundFor("+12025550102", "sound-test-2")

    private fun notification(sound: ContactSound): Notification {
        val builder = NotificationCompat.Builder(context, incoming).setDefaults(Notification.DEFAULT_ALL)
        sound.applyTo(builder, manager)
        return builder.build()
    }

    @After
    fun cleanUp() {
        for (sound in listOf(first, second)) {
            sound.reset()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                manager.deleteNotificationChannel(sound.id)
            }
        }
    }

    @Test
    fun twoContactsAndReset() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assertEquals(incoming, notification(first).channelId)
            assertNull(manager.getNotificationChannel(first.id))
            assertTrue(first.openChannelSettings())
            assertEquals(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS, launched?.action)
            assertEquals(context.packageName, launched?.getStringExtra(Settings.EXTRA_APP_PACKAGE))
            assertEquals(first.id, launched?.getStringExtra(Settings.EXTRA_CHANNEL_ID))
            assertEquals(first.id, notification(first).channelId)
            assertEquals(incoming, notification(second).channelId)
            assertTrue(second.openChannelSettings())
            first.reset()
            assertEquals(incoming, notification(first).channelId)
            assertEquals(second.id, notification(second).channelId)
            manager.deleteNotificationChannel(second.id)
            assertEquals(incoming, notification(second).channelId)
        } else {
            val tone = Uri.parse("content://media/internal/audio/media/42")
            first.selectTone(tone)
            second.selectTone(null)
            assertEquals(tone, notification(first).sound)
            assertEquals(0, notification(first).defaults and Notification.DEFAULT_SOUND)
            assertNull(notification(second).sound)
            assertEquals(0, notification(second).defaults and Notification.DEFAULT_SOUND)
            first.selectTone(Settings.System.DEFAULT_NOTIFICATION_URI)
            assertFalse(first.isCustom)
            assertTrue(notification(first).defaults and Notification.DEFAULT_SOUND != 0)
            assertTrue(second.isCustom)
        }
    }
}
