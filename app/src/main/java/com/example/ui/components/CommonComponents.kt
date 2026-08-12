package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PreflightCheckResult
import com.example.data.model.RiskLevel
import com.example.data.model.ShizukuState
import com.example.ui.theme.*

@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CyberBorder,
    backgroundColor: Color = CyberSurfaceDark,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun ShizukuStatusBadge(state: ShizukuState) {
    val (bgColor, textColor, label, icon) = when (state) {
        ShizukuState.RUNNING_ADB -> Quadruple(
            CyberCyanVariant.copy(alpha = 0.2f),
            CyberCyanPrimary,
            "Shizuku ADB Active",
            Icons.Default.Adb
        )
        ShizukuState.RUNNING_ROOT -> Quadruple(
            CyberPurpleAccent.copy(alpha = 0.2f),
            CyberPurpleAccent,
            "Shizuku SU Root",
            Icons.Default.Security
        )
        ShizukuState.PERMISSION_DENIED -> Quadruple(
            CyberYellowWarning.copy(alpha = 0.2f),
            CyberYellowWarning,
            "Permission Required",
            Icons.Default.Lock
        )
        ShizukuState.NOT_RUNNING -> Quadruple(
            CyberRedDanger.copy(alpha = 0.2f),
            CyberRedDanger,
            "Shizuku Off / Disconnected",
            Icons.Default.PowerOff
        )
        ShizukuState.UNAVAILABLE -> Quadruple(
            CyberRedDanger.copy(alpha = 0.2f),
            CyberRedDanger,
            "Shizuku Not Installed",
            Icons.Default.Error
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(textColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = textColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun RiskBadge(level: RiskLevel) {
    val (color, text) = when (level) {
        RiskLevel.SAFE -> Pair(CyberGreenActive, "SAFE WHITELIST")
        RiskLevel.MODERATE -> Pair(CyberYellowWarning, "MODERATE PATCH")
        RiskLevel.ADVANCED -> Pair(CyberRedDanger, "ADVANCED OVERRIDE")
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CodeBlock(
    title: String,
    code: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF070A12))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyanPrimary,
                    fontFamily = FontFamily.Monospace
                )
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText(title, code)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(28.dp).testTag("copy_code_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy code",
                        tint = TextSecondaryDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = code,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = Color(0xFFE2E8F0),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun PreflightDialog(
    result: PreflightCheckResult,
    onDismiss: () -> Unit,
    onConfirmApply: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (result.isPassed) Icons.Default.VerifiedUser else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (result.isPassed) CyberGreenActive else CyberYellowWarning
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pre-flight Safety Check",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column {
                Text(
                    text = "Safety Score: ${result.score}%",
                    color = if (result.isPassed) CyberGreenActive else CyberYellowWarning,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                result.checks.forEach { check ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (check.isOk) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (check.isOk) CyberGreenActive else CyberRedDanger,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = check.title,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = TextPrimaryDark
                            )
                            Text(
                                text = check.message,
                                fontSize = 11.sp,
                                color = TextSecondaryDark
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmApply,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (result.isPassed) CyberCyanPrimary else CyberYellowWarning,
                    contentColor = CyberBgDark
                ),
                modifier = Modifier.testTag("confirm_apply_button")
            ) {
                Text(
                    text = if (result.isPassed) "Apply Patch Now" else "Apply Anyway (Risk)",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_preflight_button")
            ) {
                Text("Cancel", color = TextSecondaryDark)
            }
        },
        containerColor = CyberSurfaceDark,
        shape = RoundedCornerShape(20.dp)
    )
}
