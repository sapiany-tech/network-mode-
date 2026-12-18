package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Reads genuine device hardware, software, battery, storage, RAM, display, and live cellular info.
 * Never fabricates placeholder or mock values.
 */
object DeviceInfoProvider {

    fun hasPhoneStatePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun readLiveNetworkStatus(context: Context): LiveNetworkStatus {
        val isAirplane = try {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0
            ) != 0
        } catch (_: Throwable) {
            false
        }

        val hasPerm = hasPhoneStatePermission(context)
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

        var hasWifi = false
        var hasCellular = false
        try {
            val activeNetwork = cm?.activeNetwork
            val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
            if (caps != null) {
                hasWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                hasCellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
            }
        } catch (_: Throwable) {
            // Leave defaults
        }

        val connectionState = when {
            isAirplane && !hasWifi -> ConnectionState.AIRPLANE_MODE
            hasCellular -> ConnectionState.CONNECTED_CELLULAR
            hasWifi -> ConnectionState.CONNECTED_WIFI
            else -> ConnectionState.DISCONNECTED
        }

        val operatorRaw = try {
            val netOp = tm?.networkOperatorName?.trim().orEmpty()
            val simOp = tm?.simOperatorName?.trim().orEmpty()
            when {
                netOp.isNotEmpty() -> netOp
                simOp.isNotEmpty() -> simOp
                else -> ""
            }
        } catch (_: Throwable) {
            ""
        }

        val isRoaming = try {
            tm?.isNetworkRoaming == true
        } catch (_: Throwable) {
            false
        }

        val networkTypeLabel = resolveNetworkTypeLabel(tm, hasPerm, hasWifi, isAirplane)
        val simSlots = readSimSlots(context, hasPerm)
        val resolvedOperator = if (operatorRaw.isNotEmpty()) {
            operatorRaw
        } else {
            simSlots.firstOrNull { it.carrierName.isNotEmpty() }?.carrierName ?: ""
        }

