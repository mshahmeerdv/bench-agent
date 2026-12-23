package com.exactsolutions.benchagent

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Technician-facing status screen. Answers, at a glance:
 *  - is this app Device Owner?
 *  - did the adb / developer-mode settings actually flip?
 *  - the phone's serial (ro.serialno, same value the controller reads)
 *  - buttons: retry the flips, remove this app as owner.
 *
 * Programmatic UI on purpose — no layout files, zero dependencies.
 */
class MainActivity : android.app.Activity() {

    private val dpm by lazy { getSystemService(DevicePolicyManager::class.java) }
    private val admin by lazy { ComponentName(this, AgentAdminReceiver::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        fun line(s: String) = root.addView(TextView(this).apply { text = s; textSize = 16f; setPadding(0, pad / 2, 0, pad / 2) })

        fun status(): String {
            val sb = StringBuilder()
            sb.append("Device Owner: ").append(if (dpm.isDeviceOwnerApp(packageName)) "YES" else "no").append('\n')
            sb.append("USB debugging (adb_enabled): ")
                .append(Settings.Global.getInt(contentResolver, Settings.Global.ADB_ENABLED, -1)).append('\n')
            sb.append("Developer options (development_settings_enabled): ")
                .append(Settings.Global.getInt(contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, -1)).append('\n')
            sb.append("Stay-on-while-plugged: ")
                .append(Settings.Global.getInt(contentResolver, Settings.Global.STAY_ON_WHILE_PLUGGED_IN, -1)).append('\n')
            sb.append("Serial: checked by controller over USB")
            return sb.toString()
        }

        val statusView = TextView(this).apply { textSize = 16f }
        fun refresh() { statusView.text = status() }
        refresh()
        root.addView(statusView)

        fun button(label: String, onClick: () -> Unit) =
            root.addView(Button(this).apply { text = label; setOnClickListener { onClick() } })

        button("Retry enable adb + developer mode") {
            if (dpm.isDeviceOwnerApp(packageName)) {
                dpm.setGlobalSetting(admin, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, "1")
                dpm.setGlobalSetting(admin, Settings.Global.ADB_ENABLED, "1")
                dpm.setGlobalSetting(admin, Settings.Global.STAY_ON_WHILE_PLUGGED_IN, "7")
            } else {
                Toast.makeText(this, "Not Device Owner — retry has no effect", Toast.LENGTH_LONG).show()
            }
            refresh()
        }

        button("Remove this app as Device Owner") {
            runCatching { dpm.clearDeviceOwnerApp(packageName) }
                .onSuccess { Toast.makeText(this, "Removed — factory reset to re-provision", Toast.LENGTH_LONG).show() }
                .onFailure { Toast.makeText(this, "Failed: ${it.message}", Toast.LENGTH_LONG).show() }
            refresh()
        }

        setContentView(ScrollView(this).apply { addView(root) })
    }

}
