package com.aistudio.pramanix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.pramanix.data.service.GroqApiService
import com.aistudio.pramanix.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun GroqSettingsDialog(
    initialApiKey: String,
    initialModel: String,
    groqService: GroqApiService,
    onSave: (apiKey: String, model: String) -> Unit,
    onDismiss: () -> Unit
) {
    var apiKey by remember { mutableStateOf(initialApiKey) }
    var selectedModel by remember { mutableStateOf(initialModel) }
    var showPassword by remember { mutableStateOf(false) }
    var testStatus by remember { mutableStateOf<String?>(null) }
    var isTesting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(AccentEmerald.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Groq LPU",
                        tint = AccentEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Groq AI LPU Configuration",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Ultra-low latency inference (~180ms) for Pramanix",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentCyan
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Enter your Groq API key to power live oral viva examinations, AST code auditing, and SRS generation with real-time reasoning.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        testStatus = null
                    },
                    label = { Text("Groq API Key (gsk_...)") },
                    leadingIcon = {
                        Icon(Icons.Default.Key, contentDescription = null, tint = AccentEmerald)
                    },
                    trailingIcon = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(if (showPassword) "Hide" else "Show", fontSize = 11.sp, color = AccentCyan)
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentEmerald,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("groq_api_key_input")
                )

                Text(
                    text = "Select High-Speed Model",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                val models = listOf(
                    GroqApiService.DEFAULT_MODEL to "Llama 3.3 70B (Versatile & Deep)",
                    GroqApiService.FAST_MODEL to "Llama 3.1 8B (Ultra Fast ~120ms)"
                )

                models.forEach { (modelId, label) ->
                    val isSelected = selectedModel == modelId
                    Surface(
                        color = if (isSelected) SurfaceDarkElevated else SurfaceDarkSubtle,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) AccentEmerald else BorderDark
                        ),
                        onClick = { selectedModel = modelId },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedModel = modelId },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentEmerald)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) TextPrimary else TextSecondary
                                )
                                Text(
                                    text = modelId,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Test Connection Button
                OutlinedButton(
                    onClick = {
                        if (apiKey.isBlank()) {
                            testStatus = "Please enter an API key first"
                            return@OutlinedButton
                        }
                        isTesting = true
                        testStatus = null
                        scope.launch {
                            val res = groqService.testConnection(apiKey)
                            isTesting = false
                            testStatus = res.fold(
                                onSuccess = { latency -> "✅ Connected to Groq LPUs! Latency: ${latency}ms" },
                                onFailure = { "❌ Connection failed: ${it.localizedMessage}" }
                            )
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isTesting && apiKey.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = AccentEmerald, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pinging Groq LPUs...", fontSize = 12.sp)
                    } else {
                        Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp), tint = AccentEmerald)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Live Groq Connection", fontSize = 12.sp, color = TextPrimary)
                    }
                }

                testStatus?.let { status ->
                    val isSuccess = status.startsWith("✅")
                    Surface(
                        color = if (isSuccess) AccentEmerald.copy(alpha = 0.15f) else AccentRose.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = status,
                            color = if (isSuccess) AccentEmerald else AccentRose,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(apiKey, selectedModel)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("groq_save_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save & Activate", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
