package com.finlock.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * FinLockAccessibilityService
 * Memantau aplikasi yang sedang dibuka di layar HP.
 * Jika lockdown aktif dan user membuka aplikasi yang masuk daftar blokir,
 * layanan ini akan otomatis melempar layar kembali ke FinLock.
 */
class FinLockAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkgName = event.packageName?.toString() ?: return

        // Abaikan FinLock sendiri & sistem dasar
        if (pkgName == packageName || pkgName.startsWith("com.android.systemui")) return

        val prefs = getSharedPreferences("finlock_blocker", Context.MODE_PRIVATE)
        val lockUntil = prefs.getLong("lock_until", 0L)
        val now = System.currentTimeMillis()

        // Jika masa lockdown sudah habis, jangan blokir
        if (lockUntil <= now) return

        val blockedSet = prefs.getStringSet("blocked_packages", emptySet()) ?: emptySet()
        if (blockedSet.contains(pkgName)) {
            // Kembalikan pengguna ke aplikasi FinLock
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("finlock_blocked_pkg", pkgName)
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {
        // Tidak ada aksi khusus saat layanan diinterupsi
    }
}
