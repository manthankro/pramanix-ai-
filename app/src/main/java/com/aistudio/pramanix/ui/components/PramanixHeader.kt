package com.aistudio.pramanix.ui.components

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.pramanix.data.model.ModuleId
import com.aistudio.pramanix.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PramanixHeader(
    currentModule: ModuleId,
    activeProjectName: String? = null,
    isGroqActive: Boolean = false,
    onOpenGroqSettings: () -> Unit = {},
    onOpenNav: () -> Unit,
    onDownloadZip: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            // Center Session Mode Pill
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = SurfaceContainerLow,
                    shape = RoundedCornerShape(9999.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(9999.dp))
                        .clickable { onOpenNav() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(PrimaryCyan)
                        )
                        Text(
                            text = when (currentModule) {
                                ModuleId.AGENT -> "Agent Studio"
                                ModuleId.CHAT -> "Chat Session"
                                ModuleId.VIVA -> "Viva Defense"
                                ModuleId.CODING -> "Code Audit"
                                ModuleId.WORKSPACE -> "Project Planner"
                                ModuleId.GITHUB -> "Repo Intelligence"
                                ModuleId.BUILDER -> "Project Builder"
                                ModuleId.TUTOR -> "Engineering Tutor"
                                ModuleId.NOTES -> "Notes Assistant"
                                ModuleId.RESEARCH -> "Research Assistant"
                                ModuleId.CAREER -> "Career Prep"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = TextOnSurface,
                            fontSize = 12.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Switch module",
                            tint = TextOnSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onOpenNav,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("nav_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Navigation Menu",
                    tint = TextOnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        actions = {
            // Groq LPU Pill
            FilledTonalButton(
                onClick = onOpenGroqSettings,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isGroqActive) PrimaryCyanContainer.copy(alpha = 0.2f) else TertiaryAmber.copy(alpha = 0.2f),
                    contentColor = if (isGroqActive) PrimaryCyan else TertiaryAmber
                ),
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 3.dp),
                shape = RoundedCornerShape(9999.dp),
                modifier = Modifier
                    .padding(end = 4.dp)
                    .testTag("groq_header_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Groq LPU",
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = if (isGroqActive) "Key saved" else "Connect AI",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // User Profile Avatar with ring
            Box(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SurfaceContainerHigh)
                    .border(1.dp, OutlineVariant.copy(alpha = 0.5f), CircleShape)
                    .clickable { onOpenNav() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCyan,
                    fontSize = 13.sp
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = SurfaceFloor.copy(alpha = 0.95f),
            titleContentColor = TextOnSurface
        ),
        modifier = modifier
    )
}
