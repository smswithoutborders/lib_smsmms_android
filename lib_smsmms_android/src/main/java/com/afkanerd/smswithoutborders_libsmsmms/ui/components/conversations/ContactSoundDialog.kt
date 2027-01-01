package com.afkanerd.smswithoutborders_libsmsmms.ui.components.conversations

import android.app.Activity
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.IntentCompat
import com.afkanerd.lib_smsmms_android.R
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.ContactSound
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.contactSoundFor
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.lookupMessageContact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun ContactSoundDialog(address: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val target by produceState<ContactSound?>(null, context, address) {
        value = withContext(Dispatchers.IO) {
            val key = context.lookupMessageContact(address)?.lookupKey
            context.contactSoundFor(address, key)
        }
    }
    val sound = target ?: return
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val data = it.data
        val key = RingtoneManager.EXTRA_RINGTONE_PICKED_URI
        if (it.resultCode == Activity.RESULT_OK && data?.hasExtra(key) == true) {
            sound.selectTone(IntentCompat.getParcelableExtra(data, key, Uri::class.java))
        }
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.contact_notification_sound)) },
        text = {
            val description = stringResource(
                if (sound.savedContact) R.string.contact_sound_settings else R.string.sender_sound_settings
            )
            val hint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                "\n\n" + stringResource(R.string.contact_sound_hint)
            } else ""
            Text(description + hint)
        },
        confirmButton = {
            TextButton(onClick = {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        if (!sound.openChannelSettings()) {
                            Toast.makeText(context, R.string.contact_sound_disabled, Toast.LENGTH_LONG).show()
                        }
                        onDismiss()
                    } else {
                        picker.launch(sound.pickerIntent())
                    }
                } catch (e: RuntimeException) {
                    // Not every OEM provides a notification settings activity or a tone picker.
                    Toast.makeText(context, R.string.contact_sound_unavailable, Toast.LENGTH_LONG).show()
                    onDismiss()
                }
            }) { Text(stringResource(R.string.contact_sound_choose)) }
        },
        dismissButton = {
            if (sound.isCustom) {
                TextButton(onClick = {
                    sound.reset()
                    onDismiss()
                }) { Text(stringResource(R.string.contact_sound_default)) }
            }
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
