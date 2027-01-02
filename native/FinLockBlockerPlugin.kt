package com.finlock.app

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

/**
 * FinLockBlockerPlugin
 * Jembatan antara JavaScript (index.html) dan Android Native.
 */
@CapacitorPlugin(name = "FinLockBlocker")
class FinLockBlockerPlugin : Plugin() {

    @PluginMethod
    fun setLockdown(call: PluginCall) {
        val lockUntil = call.getLong("lockUntil", 0L) ?: 0L
        val appsArray = call.getArray("packages")
        val pkgSet = mutableSetOf<String>()

        if (appsArray != null) {
            for (i in 0 until appsArray.length()) {
                val p = appsArray.optString(i)
                if (!p.isNullOrBlank()) pkgSet.add(p)
            }
        }

        val prefs = context.getSharedPreferences("finlock_blocker", Context.MODE_PRIVATE)
        prefs.edit()
            .putLong("lock_until", lockUntil)
            .putStringSet("blocked_packages", pkgSet)
            .apply()

        val ret = JSObject()
        ret.put("ok", true)
        ret.put("lockUntil", lockUntil)
        ret.put("count", pkgSet.size)
        call.resolve(ret)
    }

    @PluginMethod
    fun clearLockdown(call: PluginCall) {
        val prefs = context.getSharedPreferences("finlock_blocker", Context.MODE_PRIVATE)
        prefs.edit().putLong("lock_until", 0L).apply()
        val ret = JSObject()
        ret.put("ok", true)
        call.resolve(ret)
    }

    @PluginMethod
    fun openAccessibilitySettings(call: PluginCall) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        call.resolve()
    }
}
