package com.aistudio.pramanix.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.pramanix.ui.theme.*

@Composable
fun CodingAssistantScreen(
    analysisResult: String?,
    isAnalyzing: Boolean,
    onAnalyzeCode: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager: ClipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }
    var isTestsExpanded by remember { mutableStateOf(false) }
    var activeMode by remember { mutableStateOf("Deep Audit") }

    var codeSnippet by remember {
        mutableStateOf(
            """# Refactored with monotonic fencing token
async def acquire_fenced_lock(redis_pool, key, ttl=5000):
    token = await redis_pool.eval(ACQUIRE_SCRIPT, keys=[key], args=[ttl])
    if not token: 
        raise LockAcquisitionTimeout()
    return FencedLockContext(key=key, fence_id=token)"""
        )
    }

    var userQueryText by remember {
        mutableStateOf("Can you review my distributed lock implementation? I'm worried about race conditions when Redis nodes failover.")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceFloor)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp)
        ) {
            // Live Session Context Header Chip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = SurfaceContainer,
                        shape = RoundedCornerShape(9999.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder)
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
                                text = "LIVE SESSION · DISTRIBUTED SYSTEMS AUDIT",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextOnSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "v2.4",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // User Message (Right-aligned conversational plate with attached snippet metadata)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        color = SurfaceContainerHigh,
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.widthIn(max = 330.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Attached file badge
                            Surface(
                                color = SurfaceContainerLowest.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DataObject,
                                        contentDescription = null,
                                        tint = PrimaryCyan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "main.py · Distributed Lock Handler",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = TextOnSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Text(
                                text = userQueryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextOnSurface,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )

                            Text(
                                text = "14:22 UTC",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextOutline,
                                fontSize = 9.sp,
                                modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            // AI Turn: Pramanix Advisor Header with verified badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(SurfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "P",
                                fontWeight = FontWeight.Black,
                                color = PrimaryCyan,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pramanix Advisor",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextOnSurface
                        )
                    }

                    Surface(
                        color = SurfaceContainer,
                        shape = RoundedCornerShape(9999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = PrimaryCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "AST COMPLEXITY AUDITED",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = TextOnSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Lead-in explanation text
            item {
                Text(
                    text = "Your instinct is accurate. In asynchronous primary-replica architectures, standard Redis key-ttl assertions leave uncommitted windows during split-brain promotion.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextOnSurface,
                    fontSize = 13.sp,
                    lineHeight = 21.sp
                )
            }

            // Stat Chips Row (Horizontal strip)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Time Complexity
                    Surface(
                        color = SurfaceContainerLow,
                        shape = RoundedCornerShape(9999.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = TextOnSurfaceVariant, modifier = Modifier.size(14.dp))
                            Text("Time: ", style = MaterialTheme.typography.labelSmall, color = TextOnSurfaceVariant, fontSize = 11.sp)
                            Text("O(1) amortized", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = TextOnSurface, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    // Space Complexity
                    Surface(
                        color = SurfaceContainerLow,
                        shape = RoundedCornerShape(9999.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Memory, contentDescription = null, tint = TextOnSurfaceVariant, modifier = Modifier.size(14.dp))
                            Text("Space: ", style = MaterialTheme.typography.labelSmall, color = TextOnSurfaceVariant, fontSize = 11.sp)
                            Text("O(N) client-side", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = TextOnSurface, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    // Risk Badge
                    Surface(
                        color = TertiaryAmber.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(9999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = TertiaryAmber, modifier = Modifier.size(14.dp))
                            Text("Risk: Split-Brain", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = TertiaryAmber, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Critical Findings Card
            item {
                Surface(
                    color = SurfaceContainerLow,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 5.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(TertiaryAmber)
                        )
                        Text(
                            text = "Potential dual-master split-brain during node failover before replica acknowledges the replication stream. We must inject a monotonic fencing token and enforce server-side atomic script validation.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextOnSurface,
                            fontSize = 12.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            // Syntax-Highlighted Code Block
            item {
                Surface(
                    color = SurfaceContainerLowest,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Top bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceContainerLow)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(OutlineVariant))
                                Text(
                                    text = "python · atomic_lock.py",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = TextOnSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable {
                                        clipboardManager.setText(AnnotatedString(codeSnippet))
                                        isCopied = true
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy code",
                                    tint = if (isCopied) AccentEmerald else TextOnSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isCopied) "Copied!" else "Copy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCopied) AccentEmerald else TextOnSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Code content
                        Text(
                            text = codeSnippet,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextOnSurface,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Action: Open in Code Canvas
            item {
                Surface(
                    color = SurfaceContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onAnalyzeCode(codeSnippet, "complexity") }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceContainerHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ViewKanban, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("Open in Code Canvas", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextOnSurface, fontSize = 13.sp)
                                Text("Inspect full AST diff and side-by-side AST trace", style = MaterialTheme.typography.labelSmall, color = TextOnSurfaceVariant, fontSize = 10.sp)
                            }
                        }
                        Icon(Icons.Default.ArrowOutward, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Collapsible Unit Tests Accordion
            item {
                Surface(
                    color = SurfaceContainerLow,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isTestsExpanded = !isTestsExpanded }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Generated 4 PyTest Unit Tests",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextOnSurface,
                                    fontSize = 13.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    color = SurfaceContainer,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text("Mocked", fontSize = 9.sp, color = TextOnSurfaceVariant, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                Icon(
                                    imageVector = if (isTestsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = TextOnSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = isTestsExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceContainerLowest.copy(alpha = 0.5f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val testCases = listOf(
                                    "test_monotonic_fence_increment",
                                    "test_split_brain_secondary_rejection",
                                    "test_stale_token_write_hazard",
                                    "test_ttl_auto_expiration_cleanup"
                                )
                                testCases.forEach { tc ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(tc, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = TextOnSurface)
                                        Text("PASSED", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PrimaryCyan, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Real-time Groq dynamic analysis result if triggered
            analysisResult?.let { res ->
                item {
                    Surface(
                        color = SurfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Bolt, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(16.dp))
                                Text("Groq AST Audit Output", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryCyan)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = res,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextOnSurface,
                                fontSize = 12.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }

        // Bottom Docked Mode Selector & Input Bar
        Surface(
            color = SurfaceFloor.copy(alpha = 0.95f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Mode selector pills
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Viva Prep" to Icons.Default.Psychology, "Deep Audit" to Icons.Default.Terminal, "Roadmap" to Icons.Default.Route).forEach { (mode, icon) ->
                        val isSelected = activeMode == mode
                        Surface(
                            color = if (isSelected) SurfaceContainerHigh else SurfaceContainer,
                            shape = RoundedCornerShape(9999.dp),
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, PrimaryCyan.copy(alpha = 0.4f)) else null,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .clickable {
                                    activeMode = mode
                                    if (mode == "Deep Audit") onAnalyzeCode(codeSnippet, "complexity")
                                    if (mode == "Viva Prep") onAnalyzeCode(codeSnippet, "bugs")
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = if (isSelected) PrimaryCyan else TextOnSurfaceVariant, modifier = Modifier.size(13.dp))
                                Text(mode, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) PrimaryCyan else TextOnSurfaceVariant)
                            }
                        }
                    }
                }

                // Input field
                Surface(
                    color = SurfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, tint = TextOnSurfaceVariant, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        TextField(
                            value = userQueryText,
                            onValueChange = { userQueryText = it },
                            placeholder = { Text("Ask a follow-up or challenge implementation...", color = OutlineMuted, fontSize = 12.sp) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = TextOnSurface,
                                unfocusedTextColor = TextOnSurface
                            ),
                            maxLines = 2,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(PrimaryCyanContainer)
                                .clickable { onAnalyzeCode(codeSnippet, "complexity") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Send", tint = PrimaryCyanDark, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
