package com.aistudio.pramanix.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.pramanix.data.model.ProjectFile
import com.aistudio.pramanix.data.model.ProjectTask
import com.aistudio.pramanix.data.model.WorkspaceProject
import com.aistudio.pramanix.ui.theme.*

@Composable
fun ProjectWorkspaceScreen(
    projects: List<WorkspaceProject>,
    activeProject: WorkspaceProject?,
    onSelectProject: (String) -> Unit,
    onAddTask: (String, String, String, String) -> Unit,
    onToggleTaskStatus: (String) -> Unit,
    onUpdateTaskProgress: (String, Int) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSaveFile: (String, String, String) -> Unit,
    onSaveNotes: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeProject == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active project.", color = TextOnSurfaceVariant)
        }
        return
    }

    var showKanbanModal by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember { mutableStateOf("") }
    var promptInputText by remember { mutableStateOf("") }

    val totalTasks = activeProject.tasks.size
    val doneTasks = activeProject.tasks.count { it.status == "done" }
    val progressPct = if (totalTasks > 0) (doneTasks * 100) / totalTasks else 68

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceFloor)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
        ) {
            // Timeline Audit Label
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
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
                            text = "CAPSTONE SPRINT PIPELINE",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryCyan,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Text(
                        text = "v2.4.1-rc",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = TextOnSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            // User Turn Card
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        color = SurfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Generate my final semester milestone roadmap before the internal panel review in 4 weeks.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextOnSurface,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(top = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("10:42 AM", fontSize = 10.sp, color = TextOutline)
                                Icon(Icons.Default.DoneAll, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }

            // AI Turn: Advisor Synthesis Header
            item {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = PrimaryCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Advisor Synthesis",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextOnSurface
                            )
                            Surface(
                                color = SurfaceContainerHighest,
                                shape = RoundedCornerShape(9999.dp)
                            ) {
                                Text(
                                    text = "Deterministic",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = PrimaryCyan,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "Here is your tailored 4-week Sprint & Defense Roadmap calibrated to your Git commit velocity and department submission guidelines.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextOnSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Interactive Roadmap Card (SurfaceContainerLow #16181D)
            item {
                Surface(
                    color = SurfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Progress Header: Overall Readiness
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.DonutLarge, contentDescription = null, tint = PrimaryCyan, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Overall Readiness",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = TextOnSurface,
                                        fontSize = 13.sp
                                    )
                                }
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$progressPct",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryCyan
                                    )
                                    Text("%", color = TextOnSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(bottom = 2.dp))
                                }
                            }

                            // Thin Gradient Progress Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(SurfaceContainerHighest)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressPct / 100f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(9999.dp))
                                        .background(SignatureGradient)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Velocity: 42 commits/wk", fontSize = 10.sp, color = TextOutline, fontFamily = FontFamily.Monospace)
                                Text("Target: 100% Viva Ready", fontSize = 10.sp, color = TextOutline, fontFamily = FontFamily.Monospace)
                            }
                        }

                        // 4-Milestone Vertical Timeline
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Milestone 1: Subsystem Benchmarking (Completed)
                            MilestoneItem(
                                milestoneIndex = 1,
                                title = "Milestone 1: Subsystem Benchmarking",
                                statusLabel = "Completed",
                                statusColor = PrimaryCyan,
                                description = "Completed Feb 14 · Latency p99 < 80ms under 4.5k concurrent worker stress.",
                                icon = Icons.Default.CheckCircle,
                                tag = "commit #8f3b20e",
                                subtag = "Verified by advisor"
                            )

                            // Milestone 2: Distributed Lock & Failover (In Progress)
                            MilestoneItem(
                                milestoneIndex = 2,
                                title = "Milestone 2: Distributed Lock & Failover",
                                statusLabel = "In Progress",
                                statusColor = TertiaryAmber,
                                description = "Due in 4 days · 2 open blockers detected in consensus engine.",
                                icon = Icons.Default.Sync,
                                blockers = listOf("Raft election timeout test (Split-brain)", "Redis cluster sentinel sync (P1)")
                            )

                            // Milestone 3: End-to-End Integration & Load Testing
                            MilestoneItem(
                                milestoneIndex = 3,
                                title = "Milestone 3: End-to-End Integration & Load Testing",
                                statusLabel = "Upcoming",
                                statusColor = TextOnSurfaceVariant,
                                description = "Due March 2 · Full synthetic payload replay against orchestrator cluster.",
                                icon = Icons.Default.LockClock
                            )

                            // Milestone 4: Formal Viva Defense & Panel Presentation
                            MilestoneItem(
                                milestoneIndex = 4,
                                title = "Milestone 4: Formal Viva Defense & Panel Presentation",
                                statusLabel = "Final Stage",
                                statusColor = SecondaryLavender,
                                description = "Target March 18 · Internal evaluation board & live architecture walk-through.",
                                icon = Icons.Default.School
                            )
                        }

                        // Visual Milestone Distribution Mini-Chart (Canvas curve)
                        Surface(
                            color = SurfaceContainerLowest,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "SPRINT READINESS PROJECTION",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        color = TextOutline,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "+12% Velocity Margin",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        color = PrimaryCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Canvas(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                                    val w = size.width
                                    val h = size.height

                                    val path = Path().apply {
                                        moveTo(0f, h * 0.8f)
                                        cubicTo(
                                            w * 0.3f, h * 0.7f,
                                            w * 0.6f, h * 0.4f,
                                            w, h * 0.1f
                                        )
                                    }

                                    drawPath(
                                        path = path,
                                        brush = SignatureGradient,
                                        style = Stroke(width = 3.dp.toPx())
                                    )

                                    drawCircle(
                                        color = PrimaryCyan,
                                        radius = 4.dp.toPx(),
                                        center = Offset(w * 0.35f, h * 0.65f)
                                    )
                                    drawCircle(
                                        color = SecondaryLavender,
                                        radius = 4.dp.toPx(),
                                        center = Offset(w * 0.75f, h * 0.25f)
                                    )
                                }
                            }
                        }

                        // Card Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showKanbanModal = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_kanban_btn")
                            ) {
                                Icon(Icons.Default.ViewKanban, contentDescription = null, tint = PrimaryCyanDark, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Kanban Canvas", color = PrimaryCyanDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = { },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = TextOnSurfaceVariant, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export SRS / PDF", color = TextOnSurface, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Action Chips below card
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val chips = listOf(
                        "Simulate Viva for Milestone 2" to (Icons.Default.Psychology to TertiaryAmber),
                        "Export Jira / Linear Sync" to (Icons.Default.SyncAlt to PrimaryCyan),
                        "Add Advisor Feedback" to (Icons.Default.RateReview to SecondaryLavender)
                    )
                    items(chips) { (label, iconTuple) ->
                        Surface(
                            color = SurfaceContainerLow,
                            shape = RoundedCornerShape(9999.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.clickable { }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(iconTuple.first, contentDescription = null, tint = iconTuple.second, modifier = Modifier.size(14.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall, color = TextOnSurface, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Active Rubric Context Pill
            item {
                Surface(
                    color = SurfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(SecondaryLavender))
                            Text(
                                text = "Active Rubric: IEEE Final Year Project Quality Standard (rev. 2024)",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextOnSurfaceVariant,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "Modify",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryCyan,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { }
                        )
                    }
                }
            }
        }

        // Bottom Input Dock
        Surface(
            color = SurfaceFloor.copy(alpha = 0.95f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Surface(
                color = SurfaceContainerLow,
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.AddLink, contentDescription = null, tint = TextOnSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                    TextField(
                        value = promptInputText,
                        onValueChange = { promptInputText = it },
                        placeholder = { Text("Ask advisor to adjust deadlines, add rubric criteria...", color = OutlineMuted, fontSize = 12.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = TextOnSurface,
                            unfocusedTextColor = TextOnSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = TextOnSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SignatureGradient)
                            .clickable {
                                if (promptInputText.isNotBlank()) {
                                    onAddTask(promptInputText, "high", "2026-11-20", "M2: Subsystems")
                                    promptInputText = ""
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Send", tint = PrimaryCyanDark, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    // Interactive Kanban Canvas Modal
    if (showKanbanModal) {
        AlertDialog(
            onDismissRequest = { showKanbanModal = false },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(16.dp),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Milestone Kanban Canvas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextOnSurface)
                    IconButton(onClick = { showAddTaskDialog = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Add Task", tint = PrimaryCyan)
                    }
                }
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)
                ) {
                    items(activeProject.tasks) { task ->
                        val isDone = task.status == "done"
                        Surface(
                            color = SurfaceContainerLow,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Checkbox(
                                        checked = isDone,
                                        onCheckedChange = { onToggleTaskStatus(task.id) },
                                        colors = CheckboxDefaults.colors(checkedColor = PrimaryCyan, uncheckedColor = TextOutline)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(task.title, style = MaterialTheme.typography.bodySmall, color = if (isDone) TextOutline else TextOnSurface)
                                        task.milestone?.let { Text(it, fontSize = 9.sp, color = PrimaryCyan) }
                                    }
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = TextOutline, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showKanbanModal = false }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan)) {
                    Text("Close Canvas", color = PrimaryCyanDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            containerColor = SurfaceContainerLow,
            title = { Text("Add Milestone Task", color = TextOnSurface) },
            text = {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    label = { Text("Task Description") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryCyan,
                        unfocusedBorderColor = OutlineVariant,
                        focusedTextColor = TextOnSurface,
                        unfocusedTextColor = TextOnSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            onAddTask(newTaskTitle, "high", "2026-11-25", "M2: Subsystems")
                            newTaskTitle = ""
                            showAddTaskDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan)
                ) {
                    Text("Add", color = PrimaryCyanDark, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Cancel", color = TextOnSurfaceVariant)
                }
            }
        )
    }
}

@Composable
fun MilestoneItem(
    milestoneIndex: Int,
    title: String,
    statusLabel: String,
    statusColor: Color,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String? = null,
    subtag: String? = null,
    blockers: List<String> = emptyList()
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left Node Icon
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(SurfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(18.dp)
            )
        }

        // Right Content Card
        Surface(
            color = SurfaceContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextOnSurface,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = SurfaceContainerHighest,
                        shape = RoundedCornerShape(9999.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextOnSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )

                tag?.let { t ->
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SurfaceContainerLowest,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(t, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = SecondaryLavender, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                        }
                        subtag?.let { st ->
                            Text(st, fontSize = 10.sp, color = TextOutline)
                        }
                    }
                }

                if (blockers.isNotEmpty()) {
                    Surface(
                        color = SurfaceContainerLowest,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            blockers.forEach { b ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(b, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = TextOnSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
