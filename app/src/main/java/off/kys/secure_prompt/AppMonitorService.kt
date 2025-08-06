package off.kys.secure_prompt

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat

class AppMonitorService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var usageStatsManager: UsageStatsManager

    override fun onCreate() {
        super.onCreate()
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        startForeground(1, createNotification())
        startMonitoring()
    }

    private fun createNotification(): Notification {
        val channelId = "AppLockService"
        val channelName = "App Lock Monitoring"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val chan =
                NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(chan)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("App Locker Running")
            .setSmallIcon(R.drawable.shield_lock_24px)
            .build()
    }

    private fun startMonitoring() {
        handler.post(object : Runnable {
            override fun run() {
                val currentApp = getForegroundApp()
                if (currentApp != null && LockedAppsManager.isLocked(currentApp)) {
                    launchLockScreen(currentApp)
                }
                handler.postDelayed(this, 1000)
            }
        })
    }

    private fun getForegroundApp(): String? {
        val end = System.currentTimeMillis()
        val begin = end - 10000
        val usageStats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, begin, end)
        val recent = usageStats.maxByOrNull { it.lastTimeUsed }
        return recent?.packageName
    }

    private fun launchLockScreen(packageName: String) {
        val intent = Intent(this, LockScreenActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.putExtra("PACKAGE_NAME", packageName)
        startActivity(intent)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
