package com.example.ime

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.KeyboardSettingsRepository

/**
 * Ensures SmartKey settings and Direct Boot storage stay warm after device reboot
 * or power-off/power-on cycles.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_LOCKED_BOOT_COMPLETED || action == Intent.ACTION_BOOT_COMPLETED) {
            runCatching {
                KeyboardSettingsRepository.getInstance(context)
            }
        }
    }
}
