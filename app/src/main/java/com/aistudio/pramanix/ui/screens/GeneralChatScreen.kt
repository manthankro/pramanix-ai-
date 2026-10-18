package com.aistudio.pramanix.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.pramanix.data.model.ChatMessage
import com.aistudio.pramanix.ui.theme.*

@Composable
fun GeneralChatScreen(
    messages: List<ChatMessage>,
    isAnalyzing: Boolean,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var activeMode by remember { mutableStateOf("Viva Mode") }
    var isMicActive by remember { mutableStateOf(false) }

    val modes = listOf("Viva Mode", "Code Audit", "Repo Map", "SRS Synthesis")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceFloor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 90.dp) // Leave space for floating bottom dock
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
            ) {
                // If only 1 message (initial welcome), show the Hero Greeting Stage from design!
                if (messages.size <= 1) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 16.dp)
                        ) {
                            // Signature Sparkle Core
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLow)
                                    .border(1.dp, PrimaryCyan.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Sparkle",
                                    tint = PrimaryCyan,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Gradient Headline "Hello, Manthan"
                            Text(
                                text = "Hello, Manthan",
                                style = TextStyle(
                                    brush = Brush.horizontalGradient(
                                        listOf(PrimaryCyanContainer, PrimaryCyan, SecondaryLavender)
                                    ),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.5).sp
                                )
                            )

                            Text(
                                text = "Ready to defend your project?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextOnSurfaceVariant,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Context Capsule: pramanix-ai-v2 • main
                            Surface(
                                color = SurfaceContainerLow,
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
                                    Icon(
                                        imageVector = Icons.Default.AccountTree,
                                        contentDescription = null,
                                        tint = PrimaryCyan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "pramanix-ai-v2",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = TextOnSurface,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(text = "•", color = OutlineMuted, fontSize = 11.sp)
                                    Text(
                                        text = "main",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = TextOnSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Suggested Architectures Section (Horizontal Rail)
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SUGGESTED ARCHITECTURES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextOnSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Swipe for modules",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OutlineMuted,
                                    fontSize = 10.sp
                                )
                            }

                            val cards = listOf(
                                Triple(
                                    "Start a mock viva",
                                    "Test trade-off defenses & arch questions",
                                    Icons.Default.Shield to PrimaryCyan
                                ),
                                Triple(
                                    "Audit code complexity",
                                    "Inspect time/space bottlenecks & leaks",
                                    Icons.Default.Analytics to SecondaryLavender
                                ),
                                Triple(
                                    "Repo architecture",
                                    "Trace subsystem dependencies & data flow",
                                    Icons.Default.Hub to TertiaryAmber
                                ),
                                Triple(
                                    "Build SRS document",
                                    "Draft IEEE-standard requirements spec",
                                    Icons.Default.Description to PrimaryCyan
                                )
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(cards) { (title, subtitle, iconPair) ->
                                    Surface(
                                        color = SurfaceContainer,
                                        shape = RoundedCornerShape(14.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                                        modifier = Modifier
                                            .width(220.dp)
                                            .height(130.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                onSendMessage("Help me $title for our project: $subtitle")
                                            }
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SurfaceContainerHighest),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = iconPair.first,
                                                    contentDescription = null,
                                                    tint = iconPair.second,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextOnSurface,
                                                    fontSize = 13.sp
                                                )
                                                Text(
                                                    text = subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextOnSurfaceVariant,
                                                    fontSize = 11.sp,
                                                    lineHeight = 15.sp,
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Chat Messages stream
                items(messages) { msg ->
                    val isUser = msg.role == "user"
                    if (isUser) {
                        // User message (Right-aligned conversational plate)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                color = SurfaceContainerHigh,
                                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.widthIn(max = 300.dp)
                            ) {
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextOnSurface,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    } else {
                        // AI turn (Uncontained clean typography on canvas with spark glyph)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SurfaceContainerHigh),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Pramanix Advisor",
                                        tint = PrimaryCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pramanix Advisor",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextOnSurface,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = SurfaceContainerHighest,
                                    shape = RoundedCornerShape(9999.dp)
                                ) {
                                    Text(
                                        text = "Groq LPU",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = PrimaryCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Surface(
                                color = SurfaceContainerLow,
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextOnSurface,
                                    fontSize = 13.sp,
                                    lineHeight = 21.sp,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }

                if (isAnalyzing) {
                    item {
                        Surface(
                            color = SurfaceContainerLow,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = PrimaryCyan,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Pramanix Groq LPU computing...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextOnSurfaceVariant,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Bottom Command Bar (from design)
        Surface(
            color = SurfaceFloor.copy(alpha = 0.95f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = SurfaceContainerHigh,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        // Input line
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                placeholder = {
                                    Text(
                                        text = "Ask Pramanix anything about your project, code or viva...",
                                        color = OutlineMuted,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = TextOnSurface,
                                    unfocusedTextColor = TextOnSurface
                                ),
                                maxLines = 3,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_field")
                            )
                        }

                        // Bottom Actions: Attach, Mode Pill, Mic, Send
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Attach button
                                IconButton(
                                    onClick = { },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceContainer)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Attach file",
                                        tint = TextOnSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                // Mode Selector Pill
                                Surface(
                                    color = SurfaceContainer,
                                    shape = RoundedCornerShape(9999.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9999.dp))
                                        .clickable {
                                            val nextIdx = (modes.indexOf(activeMode) + 1) % modes.size
                                            activeMode = modes[nextIdx]
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryCyan)
                                        )
                                        Text(
                                            text = activeMode,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = TextOnSurface,
                                            fontSize = 11.sp
                                        )
                                        Icon(
                                            imageVector = Icons.Default.UnfoldMore,
                                            contentDescription = null,
                                            tint = TextOnSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Mic Voice Button
                                IconButton(
                                    onClick = { isMicActive = !isMicActive },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isMicActive) ErrorRed.copy(alpha = 0.2f) else SurfaceContainer)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Voice input",
                                        tint = if (isMicActive) ErrorRed else TextOnSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                // Send Dispatch Button (Signature Gradient)
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(SignatureGradient)
                                        .clickable {
                                            if (inputText.isNotBlank() && !isAnalyzing) {
                                                onSendMessage(inputText)
                                                inputText = ""
                                            }
                                        }
                                        .testTag("chat_send_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = "Send",
                                        tint = PrimaryCyanDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Pramanix can make mistakes. Verify critical architecture specifications.",
                    style = MaterialTheme.typography.labelSmall,
                    color = OutlineMuted,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
