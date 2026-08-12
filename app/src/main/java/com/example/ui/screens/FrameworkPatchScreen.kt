package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FrameworkXmlPatchItem
import com.example.data.model.PreflightCheckResult
import com.example.data.model.RiskLevel
import com.example.ui.components.CodeBlock
import com.example.ui.components.CyberCard
import com.example.ui.components.PreflightDialog
import com.example.ui.components.RiskBadge
import com.example.ui.theme.*

@Composable
fun FrameworkPatchScreen(
    patches: List<FrameworkXmlPatchItem>,
    preflightResult: PreflightCheckResult?,
    isExecuting: Boolean,
    onRunPreflight: (FrameworkXmlPatchItem) -> Unit,
    onApplyPatch: (FrameworkXmlPatchItem) -> Unit,
    onClearPreflightResult: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedPatchId by remember { mutableStateOf<String?>(null) }
    var activePreflightPatch by remember { mutableStateOf<FrameworkXmlPatchItem?>(null) }
    var showCustomEditorDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Samsung Services", "Privileged Perms", "Overlay & AppOps")

    val filteredPatches = if (selectedCategory == "All") {
        patches
    } else {
        patches.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBgDark)
            .padding(16.dp)
    ) {
        // Top Banner / Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Framework & XML Patches",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
                Text(
                    text = "Manage system framework permissions without full manual flash",
                    fontSize = 12.sp,
                    color = TextSecondaryDark
                )
            }

            IconButton(
                onClick = { showCustomEditorDialog = true },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberCyanPrimary)
                    .testTag("create_custom_xml_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New XML Patch",
                    tint = CyberBgDark
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Category Filter Pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyanPrimary,
                        selectedLabelColor = CyberBgDark,
                        containerColor = CyberSurfaceDark,
                        labelColor = TextSecondaryDark
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategory == category,
                        borderColor = CyberBorder,
                        selectedBorderColor = CyberCyanPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Patch List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredPatches, key = { it.id }) { patch ->
                PatchItemCard(
                    patch = patch,
                    isExpanded = expandedPatchId == patch.id,
                    isExecuting = isExecuting,
                    onToggleExpand = {
                        expandedPatchId = if (expandedPatchId == patch.id) null else patch.id
                    },
                    onRunPreflight = {
                        activePreflightPatch = patch
                        onRunPreflight(patch)
                    },
                    onApply = {
                        onApplyPatch(patch)
                    }
                )
            }
        }
    }

    // Modal Preflight Result Dialog
    if (preflightResult != null && activePreflightPatch != null) {
        PreflightDialog(
            result = preflightResult,
            onDismiss = {
                onClearPreflightResult()
                activePreflightPatch = null
            },
            onConfirmApply = {
                val p = activePreflightPatch
                onClearPreflightResult()
                activePreflightPatch = null
                if (p != null) {
                    onApplyPatch(p)
                }
            }
        )
    }

    // Modal Custom XML Editor
    if (showCustomEditorDialog) {
        CustomXmlEditorModal(
            onDismiss = { showCustomEditorDialog = false },
            onSave = { newPatch ->
                showCustomEditorDialog = false
                onApplyPatch(newPatch)
            }
        )
    }
}

@Composable
private fun PatchItemCard(
    patch: FrameworkXmlPatchItem,
    isExpanded: Boolean,
    isExecuting: Boolean,
    onToggleExpand: () -> Unit,
    onRunPreflight: () -> Unit,
    onApply: () -> Unit
) {
    CyberCard(
        borderColor = if (patch.isApplied) CyberGreenActive else CyberBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RiskBadge(level = patch.riskLevel)
                    Spacer(modifier = Modifier.width(8.dp))
                    if (patch.isApplied) {
                        Surface(
                            color = CyberGreenActive.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "ACTIVE",
                                color = CyberGreenActive,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = patch.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
                Text(
                    text = patch.targetPath,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberCyanPrimary
                )
            }

            IconButton(onClick = onToggleExpand) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle XML Details",
                    tint = TextSecondaryDark
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = patch.description,
            fontSize = 12.sp,
            color = TextSecondaryDark
        )

        AnimatedVisibility(visible = isExpanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                CodeBlock(
                    title = "XML Definition (${patch.id})",
                    code = patch.xmlContent
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onRunPreflight,
                enabled = !isExecuting,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyanPrimary),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyanPrimary),
                modifier = Modifier
                    .weight(1f)
                    .testTag("preflight_${patch.id}")
            ) {
                Icon(imageVector = Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pre-flight Check", fontSize = 12.sp)
            }

            Button(
                onClick = onApply,
                enabled = !isExecuting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (patch.isApplied) CyberSurfaceVariant else CyberCyanPrimary,
                    contentColor = if (patch.isApplied) TextPrimaryDark else CyberBgDark
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("apply_${patch.id}")
            ) {
                Icon(
                    imageVector = if (patch.isApplied) Icons.Default.Check else Icons.Default.FlashOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (patch.isApplied) "Re-Apply" else "Apply Patch", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CustomXmlEditorModal(
    onDismiss: () -> Unit,
    onSave: (FrameworkXmlPatchItem) -> Unit
) {
    var title by remember { mutableStateOf("Custom Framework XML") }
    var targetPath by remember { mutableStateOf("/system/etc/permissions/custom_feature.xml") }
    var xmlContent by remember {
        mutableStateOf(
            """
                <?xml version="1.0" encoding="utf-8"?>
                <permissions>
                    <feature name="com.custom.device.feature" />
                    <privapp-permissions package="com.custom.app">
                        <permission name="android.permission.WRITE_SECURE_SETTINGS"/>
                    </privapp-permissions>
                </permissions>
            """.trimIndent()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Framework XML Whitelist", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Patch Title") },
                    modifier = Modifier.fillMaxWidth().testTag("custom_xml_title_input")
                )
                OutlinedTextField(
                    value = targetPath,
                    onValueChange = { targetPath = it },
                    label = { Text("Target Path") },
                    modifier = Modifier.fillMaxWidth().testTag("custom_xml_path_input")
                )
                OutlinedTextField(
                    value = xmlContent,
                    onValueChange = { xmlContent = it },
                    label = { Text("XML Content") },
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth().testTag("custom_xml_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val patch = FrameworkXmlPatchItem(
                        id = "custom_${System.currentTimeMillis()}",
                        title = title,
                        targetPath = targetPath,
                        category = "Custom",
                        description = "User-defined custom framework permission XML definition.",
                        xmlContent = xmlContent,
                        isApplied = false,
                        riskLevel = RiskLevel.MODERATE,
                        requiredMinSdk = 26
                    )
                    onSave(patch)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary, contentColor = CyberBgDark),
                modifier = Modifier.testTag("save_custom_xml_button")
            ) {
                Text("Save & Inject", fontWeight = FontWeight.Bold)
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
