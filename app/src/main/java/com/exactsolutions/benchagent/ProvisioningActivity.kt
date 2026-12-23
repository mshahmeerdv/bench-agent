package com.exactsolutions.benchagent

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.os.Build
import android.os.Bundle

/** Minimal Android 12+ provisioning callbacks for this fully managed bench agent. */
class ProvisioningActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        when (intent.action) {
            DevicePolicyManager.ACTION_GET_PROVISIONING_MODE -> {
                val fullDevice = DevicePolicyManager.PROVISIONING_MODE_FULLY_MANAGED_DEVICE
                val allowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    intent.getIntegerArrayListExtra(DevicePolicyManager.EXTRA_PROVISIONING_ALLOWED_PROVISIONING_MODES)
                } else null

                if (allowed != null && !allowed.contains(fullDevice)) {
                    setResult(RESULT_CANCELED)
                } else {
                    val result = Intent()
                        .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_MODE, fullDevice)
                        .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_EDUCATION_SCREENS, true)
                    setResult(RESULT_OK, result)
                }
            }

            DevicePolicyManager.ACTION_ADMIN_POLICY_COMPLIANCE -> {
                // This agent applies no enrollment-time restrictions; provisioning
                // is compliant once Android has completed Device Owner setup.
                setResult(RESULT_OK)
            }

            else -> setResult(RESULT_CANCELED)
        }
        finish()
    }
}
