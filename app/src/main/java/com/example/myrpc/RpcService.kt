package com.example.myrpc

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

class RpcService : Service() {
    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, flags: Int, startId: Int): Int {
        val t = Template(
            i?.getStringExtra("name") ?: "RPC", i?.getStringExtra("appId") ?: "",
            i?.getStringExtra("large") ?: "", i?.getStringExtra("small") ?: "",
            i?.getStringExtra("details") ?: "", i?.getStringExtra("state") ?: ""
        )
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("rpc", "RPC", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "rpc")
            .setContentTitle("Playing ${t.name}")
            .setContentText("Discord Rich Presence")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 34)
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)

        DiscordRpc.start(this, t, System.currentTimeMillis())
        return START_STICKY
    }

    override fun onDestroy() {
        DiscordRpc.stop()
        super.onDestroy()
    }
}
