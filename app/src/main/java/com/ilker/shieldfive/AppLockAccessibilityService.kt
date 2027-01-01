package com.ilker.shieldfive

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class AppLockAccessibilityService : AccessibilityService() {
    private var lastLockedPackage: String? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        if (packageName == this.packageName) return

        val lockedApps = getSharedPreferences("shieldfive", MODE_PRIVATE)
            .getStringSet("locked_apps", emptySet())
            .orEmpty()

        if (packageName !in lockedApps) {
            lastLockedPackage = null
            return
        }
        if (lastLockedPackage == packageName) return

        lastLockedPackage = packageName
        startActivity(
            Intent(this, AppLockActivity::class.java)
                .putExtra(AppLockActivity.EXTRA_PACKAGE_NAME, packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        )
    }

    override fun onInterrupt() = Unit
}
