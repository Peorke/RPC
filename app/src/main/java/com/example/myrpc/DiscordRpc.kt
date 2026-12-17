package com.example.myrpc

import android.content.Context
import android.util.Log

object DiscordRpc {
    private const val TAG = "DiscordRpc"

    fun start(ctx: Context, t: Template, startMillis: Long) {
        Log.d(TAG, "start ${t.name} appId=${t.appId}")
        // هنا يتم ربط Discord Social SDK لاحقاً
    }

    fun stop() {
        Log.d(TAG, "stop")
    }
}
