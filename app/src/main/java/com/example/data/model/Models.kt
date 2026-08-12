package com.example.data.model

import androidx.compose.ui.graphics.vector.ImageVector

enum class ShizukuState {
    RUNNING_ADB,      // Shizuku running in ADB mode
    RUNNING_ROOT,     // Shizuku running in Root (su) mode
    PERMISSION_DENIED,// Shizuku running but app permission not granted
    NOT_RUNNING,      // Shizuku service not detected
    UNAVAILABLE       // Shizuku not installed
}

data class ShizukuStatusInfo(
    val state: ShizukuState = ShizukuState.NOT_RUNNING,
    val version: Int = 0,
    val uid: Int = -1,
    val isRootGranted: Boolean = false,
    val pingTimeMs: Long = -1L,
    val activePort: Int = 5555,
    val lastChecked: Long = System.currentTimeMillis()
)

data class FrameworkXmlPatchItem(
    val id: String,
    val title: String,
    val targetPath: String, // e.g. /system/etc/permissions/com.samsung.device.xml
    val category: String, // Framework, Samsung Services, Knox Bypass, Privileged Perms, Overlay
    val description: String,
    val xmlContent: String,
    val isApplied: Boolean = false,
    val riskLevel: RiskLevel = RiskLevel.SAFE,
    val requiredMinSdk: Int = 26,
    val dependsOnJar: String? = null // e.g. com.samsung.device.jar
)

enum class RiskLevel {
    SAFE,        // Pure whitelist XML / safe permission grant
    MODERATE,    // System feature toggle (e.g. Samsung service simulation)
    ADVANCED     // Deep system framework override (requires backup check)
}

data class AppPackageInfo(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val targetSdkVersion: Int,
    val grantedPermissionsCount: Int,
    val totalPermissionsCount: Int,
    val permissions: List<AppPermissionItem>
)

data class AppPermissionItem(
    val permissionName: String,
    val isGranted: Boolean,
    val isPrivileged: Boolean,
    val protectionLevel: String, // dangerous, signature, privileged, appop
    val description: String
)

data class PreflightCheckResult(
    val isPassed: Boolean,
    val score: Int, // 0 to 100
    val checks: List<CheckDetail>
)

data class CheckDetail(
    val title: String,
    val isOk: Boolean,
    val message: String
)
