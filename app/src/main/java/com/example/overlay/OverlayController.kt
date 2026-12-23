package com.example.overlay

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object OverlayController {
    private val _isOverlayRunning = MutableStateFlow(false)
    val isOverlayRunning: StateFlow<Boolean> = _isOverlayRunning.asStateFlow()

    internal fun setRunning(running: Boolean) {
        _isOverlayRunning.value = running
    }

    fun hasOverlayPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
    }

    fun requestOverlayPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                val fallback = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(fallback)
                } catch (_: Exception) {
                    Toast.makeText(
                        context,
                        "Enable 'Display over other apps' for Predictor 5.0 in Settings",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    fun startOverlay(context: Context, startExpanded: Boolean = true): Boolean {
        if (!hasOverlayPermission(context)) {
            requestOverlayPermission(context)
            return false
        }
        val intent = Intent(context, FloatingPredictorService::class.java).apply {
            action = FloatingPredictorService.ACTION_SHOW
            putExtra(FloatingPredictorService.EXTRA_START_EXPANDED, startExpanded)
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            return true
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Unable to launch floating overlay. Please grant overlay permission.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }
    }

    fun stopOverlay(context: Context) {
        val intent = Intent(context, FloatingPredictorService::class.java).apply {
            action = FloatingPredictorService.ACTION_STOP
        }
        try {
            context.stopService(intent)
        } catch (_: Exception) {
            // Safe fallback if service wasn't started
        }
        _isOverlayRunning.value = false
    }
}
