package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.CommandLogEntity
import com.example.ui.components.CodeBlock
import com.example.ui.components.CyberCard
import com.example.ui.theme.*

@Composable
fun ShizukuConsoleScreen(
    commandLogs: List<CommandLogEntity>,
    isExecuting: Boolean,
    onExecuteCommand: (String) -> Unit,
    onClearLogs: () -> Unit
) {
    var inputCommand by remember { mutableStateOf("pm list permissions -g -d") }

    val presetCommands = listOf(
        "pm list permissions -g -d",
        "dumpsys deviceidle whitelist",
        "getprop ro.build.type",
        "pm list packages -s",
        "settings get global adb_enabled",
        "appops query-op WRITE_SECURE_SETTINGS"
    )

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
                    text = "Shizuku ADB Terminal Console",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
                Text(
                    text = "Execute shell commands with elevated privilege",
                    fontSize = 12.sp,
                    color = TextSecondaryDark
                )
            }

            IconButton(
                onClick = onClearLogs,
                modifier = Modifier.testTag("clear_logs_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Clear logs",
                    tint = CyberRedDanger
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Preset command chips
        Text(
            text = "Command Shortcuts:",
            fontSize = 11.sp,
            color = TextSecondaryDark,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(presetCommands) { preset ->
                SuggestionChip(
                    onClick = { inputCommand = preset },
                    label = {
                        Text(
                            text = preset,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = CyberCyanPrimary
                        )
                    },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = CyberSurfaceDark
                    ),
                    border = SuggestionChipDefaults.suggestionChipBorder(
                        enabled = true,
                        borderColor = CyberBorder
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputCommand,
                onValueChange = { inputCommand = it },
                placeholder = { Text("e.g., pm grant com.app android.permission.DUMP") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_command_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyanPrimary,
                    unfocusedBorderColor = CyberBorder,
                    focusedContainerColor = CyberSurfaceDark,
                    unfocusedContainerColor = CyberSurfaceDark
                ),
                shape = RoundedCornerShape(12.dp),
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp)
            )

            Button(
                onClick = {
                    onExecuteCommand(inputCommand)
                },
                enabled = !isExecuting && inputCommand.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary, contentColor = CyberBgDark),
                modifier = Modifier
                    .height(56.dp)
                    .testTag("execute_command_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isExecuting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = CyberBgDark, strokeWidth = 2.dp)
                } else {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Run")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Terminal Log History
        Text(
            text = "Console Output History (${commandLogs.size})",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (commandLogs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Terminal, contentDescription = null, tint = TextMutedDark, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No command output yet. Type a command above to run.", color = TextSecondaryDark, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(commandLogs, key = { it.id }) { log ->
                    CommandLogCardItem(log = log)
                }
            }
        }
    }
}

@Composable
private fun CommandLogCardItem(log: CommandLogEntity) {
    CyberCard(
        borderColor = if (log.exitCode == 0) CyberBorder else CyberRedDanger,
        backgroundColor = Color(0xFF070A12)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$ ${log.command}",
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CyberCyanPrimary,
                modifier = Modifier.weight(1f)
            )

            Surface(
                color = if (log.exitCode == 0) CyberGreenActive.copy(alpha = 0.2f) else CyberRedDanger.copy(alpha = 0.2f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = log.executedVia,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (log.exitCode == 0) CyberGreenActive else CyberRedDanger,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = log.output,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = Color(0xFFCBD5E1)
        )
    }
}
