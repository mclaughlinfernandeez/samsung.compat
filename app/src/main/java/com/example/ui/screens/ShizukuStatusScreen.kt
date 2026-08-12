package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ShizukuState
import com.example.data.model.ShizukuStatusInfo
import com.example.ui.components.CyberCard
import com.example.ui.components.ShizukuStatusBadge
import com.example.ui.theme.*

@Composable
fun ShizukuStatusScreen(
    status: ShizukuStatusInfo,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBgDark)
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Status Overview Banner
        CyberCard(
            borderColor = if (status.state == ShizukuState.RUNNING_ADB || status.state == ShizukuState.RUNNING_ROOT) CyberCyanPrimary else CyberRedDanger,
            backgroundColor = CyberSurfaceDark
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Shizuku Binder Service",
                        fontSize = 14.sp,
                        color = TextSecondaryDark
                    )
                    Text(
                        text = when (status.state) {
                            ShizukuState.RUNNING_ADB -> "Active (ADB Shell Mode)"
                            ShizukuState.RUNNING_ROOT -> "Active (Root SU Mode)"
                            ShizukuState.PERMISSION_DENIED -> "Service Ready (Permission Needed)"
                            ShizukuState.NOT_RUNNING -> "Service Disconnected"
                            ShizukuState.UNAVAILABLE -> "Shizuku Not Installed"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }
                ShizukuStatusBadge(state = status.state)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = CyberBorder)
            Spacer(modifier = Modifier.height(16.dp))

            // Diagnostic stats grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(title = "Binder Version", value = if (status.version > 0) "v${status.version}" else "N/A")
                StatItem(title = "Process UID", value = if (status.uid >= 0) "${status.uid}" else "N/A")
                StatItem(title = "Ping Latency", value = if (status.pingTimeMs > 0) "${status.pingTimeMs}ms" else "Offline")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRefresh,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant, contentColor = CyberCyanPrimary),
                    modifier = Modifier.weight(1f).testTag("refresh_shizuku_button")
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Check Status")
                }

                if (status.state == ShizukuState.PERMISSION_DENIED || status.state == ShizukuState.NOT_RUNNING) {
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary, contentColor = CyberBgDark),
                        modifier = Modifier.weight(1f).testTag("request_permission_button")
                    ) {
                        Icon(imageVector = Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Grant Privilege", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // System Environment Info Card
        Text(
            text = "Device Environment",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        CyberCard {
            InfoRow(icon = Icons.Default.PhoneAndroid, label = "Device Model", value = "${Build.MANUFACTURER.uppercase()} ${Build.MODEL}")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.Android, label = "Android OS SDK", value = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.FolderSpecial, label = "System Framework Directory", value = "/system/framework/ & /system/etc/permissions/")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.Security, label = "Root & Flashless Privilege", value = "Shizuku ADB Shell Bridge (No Flash Required)")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Setup & Troubleshooting Guide
        Text(
            text = "Wireless ADB & Shizuku Setup Guide",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        CyberCard {
            GuideStepItem(
                stepNumber = 1,
                title = "Install Shizuku",
                description = "Download & install Shizuku from GitHub / Play Store if you haven't already."
            )
            Spacer(modifier = Modifier.height(12.dp))
            GuideStepItem(
                stepNumber = 2,
                title = "Start Shizuku via Wireless Debugging or Root",
                description = "In Android Settings > Developer Options, enable 'Wireless Debugging'. Open Shizuku, tap 'Pair' and enter the pairing code, then tap 'Start'. Alternatively, start via SU if rooted."
            )
            Spacer(modifier = Modifier.height(12.dp))
            GuideStepItem(
                stepNumber = 3,
                title = "Authorize SysPerm Shizuku",
                description = "Tap 'Grant Privilege' above to allow this application to manage system framework permissions flashlessly."
            )
        }
    }
}

@Composable
private fun StatItem(title: String, value: String) {
    Column {
        Text(text = title, fontSize = 11.sp, color = TextSecondaryDark)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CyberCyanPrimary)
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = label, fontSize = 11.sp, color = TextSecondaryDark)
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimaryDark)
        }
    }
}

@Composable
private fun GuideStepItem(stepNumber: Int, title: String, description: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CyberPurpleAccent.copy(alpha = 0.2f))
                .border(1.dp, CyberPurpleAccent, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$stepNumber",
                color = CyberPurpleAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
            Text(text = description, fontSize = 12.sp, color = TextSecondaryDark)
        }
    }
}
