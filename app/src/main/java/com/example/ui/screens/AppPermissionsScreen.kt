package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppPackageInfo
import com.example.data.model.AppPermissionItem
import com.example.ui.components.CyberCard
import com.example.ui.theme.*

@Composable
fun AppPermissionsScreen(
    packages: List<AppPackageInfo>,
    searchQuery: String,
    selectedPackage: AppPackageInfo?,
    isExecuting: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectPackage: (AppPackageInfo?) -> Unit,
    onTogglePermission: (packageName: String, permissionName: String, grant: Boolean) -> Unit
) {
    var showOnlySystemApps by remember { mutableStateOf(false) }

    val filteredList = remember(packages, searchQuery, showOnlySystemApps) {
        packages.filter { pkg ->
            val matchesSearch = pkg.appName.contains(searchQuery, ignoreCase = true) ||
                    pkg.packageName.contains(searchQuery, ignoreCase = true)
            val matchesType = if (showOnlySystemApps) pkg.isSystemApp else true
            matchesSearch && matchesType
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBgDark)
            .padding(16.dp)
    ) {
        Text(
            text = "App Privilege Inspector",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryDark
        )
        Text(
            text = "Grant or revoke signature & privileged permissions via Shizuku ADB",
            fontSize = 12.sp,
            color = TextSecondaryDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar & Filter Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search apps or package name...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = CyberCyanPrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondaryDark)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_package_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyanPrimary,
                    unfocusedBorderColor = CyberBorder,
                    focusedContainerColor = CyberSurfaceDark,
                    unfocusedContainerColor = CyberSurfaceDark
                ),
                shape = RoundedCornerShape(12.dp)
            )

            FilterChip(
                selected = showOnlySystemApps,
                onClick = { showOnlySystemApps = !showOnlySystemApps },
                label = { Text("System", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyberPurpleAccent,
                    selectedLabelColor = TextPrimaryDark,
                    containerColor = CyberSurfaceDark,
                    labelColor = TextSecondaryDark
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = showOnlySystemApps,
                    borderColor = CyberBorder,
                    selectedBorderColor = CyberPurpleAccent
                ),
                modifier = Modifier.testTag("filter_system_chip")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Packages List
        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Apps, contentDescription = null, tint = TextMutedDark, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No packages found matching search", color = TextSecondaryDark)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredList, key = { it.packageName }) { pkg ->
                    PackageCardItem(
                        pkg = pkg,
                        isSelected = selectedPackage?.packageName == pkg.packageName,
                        isExecuting = isExecuting,
                        onClick = {
                            onSelectPackage(if (selectedPackage?.packageName == pkg.packageName) null else pkg)
                        },
                        onTogglePermission = onTogglePermission
                    )
                }
            }
        }
    }
}

@Composable
private fun PackageCardItem(
    pkg: AppPackageInfo,
    isSelected: Boolean,
    isExecuting: Boolean,
    onClick: () -> Unit,
    onTogglePermission: (packageName: String, permissionName: String, grant: Boolean) -> Unit
) {
    CyberCard(
        borderColor = if (isSelected) CyberCyanPrimary else CyberBorder,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pkg.appName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (pkg.isSystemApp) {
                        Surface(
                            color = CyberPurpleAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "SYSTEM",
                                color = CyberPurpleAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = pkg.packageName,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondaryDark
                )
            }

            Surface(
                color = CyberSurfaceVariant,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${pkg.grantedPermissionsCount}/${pkg.totalPermissionsCount} Perms",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyanPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        AnimatedVisibility(visible = isSelected) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                HorizontalDivider(color = CyberBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Declared Permissions (${pkg.permissions.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyanPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                if (pkg.permissions.isEmpty()) {
                    Text("No permissions declared for this package.", fontSize = 11.sp, color = TextMutedDark)
                } else {
                    pkg.permissions.forEach { perm ->
                        PermissionRow(
                            packageName = pkg.packageName,
                            perm = perm,
                            isExecuting = isExecuting,
                            onToggle = { grant ->
                                onTogglePermission(pkg.packageName, perm.permissionName, grant)
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    packageName: String,
    perm: AppPermissionItem,
    isExecuting: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val simpleName = perm.permissionName.substringAfterLast('.')

    Surface(
        color = Color(0xFF0D1322),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = simpleName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (perm.isPrivileged) {
                        Surface(
                            color = CyberRedDanger.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "PRIVILEGED",
                                color = CyberRedDanger,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = perm.description,
                    fontSize = 11.sp,
                    color = TextSecondaryDark
                )
            }

            Switch(
                checked = perm.isGranted,
                onCheckedChange = onToggle,
                enabled = !isExecuting,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CyberBgDark,
                    checkedTrackColor = CyberCyanPrimary,
                    uncheckedThumbColor = TextMutedDark,
                    uncheckedTrackColor = CyberSurfaceDark
                ),
                modifier = Modifier.testTag("toggle_perm_${simpleName}")
            )
        }
    }
}
