package com.aistudio.pramanix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.pramanix.data.model.ModuleId
import com.aistudio.pramanix.ui.theme.*

fun getModuleIcon(module: ModuleId): ImageVector {
    return when (module) {
        ModuleId.AGENT -> Icons.Default.AutoAwesome
        ModuleId.CHAT -> Icons.Default.ChatBubbleOutline
        ModuleId.VIVA -> Icons.Default.RecordVoiceOver
        ModuleId.CODING -> Icons.Default.Terminal
        ModuleId.WORKSPACE -> Icons.Default.Schema
        ModuleId.GITHUB -> Icons.Default.AccountTree
        ModuleId.BUILDER -> Icons.Default.Description
        ModuleId.TUTOR -> Icons.Default.School
        ModuleId.NOTES -> Icons.Default.MenuBook
        ModuleId.RESEARCH -> Icons.Default.Analytics
        ModuleId.CAREER -> Icons.Default.WorkOutline
    }
}

@Composable
fun PramanixDrawerContent(
    currentModule: ModuleId,
    onSelectModule: (ModuleId) -> Unit,
    activeProjectName: String?,
    onCloseDrawer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    ModalDrawerSheet(
        drawerContainerColor = SurfaceContainerLowest,
        drawerContentColor = TextOnSurface,
        modifier = modifier.widthIn(max = 310.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Header: Pramanix + close icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terminal,
                            contentDescription = "Pramanix Terminal",
                            tint = PrimaryCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Pramanix",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextOnSurface
                    )
                }

                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Drawer",
                        tint = TextOnSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // New Session Button (⌘K)
            Surface(
                color = SurfaceContainer,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectModule(ModuleId.CHAT) }
                    .testTag("nav_new_session_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = PrimaryCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "New session",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TextOnSurface,
                            fontSize = 13.sp
                        )
                    }
                    Surface(
                        color = SurfaceContainerHighest,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "⌘K",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextOnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Navigation Section: Architecture Modes
            Text(
                text = "ARCHITECTURE MODES",
                style = MaterialTheme.typography.labelSmall,
                color = TextOutline,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            val primaryModes = listOf(
                ModuleId.AGENT,
                ModuleId.CHAT,
                ModuleId.VIVA,
                ModuleId.CODING,
                ModuleId.WORKSPACE,
                ModuleId.GITHUB,
                ModuleId.BUILDER,
                ModuleId.TUTOR,
                ModuleId.RESEARCH,
                ModuleId.NOTES,
                ModuleId.CAREER
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(primaryModes) { module ->
                    val isSelected = module == currentModule
                    Surface(
                        color = if (isSelected) SurfaceContainer else Color.Transparent,
                        shape = RoundedCornerShape(8.dp),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, PrimaryCyan.copy(alpha = 0.35f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectModule(module) }
                            .testTag("nav_${module.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = getModuleIcon(module),
                                contentDescription = module.displayName,
                                tint = if (isSelected) PrimaryCyan else TextOnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = module.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) TextOnSurface else TextOnSurfaceVariant,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryCyan)
                                )
                            }
                        }
                    }
                }

                // Recent Audits Section
                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "RECENT AUDITS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextOutline,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                    )
                }

                val recentAudits = listOf(
                    "Raft Consensus Viva Prep" to "Distributed Systems · 2h ago",
                    "Kafka Partition Key Skew" to "Event Pipelines · Yesterday",
                    "FastAPI OAuth2 Token Lifecycle" to "Security Audit · 3d ago"
                )

                items(recentAudits) { (title, subtitle) ->
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectModule(ModuleId.CODING) }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = TextOnSurface,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextOutline,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Footer: Connected repository badge
            Surface(
                color = SurfaceContainerLow,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Commit,
                            contentDescription = null,
                            tint = TertiaryAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "pramanix-ai · main",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = TextOnSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(PrimaryCyan)
                    )
                }
            }
        }
    }
}
