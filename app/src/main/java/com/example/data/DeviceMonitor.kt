package com.example.data

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.content.ContextCompat

object DeviceMonitor {

    fun requiredRuntimePermissions(): Array<String> {
        val list = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            list.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return list.toTypedArray()
    }

    fun initialPlaceholder(): DeviceTelemetry {
        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        val combinedName = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }.trim().ifBlank { "Android Device" }.take(96)
        return DeviceTelemetry(
            deviceName = combinedName,
            manufacturer = manufacturer.ifBlank { "Unknown" },
            model = model.ifBlank { "Unknown" },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "Android" },
            sdkInt = Build.VERSION.SDK_INT,
            networkConnected = true,
            networkTypeLabel = "SYNCING",
            deviceSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N,
            bluetoothPermissionGranted = false,
            notificationsPermissionGranted = false,
            bluetoothAdapterReady = false
        )
    }

    fun readTelemetry(context: Context): DeviceTelemetry {
        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        val combinedName = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }.trim().ifBlank { "Android Device" }.take(96)

        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = connectivityManager?.activeNetwork
        val capabilities = connectivityManager?.getNetworkCapabilities(activeNetwork)
        val hasInternet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val networkType = when {
            capabilities == null || !hasInternet -> "OFFLINE"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WI-FI"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELLULAR"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
            else -> "CONNECTED"
        }

        val btGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val bluetoothReady = try {
            bluetoothManager?.adapter != null
        } catch (_: SecurityException) {
            false
        }

        val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N

        return DeviceTelemetry(
            deviceName = combinedName,
            manufacturer = manufacturer.ifBlank { "Unknown" },
            model = model.ifBlank { "Unknown" },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "Android" },
            sdkInt = Build.VERSION.SDK_INT,
            networkConnected = hasInternet,
            networkTypeLabel = networkType,
            deviceSupported = supported,
            bluetoothPermissionGranted = btGranted,
            notificationsPermissionGranted = notifGranted,
            bluetoothAdapterReady = bluetoothReady
        )
    }
}
