package com.example.data

enum class AppLanguage(val code: String) {
    SYSTEM("system"),
    ARABIC("ar"),
    ENGLISH("en")
}

enum class ConnectionState {
    CONNECTED_CELLULAR,
    CONNECTED_WIFI,
    AIRPLANE_MODE,
    DISCONNECTED
}

data class SimSlotInfo(
    val slotIndex: Int,
    val carrierName: String,
    val displayName: String,
    val countryIso: String,
    val isRoaming: Boolean
)

data class LiveNetworkStatus(
    val networkTypeLabel: String,
    val operatorName: String,
    val connectionState: ConnectionState,
    val isRoaming: Boolean,
    val isAirplaneMode: Boolean,
    val hasPhonePermission: Boolean,
    val activeSims: List<SimSlotInfo>
)

data class DeviceSystemInfo(
    // Identity
    val manufacturer: String,
    val brand: String,
    val deviceName: String,
    val model: String,
    // Android & UI
    val androidVersion: String,
    val apiLevel: Int,
    val uiLabel: String,
    val buildNumber: String,
    val securityPatch: String,
    // CPU
    val socName: String,
    val hardware: String,
    val board: String,
    val abis: String,
    val cpuCores: Int,
    val freqRangeLabel: String?,
    // RAM
    val totalRamBytes: Long,
    val availableRamBytes: Long,
    // Storage
    val totalStorageBytes: Long,
    val availableStorageBytes: Long,
    // Display
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val densityFactor: Float,
    val refreshRateHz: Int,
    // Battery
    val batteryLevel: Int,
    val batteryStatusCode: Int,
    val batteryHealthCode: Int,
    val batteryTempCelsius: Float,
    val batteryVoltageMv: Int,
    val batteryTechnology: String,
    val batteryPluggedCode: Int,
    // Kernel & Build
    val kernelVersion: String,
    val osArch: String,
    val buildDate: String,
    val bootloader: String,
    // Network & SIM
    val networkStatus: LiveNetworkStatus
)

enum class LaunchResult {
    OPENED_TESTING_MENU,
    OPENED_OFFICIAL_SETTINGS,
    FAILED
}
