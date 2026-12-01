package com.hermex.v3.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hermex.core.network.DebugLog

/**
 * v0.8.4: re-arm the push rail without user action.
 *
 * Before this, NtfySubscriptionService started only from MainActivity.onCreate
 * and the Settings screen — so a reboot (or any system-level kill of the whole
 * process) meant zero notifications until the user happened to open Hermex.
 *
 * BOOT_COMPLETED is one of the broadcast exemptions that permits
 * startForegroundService from the background, so the rail comes back on its own.
 * No gate on ntfy_enabled here: the service's own boot() reads the persisted
 * setting and stops itself when the user turned the rail off — keeping the
 * authority in one place (same rule MainActivity follows).
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> {
                DebugLog.log("NTFY", "Boot", "(${intent.action}) re-arming push rail")
                runCatching { NtfySubscriptionService.start(context) }
                    .onFailure { DebugLog.log("NTFY", "Boot", "start failed: ${it.message}") }
            }
        }
    }
}