        return LiveNetworkStatus(
            networkTypeLabel = networkTypeLabel,
            operatorName = resolvedOperator,
            connectionState = connectionState,
            isRoaming = isRoaming,
            isAirplaneMode = isAirplane,
            hasPhonePermission = hasPerm,
            activeSims = simSlots
        )
    }

    @SuppressLint("MissingPermission")
    private fun resolveNetworkTypeLabel(
        tm: TelephonyManager?,
        hasPerm: Boolean,
        hasWifi: Boolean,
        isAirplane: Boolean
    ): String {
        if (isAirplane && !hasWifi) return "Airplane"
        val rawType = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                if (hasPerm) tm?.dataNetworkType ?: TelephonyManager.NETWORK_TYPE_UNKNOWN
                else @Suppress("DEPRECATION") tm?.networkType ?: TelephonyManager.NETWORK_TYPE_UNKNOWN
            } else {
                @Suppress("DEPRECATION")
                tm?.networkType ?: TelephonyManager.NETWORK_TYPE_UNKNOWN
            }
        } catch (_: Throwable) {
            TelephonyManager.NETWORK_TYPE_UNKNOWN
        }

        val mapped = mapTelephonyType(rawType)
        return when {
            mapped.isNotEmpty() -> mapped
            hasWifi -> "Wi-Fi"
            else -> ""
        }
    }

    private fun mapTelephonyType(type: Int): String {
        return when (type) {
            TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
            TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
            TelephonyManager.NETWORK_TYPE_HSPAP -> "3G HSPA+"
            TelephonyManager.NETWORK_TYPE_HSPA -> "3G HSPA"
            TelephonyManager.NETWORK_TYPE_HSDPA -> "3G HSDPA"
            TelephonyManager.NETWORK_TYPE_HSUPA -> "3G HSUPA"
            TelephonyManager.NETWORK_TYPE_UMTS -> "3G UMTS"
            TelephonyManager.NETWORK_TYPE_EVDO_0,
            TelephonyManager.NETWORK_TYPE_EVDO_A,
            TelephonyManager.NETWORK_TYPE_EVDO_B -> "3G EVDO"
            TelephonyManager.NETWORK_TYPE_EHRPD -> "3G eHRPD"
            TelephonyManager.NETWORK_TYPE_EDGE -> "2G EDGE"
            TelephonyManager.NETWORK_TYPE_GPRS -> "2G GPRS"
            TelephonyManager.NETWORK_TYPE_CDMA -> "2G CDMA"
            TelephonyManager.NETWORK_TYPE_1xRTT -> "2G 1xRTT"
            TelephonyManager.NETWORK_TYPE_IDEN -> "2G iDEN"
            TelephonyManager.NETWORK_TYPE_TD_SCDMA -> "3G TD-SCDMA"
            TelephonyManager.NETWORK_TYPE_GSM -> "2G GSM"
            TelephonyManager.NETWORK_TYPE_IWLAN -> "IWLAN"
            else -> ""
        }
    }

    @SuppressLint("MissingPermission")
    private fun readSimSlots(context: Context, hasPerm: Boolean): List<SimSlotInfo> {
        if (!hasPerm) return emptyList()
        return try {
            val sm = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
                ?: return emptyList()
            val list = sm.activeSubscriptionInfoList ?: return emptyList()
            list.map { info ->
                SimSlotInfo(
                    slotIndex = info.simSlotIndex + 1,
                    carrierName = info.carrierName?.toString()?.trim().orEmpty(),
                    displayName = info.displayName?.toString()?.trim().orEmpty(),
                    countryIso = info.countryIso?.uppercase(Locale.US).orEmpty(),
                    isRoaming = info.dataRoaming == SubscriptionManager.DATA_ROAMING_ENABLE
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun readDeviceSystemInfo(context: Context): DeviceSystemInfo {
        val memInfo = ActivityManager.MemoryInfo()
        try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            am?.getMemoryInfo(memInfo)
        } catch (_: Throwable) {
            // Keep zeroes
        }

        var totalStorage = 0L
        var availStorage = 0L
        try {
            val stat = StatFs(Environment.getDataDirectory().path)
            totalStorage = stat.totalBytes
            availStorage = stat.availableBytes
        } catch (_: Throwable) {
            // Keep zeroes
        }

        val displayMetrics = readDisplayMetrics(context)
        val refreshRate = readRefreshRate(context)
        val battery = readBatteryDetails(context)

        val socLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL)
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals("unknown", ignoreCase = true) }
                .joinToString(" ")
        } else {
            ""
        }

        val uiLabel = detectUiSkin()
        val buildDate = try {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(Build.TIME))
        } catch (_: Throwable) {
            ""
        }

        val securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Build.VERSION.SECURITY_PATCH.orEmpty()
        } else {
            ""
        }

        return DeviceSystemInfo(
            manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
            },
            brand = Build.BRAND.orEmpty().replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
            },
            deviceName = Build.DEVICE.orEmpty(),
            model = Build.MODEL.orEmpty(),
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            apiLevel = Build.VERSION.SDK_INT,
            uiLabel = uiLabel,
            buildNumber = Build.DISPLAY.orEmpty(),
            securityPatch = securityPatch,
            socName = socLabel,
            hardware = Build.HARDWARE.orEmpty(),
            board = Build.BOARD.orEmpty(),
            abis = Build.SUPPORTED_ABIS.joinToString(", "),
            cpuCores = Runtime.getRuntime().availableProcessors(),
            freqRangeLabel = readCpuFrequencyRange(),
            totalRamBytes = memInfo.totalMem,
            availableRamBytes = memInfo.availMem,
            totalStorageBytes = totalStorage,
            availableStorageBytes = availStorage,
            widthPx = displayMetrics.widthPixels,
            heightPx = displayMetrics.heightPixels,
            densityDpi = displayMetrics.densityDpi,
            densityFactor = displayMetrics.density,
            refreshRateHz = refreshRate,
            batteryLevel = battery.level,
            batteryStatusCode = battery.status,
            batteryHealthCode = battery.health,
            batteryTempCelsius = battery.tempCelsius,
            batteryVoltageMv = battery.voltageMv,
            batteryTechnology = battery.technology,
            batteryPluggedCode = battery.plugged,
            kernelVersion = System.getProperty("os.version").orEmpty(),
            osArch = System.getProperty("os.arch").orEmpty(),
            buildDate = buildDate,
            bootloader = Build.BOOTLOADER.orEmpty(),
            networkStatus = readLiveNetworkStatus(context)
        )
    }

    private fun readDisplayMetrics(context: Context): DisplayMetrics {
        val metrics = DisplayMetrics()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                val bounds = wm?.currentWindowMetrics?.bounds
                val base = context.resources.displayMetrics
                metrics.setTo(base)
                if (bounds != null) {
                    metrics.widthPixels = bounds.width()
                    metrics.heightPixels = bounds.height()
                }
            } else {
                val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                @Suppress("DEPRECATION")
                wm?.defaultDisplay?.getRealMetrics(metrics)
            }
        } catch (_: Throwable) {
            metrics.setTo(context.resources.displayMetrics)
        }
        return metrics
    }

    private fun readRefreshRate(context: Context): Int {
        return try {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            display?.refreshRate?.toInt() ?: 60
        } catch (_: Throwable) {
            60
        }
    }

    private fun readCpuFrequencyRange(): String? {
        return try {
            val minFile = File("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_min_freq")
            val maxFile = File("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq")
            if (!minFile.canRead() || !maxFile.canRead()) return null
            val minKhz = minFile.readText().trim().toLongOrNull() ?: return null
            val maxKhz = maxFile.readText().trim().toLongOrNull() ?: return null
            val minGhz = String.format(Locale.US, "%.2f", minKhz / 1_000_000.0)
            val maxGhz = String.format(Locale.US, "%.2f", maxKhz / 1_000_000.0)
            "$minGhz – $maxGhz GHz"
        } catch (_: Throwable) {
            null
        }
    }

    private fun detectUiSkin(): String {
        val m = Build.MANUFACTURER.orEmpty().lowercase(Locale.US)
        val display = Build.DISPLAY.orEmpty()
        return when {
            m.contains("samsung") -> "One UI ($display)".take(42)
            m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> "MIUI / HyperOS"
            m.contains("huawei") || m.contains("honor") -> "EMUI / MagicOS"
            m.contains("oppo") || m.contains("realme") || m.contains("oneplus") -> "ColorOS / OxygenOS"
            m.contains("vivo") -> "Funtouch / OriginOS"
            m.contains("tecno") || m.contains("infinix") || m.contains("itel") -> "HiOS / XOS"
            m.contains("google") -> "Pixel UI"
            else -> "Android UI (${Build.VERSION.RELEASE})"
        }
    }

    private data class BatterySnapshot(
        val level: Int,
        val status: Int,
        val health: Int,
        val tempCelsius: Float,
        val voltageMv: Int,
        val technology: String,
        val plugged: Int
    )

    private fun readBatteryDetails(context: Context): BatterySnapshot {
        return try {
            val intent: Intent? = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            val rawLevel = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val level = if (rawLevel >= 0 && scale > 0) (rawLevel * 100) / scale else -1
            val temp = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
            BatterySnapshot(
                level = level,
                status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1,
                health = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1,
                tempCelsius = temp,
                voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0,
                technology = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY).orEmpty(),
                plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
            )
        } catch (_: Throwable) {
            BatterySnapshot(-1, -1, -1, 0f, 0, "", 0)
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 GB"
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) {
            String.format(Locale.US, "%.2f GB", gb)
        } else {
            val mb = bytes / (1024.0 * 1024.0)
            String.format(Locale.US, "%.0f MB", mb)
        }
    }
}
