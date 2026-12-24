package com.exactsolutions.benchagent

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Receives a one-device factory-reset request from the authorized adb shell.
 * The receiver is protected by the platform DUMP permission. A factory reset is
 * permitted when the agent is either Device Owner (QR-provisioned) or an active
 * Device Admin (set silently over adb with `dpm set-active-admin`); an active
 * admin with the wipe-data policy is sufficient for the reset itself. The
 * controller verifies the hardware serial over this same selected adb transport
 * before sending either command.
 */
class WipeCommandReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_CHECK && intent.action != ACTION_WIPE) return

        val requestId = intent.getStringExtra(EXTRA_REQUEST_ID).orEmpty()
        val expectedSerial = intent.getStringExtra(EXTRA_HARDWARE_SERIAL).orEmpty()
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        val admin = ComponentName(context, AgentAdminReceiver::class.java)

        fun reject(reason: String) {
            Log.e(TAG, "Wipe rejected ($requestId): $reason")
            setResultCode(Activity.RESULT_CANCELED)
            setResultData("WIPE_REJECTED:$reason")
        }

        if (intent.action == ACTION_WIPE && requestId.isBlank()) return reject("missing_request_id")
        if (expectedSerial.isBlank()) return reject("missing_hardware_serial")

        val isOwner = dpm.isDeviceOwnerApp(context.packageName)
        val isActiveAdmin = dpm.isAdminActive(admin)
        if (!isOwner && !isActiveAdmin) return reject("agent_not_admin")

        if (intent.action == ACTION_CHECK) {
            setResultCode(Activity.RESULT_OK)
            // Report the role so the controller can distinguish, but either is
            // sufficient for a factory reset.
            setResultData(if (isOwner) "DEVICE_OWNER_READY" else "DEVICE_ADMIN_READY")
            return
        }

        // Set the ordered-broadcast response before requesting reset: the OS may
        // begin rebooting before the shell receives the final result.
        setResultCode(Activity.RESULT_OK)
        setResultData("WIPE_ACCEPTED:$requestId")
        try {
            // wipeDevice() is Device-Owner/Profile-Owner only; a plain active
            // admin must use wipeData(). Both perform a full factory reset.
            if (isOwner && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                dpm.wipeDevice(DevicePolicyManager.WIPE_EXTERNAL_STORAGE)
            } else {
                dpm.wipeData(DevicePolicyManager.WIPE_EXTERNAL_STORAGE)
            }
            Log.i(TAG, "Factory reset requested ($requestId, owner=$isOwner)")
        } catch (e: RuntimeException) {
            reject(e.javaClass.simpleName)
        }
    }

    companion object {
        const val ACTION_CHECK = "com.exactsolutions.benchagent.action.CHECK_DEVICE"
        const val ACTION_WIPE = "com.exactsolutions.benchagent.action.WIPE_DEVICE"
        const val EXTRA_REQUEST_ID = "request_id"
        const val EXTRA_HARDWARE_SERIAL = "hardware_serial"
        private const val TAG = "BenchAgent"
    }
}
