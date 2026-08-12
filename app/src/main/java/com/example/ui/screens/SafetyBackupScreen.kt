package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.SafetyBackupEntity
import com.example.ui.components.CyberCard
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SafetyBackupScreen(
    backups: List<SafetyBackupEntity>,
    isExecuting: Boolean,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (SafetyBackupEntity) -> Unit,
    onDeleteBackup: (SafetyBackupEntity) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBgDark)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Safety & Rollback Snapshots",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
                Text(
                    text = "Prevent system instability with 1-tap permission restores",
                    fontSize = 12.sp,
                    color = TextSecondaryDark
                )
            }

            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary, contentColor = CyberBgDark),
                modifier = Modifier.testTag("create_snapshot_button")
            ) {
                Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Snapshot", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stability guarantee callout
        CyberCard(
            borderColor = CyberGreenActive,
            backgroundColor = CyberSurfaceDark
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = CyberGreenActive,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Flashless Protection Guaranteed",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimaryDark
                    )
                    Text(
                        text = "Because Shizuku injects privilege whitelists via ADB binder rather than overwriting physical /system files, your system partitions remain 100% untouched.",
                        fontSize = 11.sp,
                        color = TextSecondaryDark
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Saved Permission Snapshots (${backups.size})",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (backups.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.History, contentDescription = null, tint = TextMutedDark, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No snapshots created yet.", color = TextSecondaryDark)
                    Text("Create a snapshot before modifying framework XMLs.", fontSize = 11.sp, color = TextMutedDark)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(backups, key = { it.id }) { backup ->
                    BackupCardItem(
                        backup = backup,
                        isExecuting = isExecuting,
                        onRestore = { onRestoreBackup(backup) },
                        onDelete = { onDeleteBackup(backup) }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateSnapshotModal(
            onDismiss = { showCreateDialog = false },
            onCreate = { name ->
                showCreateDialog = false
                onCreateBackup(name)
            }
        )
    }
}

@Composable
private fun BackupCardItem(
    backup: SafetyBackupEntity,
    isExecuting: Boolean,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(backup.timestamp) {
        SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(backup.timestamp))
    }

    CyberCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = backup.backupName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
                Text(
                    text = "$dateStr • ${backup.systemFingerprint}",
                    fontSize = 11.sp,
                    color = TextSecondaryDark
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_backup_${backup.id}")
            ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = TextMutedDark)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Active patches: ${backup.appliedPatchIds}",
            fontSize = 12.sp,
            color = CyberCyanPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onRestore,
            enabled = !isExecuting,
            colors = ButtonDefaults.buttonColors(containerColor = CyberPurpleAccent, contentColor = TextPrimaryDark),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("restore_backup_${backup.id}")
        ) {
            Icon(imageVector = Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("1-Tap Restore Baseline", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CreateSnapshotModal(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("Pre-Patch Snapshot (${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())})") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create System Permission Snapshot", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Snapshot Name") },
                modifier = Modifier.fillMaxWidth().testTag("snapshot_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary, contentColor = CyberBgDark),
                modifier = Modifier.testTag("save_snapshot_button")
            ) {
                Text("Create Snapshot", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondaryDark)
            }
        },
        containerColor = CyberSurfaceDark
    )
}
