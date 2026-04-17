package com.k03z2s.nimons360.utils

import android.R.attr.level
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

object BatteryUtils{
    data class BatteryInfo(
        val level: Int,
        val isCharging: Boolean
    )

    fun getBatteryInfo(context: Context): BatteryInfo{
        val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let{
            filter -> context.registerReceiver(null, filter)
        }

        val level = batteryStatus?.let { intent ->
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            (level * 100 / scale.coerceAtLeast(1)) } ?: 0

        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        return BatteryInfo(level, isCharging)
    }
}