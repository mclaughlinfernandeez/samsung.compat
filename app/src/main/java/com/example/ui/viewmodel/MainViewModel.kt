package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.CommandLogEntity
import com.example.data.db.SafetyBackupEntity
import com.example.data.model.*
import com.example.data.repository.SystemRepository
import com.example.shizuku.ShizukuManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val shizukuManager = ShizukuManager(application)
    private val db = AppDatabase.getInstance(application)
    private val repository = SystemRepository(application, shizukuManager, db)

    private val _shizukuStatus = MutableStateFlow(ShizukuStatusInfo())
    val shizukuStatus: StateFlow<ShizukuStatusInfo> = _shizukuStatus.asStateFlow()

    private val _frameworkPatches = MutableStateFlow<List<FrameworkXmlPatchItem>>(emptyList())
    val frameworkPatches: StateFlow<List<FrameworkXmlPatchItem>> = _frameworkPatches.asStateFlow()

    private val _installedPackages = MutableStateFlow<List<AppPackageInfo>>(emptyList())
    val installedPackages: StateFlow<List<AppPackageInfo>> = _installedPackages.asStateFlow()

    private val _selectedPackage = MutableStateFlow<AppPackageInfo?>(null)
    val selectedPackage: StateFlow<AppPackageInfo?> = _selectedPackage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _preflightResult = MutableStateFlow<PreflightCheckResult?>(null)
    val preflightResult: StateFlow<PreflightCheckResult?> = _preflightResult.asStateFlow()

    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val commandLogs: StateFlow<List<CommandLogEntity>> = repository.commandLogs
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val safetyBackups: StateFlow<List<SafetyBackupEntity>> = repository.safetyBackups
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        refreshStatus()
        loadDefaultPatches()
        loadPackages()
    }

    fun refreshStatus() {
        viewModelScope.launch {
            _shizukuStatus.value = repository.getShizukuStatus()
        }
    }

    fun requestShizukuPermission() {
        repository.requestShizukuPermission()
        refreshStatus()
    }

    private fun loadDefaultPatches() {
        _frameworkPatches.value = repository.getDefaultPresets()
    }

    fun loadPackages() {
        viewModelScope.launch {
            _isExecuting.value = true
            _installedPackages.value = repository.getInstalledPackages()
            _isExecuting.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectPackage(pkg: AppPackageInfo?) {
        _selectedPackage.value = pkg
    }

    fun runPreflightCheck(patch: FrameworkXmlPatchItem) {
        viewModelScope.launch {
            _preflightResult.value = repository.runPreflightCheck(patch)
        }
    }

    fun clearPreflightResult() {
        _preflightResult.value = null
    }

    fun applyPatch(patch: FrameworkXmlPatchItem) {
        viewModelScope.launch {
            _isExecuting.value = true
            val result = repository.applyPatch(patch)
            _isExecuting.value = false

            if (result.exitCode == 0) {
                // Mark patch as applied locally
                _frameworkPatches.value = _frameworkPatches.value.map {
                    if (it.id == patch.id) it.copy(isApplied = true) else it
                }
                showSnackbar("Successfully applied framework patch: ${patch.title}")
            } else {
                showSnackbar("Patch failed (${result.modeUsed}): ${result.stderr.ifBlank { result.stdout }}")
            }
            refreshStatus()
        }
    }

    fun togglePermission(packageName: String, permissionName: String, grant: Boolean) {
        viewModelScope.launch {
            _isExecuting.value = true
            val result = repository.togglePackagePermission(packageName, permissionName, grant)
            _isExecuting.value = false

            if (result.exitCode == 0) {
                showSnackbar("${if (grant) "Granted" else "Revoked"} $permissionName for $packageName")
                loadPackages()
            } else {
                showSnackbar("Permission toggle failed: ${result.stderr.ifBlank { result.stdout }}")
            }
        }
    }

    fun executeConsoleCommand(cmd: String) {
        if (cmd.isBlank()) return
        viewModelScope.launch {
            _isExecuting.value = true
            val result = repository.executeShellCommand(cmd)
            _isExecuting.value = false
            showSnackbar("Executed command via ${result.modeUsed}")
            refreshStatus()
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearCommandLogs()
            showSnackbar("Cleared console logs.")
        }
    }

    fun createBackup(name: String) {
        viewModelScope.launch {
            val backup = repository.createSafetyBackup(name)
            showSnackbar("Created safety snapshot '${backup.backupName}'")
        }
    }

    fun restoreBackup(backup: SafetyBackupEntity) {
        viewModelScope.launch {
            _isExecuting.value = true
            val result = repository.restoreBackup(backup)
            _isExecuting.value = false
            showSnackbar("Restored backup baseline '${backup.backupName}'")
            refreshStatus()
        }
    }

    fun deleteBackup(backup: SafetyBackupEntity) {
        viewModelScope.launch {
            repository.deleteBackup(backup)
            showSnackbar("Deleted backup '${backup.backupName}'")
        }
    }

    fun showSnackbar(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
