package com.exactsolutions.benchagent

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log

/**
 * The whole point of this app. Android calls [onProfileProvisioningComplete] once the
 * QR provisioning flow has made this app the Device Owner — at that moment we hold the
 * one privilege that can flip USB debugging on without a human in Settings.
 */
class AgentAdminReceiver : DeviceAdminReceiver() {

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        val admin = ComponentName(context, AgentAdminReceiver::class.java)

        // Developer options visible in Settings (developer mode).
        dpm.setGlobalSetting(admin, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, "1")

        // USB debugging. THE line this project exists for.
        dpm.setGlobalSetting(admin, Settings.Global.ADB_ENABLED, "1")

        // Stay awake while plugged in (1|2|4 = AC | USB | wireless) so phones do not
        // sleep on the bench mid-batch.
        dpm.setGlobalSetting(admin, Settings.Global.STAY_ON_WHILE_PLUGGED_IN, "7")

        Log.i(TAG, "Provisioning complete: adb_enabled requested")
    }

    companion object {
        private const val TAG = "BenchAgent"
    }
}
