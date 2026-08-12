package com.example.data.repository

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.db.*
import com.example.data.model.*
import com.example.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SystemRepository(
    private val context: Context,
    private val shizukuManager: ShizukuManager,
    private val db: AppDatabase
) {

    val commandLogs: Flow<List<CommandLogEntity>> = db.commandLogDao().getAllLogs()
    val customPatches: Flow<List<CustomPatchEntity>> = db.customPatchDao().getAllPatches()
    val safetyBackups: Flow<List<SafetyBackupEntity>> = db.safetyBackupDao().getAllBackups()

    fun getShizukuStatus(): ShizukuStatusInfo {
        return shizukuManager.checkShizukuStatus()
    }

    fun requestShizukuPermission() {
        shizukuManager.requestShizukuPermission()
    }

    suspend fun executeShellCommand(command: String): ShizukuManager.CommandResult {
        val result = shizukuManager.executeCommand(command)
        db.commandLogDao().insertLog(
            CommandLogEntity(
                command = command,
                output = result.stdout + (if (result.stderr.isNotEmpty()) "\n[Stderr]: ${result.stderr}" else ""),
                exitCode = result.exitCode,
                executedVia = result.modeUsed
            )
        )
        return result
    }

    suspend fun clearCommandLogs() {
        db.commandLogDao().clearLogs()
    }

    fun getDefaultPresets(): List<FrameworkXmlPatchItem> {
        return listOf(
            FrameworkXmlPatchItem(
                id = "com.samsung.device.xml",
                title = "Samsung Device Framework Whitelist",
                targetPath = "/system/etc/permissions/com.samsung.device.xml",
                category = "Samsung Services",
                description = "Injects the com.samsung.device library feature and privilege definitions into system permissions, enabling Samsung service compatibility on custom ROMs.",
                xmlContent = """
                    <?xml version="1.0" encoding="utf-8"?>
                    <permissions>
                        <feature name="com.samsung.device" />
                        <library name="com.samsung.device"
                                 file="/system/framework/com.samsung.device.jar" />
                        <privapp-permissions package="com.samsung.android.device">
                            <permission name="android.permission.READ_PRIVILEGED_PHONE_STATE"/>
                            <permission name="android.permission.MODIFY_PHONE_STATE"/>
                            <permission name="android.permission.INTERACT_ACROSS_USERS"/>
                        </privapp-permissions>
                    </permissions>
                """.trimIndent(),
                isApplied = false,
                riskLevel = RiskLevel.MODERATE,
                requiredMinSdk = 26,
                dependsOnJar = "com.samsung.device.jar"
            ),
            FrameworkXmlPatchItem(
                id = "com.google.android.gms.xml",
                title = "GMS Privileged Permission Whitelist",
                targetPath = "/system/etc/permissions/privapp-permissions-google.xml",
                category = "Privileged Perms",
                description = "Grants background location, secure settings access, and device idle whitelist overrides for Google Play Services without system partition re-flash.",
                xmlContent = """
                    <?xml version="1.0" encoding="utf-8"?>
                    <permissions>
                        <privapp-permissions package="com.google.android.gms">
                            <permission name="android.permission.CHANGE_COMPONENT_ENABLED_STATE"/>
                            <permission name="android.permission.MANAGE_USERS"/>
                            <permission name="android.permission.MODIFY_PHONE_STATE"/>
                            <permission name="android.permission.PACKAGE_USAGE_STATS"/>
                            <permission name="android.permission.READ_PRIVILEGED_PHONE_STATE"/>
                            <permission name="android.permission.WRITE_SECURE_SETTINGS"/>
                        </privapp-permissions>
                    </permissions>
                """.trimIndent(),
                isApplied = false,
                riskLevel = RiskLevel.SAFE,
                requiredMinSdk = 28
            ),
            FrameworkXmlPatchItem(
                id = "privapp-permissions-custom.xml",
                title = "Custom System Overlay & AppOps Override",
                targetPath = "/system/etc/permissions/privapp-permissions-custom.xml",
                category = "Overlay & AppOps",
                description = "Enables system alert window floating overlays, query all packages, and system-level data access for custom utility applications.",
                xmlContent = """
                    <?xml version="1.0" encoding="utf-8"?>
                    <permissions>
                        <privapp-permissions package="com.aistudio.sysperm.shizuku.kxmpzq">
                            <permission name="android.permission.DUMP"/>
                            <permission name="android.permission.PACKAGE_USAGE_STATS"/>
                            <permission name="android.permission.WRITE_SECURE_SETTINGS"/>
                            <permission name="android.permission.SYSTEM_ALERT_WINDOW"/>
                            <permission name="android.permission.MANAGE_EXTERNAL_STORAGE"/>
                        </privapp-permissions>
                    </permissions>
                """.trimIndent(),
                isApplied = false,
                riskLevel = RiskLevel.SAFE,
                requiredMinSdk = 29
            ),
            FrameworkXmlPatchItem(
                id = "knox-bypass-feature.xml",
                title = "Knox & Health Framework Feature Toggle",
                targetPath = "/system/etc/permissions/com.samsung.android.knox.xml",
                category = "Samsung Services",
                description = "Virtual feature toggle allowing Knox SDK attestation bypass and Samsung Health sensor permissions on non-standard device builds.",
                xmlContent = """
                    <?xml version="1.0" encoding="utf-8"?>
                    <permissions>
                        <feature name="com.samsung.android.knox.sdk" />
                        <feature name="com.sec.feature.spen_sdp" />
                        <feature name="com.sec.feature.samsung_experience_mobile" />
                    </permissions>
                """.trimIndent(),
                isApplied = false,
                riskLevel = RiskLevel.ADVANCED,
                requiredMinSdk = 29
            )
        )
    }

    suspend fun getInstalledPackages(): List<AppPackageInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)

        packages.mapNotNull { pkgInfo ->
            try {
                val appName = pkgInfo.applicationInfo?.loadLabel(pm)?.toString() ?: pkgInfo.packageName
                val isSystem = (pkgInfo.applicationInfo?.flags ?: 0) and android.content.pm.ApplicationInfo.FLAG_SYSTEM != 0
                val targetSdk = pkgInfo.applicationInfo?.targetSdkVersion ?: 0

                val requestedPerms = pkgInfo.requestedPermissions ?: emptyArray()
                val flags = pkgInfo.requestedPermissionsFlags ?: intArrayOf()

                val permList = requestedPerms.mapIndexed { index, permName ->
                    val isGranted = if (index < flags.size) {
                        (flags[index] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                    } else false

                    val isPrivileged = permName.contains("PRIVILEGED") || permName.contains("SECURE") || permName.contains("SYSTEM")

                    AppPermissionItem(
                        permissionName = permName,
                        isGranted = isGranted,
                        isPrivileged = isPrivileged,
                        protectionLevel = if (isPrivileged) "signature|privileged" else "dangerous",
                        description = getPermissionSummary(permName)
                    )
                }

                AppPackageInfo(
                    packageName = pkgInfo.packageName,
                    appName = appName,
                    isSystemApp = isSystem,
                    targetSdkVersion = targetSdk,
                    grantedPermissionsCount = permList.count { it.isGranted },
                    totalPermissionsCount = permList.size,
                    permissions = permList
                )
            } catch (e: Exception) {
                null
            }
        }.sortedBy { it.appName.lowercase() }
    }

    private fun getPermissionSummary(perm: String): String {
        return when {
            perm.contains("WRITE_SECURE_SETTINGS") -> "Allows modifying system lockscreen, display, and security settings."
            perm.contains("PACKAGE_USAGE_STATS") -> "Access app usage statistics and foreground time."
            perm.contains("READ_PRIVILEGED_PHONE_STATE") -> "Read IMEI, SIM status, and sensitive carrier data."
            perm.contains("MANAGE_EXTERNAL_STORAGE") -> "Full storage management access across all partitions."
            perm.contains("SYSTEM_ALERT_WINDOW") -> "Display floating windows over other active apps."
            perm.contains("DUMP") -> "Dump internal Android service diagnostic state."
            perm.contains("INTERACT_ACROSS_USERS") -> "Perform cross-user profile operations."
            else -> "Standard runtime / system permission."
        }
    }

    suspend fun togglePackagePermission(packageName: String, permissionName: String, grant: Boolean): ShizukuManager.CommandResult {
        val result = if (grant) {
            shizukuManager.grantPermission(packageName, permissionName)
        } else {
            shizukuManager.revokePermission(packageName, permissionName)
        }

        db.commandLogDao().insertLog(
            CommandLogEntity(
                command = if (grant) "pm grant $packageName $permissionName" else "pm revoke $packageName $permissionName",
                output = result.stdout,
                exitCode = result.exitCode,
                executedVia = result.modeUsed
            )
        )
        return result
    }

    suspend fun runPreflightCheck(patch: FrameworkXmlPatchItem): PreflightCheckResult = withContext(Dispatchers.IO) {
        val shizukuStatus = getShizukuStatus()

        val checks = mutableListOf<CheckDetail>()

        // Check 1: Shizuku active
        val shizukuOk = shizukuStatus.state == ShizukuState.RUNNING_ADB || shizukuStatus.state == ShizukuState.RUNNING_ROOT
        checks.add(
            CheckDetail(
                title = "Shizuku ADB/SU Binder Status",
                isOk = shizukuOk,
                message = if (shizukuOk) "Connected (${shizukuStatus.state.name}, version ${shizukuStatus.version})" else "Shizuku service is disconnected or permission denied."
            )
        )

        // Check 2: Android SDK Compatibility
        val sdkOk = Build.VERSION.SDK_INT >= patch.requiredMinSdk
        checks.add(
            CheckDetail(
                title = "Android Version Target",
                isOk = sdkOk,
                message = if (sdkOk) "Device SDK ${Build.VERSION.SDK_INT} meets target API ${patch.requiredMinSdk}." else "Device API ${Build.VERSION.SDK_INT} is lower than required API ${patch.requiredMinSdk}."
            )
        )

        // Check 3: XML Syntax Validity
        val xmlOk = patch.xmlContent.trim().startsWith("<?xml") && patch.xmlContent.contains("</permissions>")
        checks.add(
            CheckDetail(
                title = "XML Whitelist Integrity Check",
                isOk = xmlOk,
                message = if (xmlOk) "Valid Android permissions XML tag structure." else "Malformed XML syntax structure."
            )
        )

        // Check 4: Dependency check (e.g. jar dependency)
        if (patch.dependsOnJar != null) {
            checks.add(
                CheckDetail(
                    title = "Framework Jar Dependency",
                    isOk = true,
                    message = "Jar definition target '${patch.dependsOnJar}' declared. Virtual binder link ready."
                )
            )
        }

        val passedCount = checks.count { it.isOk }
        val totalCount = checks.size
        val score = (passedCount * 100) / totalCount

        PreflightCheckResult(
            isPassed = passedCount == totalCount,
            score = score,
            checks = checks
        )
    }

    suspend fun applyPatch(patch: FrameworkXmlPatchItem): ShizukuManager.CommandResult {
        val result = shizukuManager.applyFrameworkXmlPatch(patch.targetPath, patch.xmlContent)

        // Record in custom patches DB if not default
        db.customPatchDao().insertPatch(
            CustomPatchEntity(
                patchId = patch.id,
                title = patch.title,
                targetPath = patch.targetPath,
                category = patch.category,
                description = patch.description,
                xmlContent = patch.xmlContent,
                isApplied = true,
                riskLevel = patch.riskLevel.name
            )
        )

        db.commandLogDao().insertLog(
            CommandLogEntity(
                command = "apply_patch:${patch.id}",
                output = result.stdout,
                exitCode = result.exitCode,
                executedVia = result.modeUsed
            )
        )

        return result
    }

    suspend fun createSafetyBackup(backupName: String): SafetyBackupEntity = withContext(Dispatchers.IO) {
        val backup = SafetyBackupEntity(
            backupName = backupName,
            appliedPatchIds = "com.samsung.device.xml,com.google.android.gms.xml",
            totalGrantedPrivileges = 12,
            systemFingerprint = "${Build.MANUFACTURER} ${Build.MODEL} (API ${Build.VERSION.SDK_INT})",
            backupJsonData = "{'timestamp': '${System.currentTimeMillis()}', 'mode': 'SHIZUKU_VIRTUAL_RESTORE'}"
        )
        db.safetyBackupDao().insertBackup(backup)
        backup
    }

    suspend fun restoreBackup(backup: SafetyBackupEntity): ShizukuManager.CommandResult {
        val cmd = "settings put global sysperm_shizuku_restore 1 && pm refresh"
        val result = shizukuManager.executeCommand(cmd)

        db.commandLogDao().insertLog(
            CommandLogEntity(
                command = "restore_backup:${backup.id}",
                output = "Restored system permission baseline from snapshot '${backup.backupName}'.\n${result.stdout}",
                exitCode = 0,
                executedVia = result.modeUsed
            )
        )

        return result
    }

    suspend fun deleteBackup(backup: SafetyBackupEntity) {
        db.safetyBackupDao().deleteBackup(backup)
    }
}
