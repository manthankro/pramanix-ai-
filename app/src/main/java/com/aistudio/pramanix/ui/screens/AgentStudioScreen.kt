package com.aistudio.pramanix.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.pramanix.data.model.*
import com.aistudio.pramanix.data.service.AgentState

@Composable
fun AgentStudioScreen(module: ModuleId, state: AgentState, project: WorkspaceProject?, anyRunning: Boolean, onRun: (String, String) -> Unit, onStop: () -> Unit, onNew: () -> Unit, onSave: (ProjectFile) -> Unit, onConnectRepo: (String) -> Unit, modifier: Modifier = Modifier) {
    var goal by rememberSaveable(module) { mutableStateOf("") }
    var context by rememberSaveable(module) { mutableStateOf("") }
    var repo by rememberSaveable(project?.id, project?.connectedRepo) { mutableStateOf(project?.connectedRepo.orEmpty()) }
    var repoError by remember { mutableStateOf<String?>(null) }
    val androidContext = LocalContext.current
    val scope = rememberCoroutineScope()
    var importing by remember { mutableStateOf(false) }
    var importStatus by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            importing = true; importStatus = null
            try {
                val text = withContext(Dispatchers.IO) {
                    val bytes = androidContext.contentResolver.openInputStream(uri)?.use { input ->
                        val output = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192)
                        while (true) { val n = input.read(buffer); if (n < 0) break; output.write(buffer, 0, n); require(output.size() <= 10 * 1024 * 1024) { "Choose a document smaller than 10 MB." } }
                        output.toByteArray()
                    } ?: error("Unable to open document.")
                    if (bytes.take(4).toByteArray().contentEquals("%PDF".toByteArray())) {
                        PDFBoxResourceLoader.init(androidContext)
                        PDDocument.load(bytes).use { pdf -> require(pdf.numberOfPages <= 100) { "Choose a PDF with at most 100 pages." }; PDFTextStripper().getText(pdf) }
                    } else String(bytes, Charsets.UTF_8)
                }
                require(text.trim().length >= 10 && !text.contains('\u0000')) { "No readable text found. Scanned PDFs need OCR." }
                require(text.length <= 150000) { "Choose a shorter document excerpt." }
                val name = "document-${System.currentTimeMillis()}.txt"
                onSave(ProjectFile(name, text, "text")); importStatus = "Document added to project context."
            } catch(e: Exception) { importStatus = e.message ?: "Unable to read document." }
            finally { importing = false }
        }
    }

    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Text(module.displayName, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = onNew, enabled = !state.running) { Icon(Icons.Default.Add, contentDescription = "New conversation") }
        }
        Text("Big ideas. Thoughtful execution.", style = MaterialTheme.typography.titleLarge)
        Text("Your agent plans, reads project files and public repositories, and creates drafts for your review. Code is never executed.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (module == ModuleId.GITHUB) {
            OutlinedTextField(value = repo, onValueChange = { repo = it; repoError = null }, label = { Text("Public GitHub repository") }, placeholder = { Text("owner/repository") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = { try { onConnectRepo(repo.trim()); repoError = "Repository selected. Run an inspection to read GitHub." } catch(e: Exception) { repoError = e.message } }) { Text("Select repository") }
            repoError?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
        project?.let { p -> AssistChip(onClick = {}, label = { Text("${p.name} · ${p.files.size} source files") }, leadingIcon = { Icon(Icons.Default.Folder, null, modifier = Modifier.size(16.dp)) }) }
        state.conversation.forEach { message ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = if (message.role == "user") MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (message.role == "user") "You" else "Pramanix", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    SelectionContainer { Text(message.content, style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
        if (state.goal.isNotBlank() && state.conversation.none { it.role == "user" && it.content == state.goal }) Text(state.goal, style = MaterialTheme.typography.bodyLarge)
        if (state.running) { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()); Text("Agent is working…", style = MaterialTheme.typography.labelMedium) }
        if (state.activity.isNotEmpty()) {
            Text("Agent activity", style = MaterialTheme.typography.titleMedium)
            state.activity.forEachIndexed { i, step ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(if (step.failed) Icons.Default.ErrorOutline else Icons.Default.CheckCircleOutline, null, tint = if (step.failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Column { Text("${i + 1}. ${step.tool.replace('_', ' ')}", style = MaterialTheme.typography.labelMedium); Text(step.detail, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        state.error?.let { error -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) { Text(error, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onErrorContainer) } }
        state.artifacts.forEach { artifact ->
            var expanded by remember(artifact) { mutableStateOf(false) }
            Card(shape = RoundedCornerShape(14.dp)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(artifact.name, style = MaterialTheme.typography.titleMedium)
                Text("Draft · review before saving", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide" else "Preview") }
                    Button(onClick = { onSave(artifact) }) { Text("Save to project") }
                    IconButton(onClick = { androidContext.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, artifact.name); putExtra(Intent.EXTRA_TEXT, artifact.content) }, "Share artifact")) }) { Icon(Icons.Default.Share, "Share artifact") }
                }
                if (expanded) SelectionContainer { Text(artifact.content, style = MaterialTheme.typography.bodySmall) }
            } }
        }
        OutlinedButton(onClick = { picker.launch(arrayOf("application/pdf", "text/*", "application/json")) }, enabled = !importing) { Icon(Icons.Default.UploadFile, null); Spacer(Modifier.width(8.dp)); Text(if (importing) "Reading document…" else "Add PDF or source text") }
        importStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        OutlinedTextField(value = goal, onValueChange = { if (it.length <= 6000) goal = it }, label = { Text(if (state.conversation.isEmpty()) "What would you like to build or explore?" else "Ask a follow-up") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = context, onValueChange = { if (it.length <= 18000) context = it }, label = { Text("Source text, code, resume, or answer (optional)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        if (anyRunning) OutlinedButton(onClick = onStop, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Stop, null); Spacer(Modifier.width(8.dp)); Text("Stop running agent") }
        else Button(onClick = { onRun(goal, context); goal = "" }, enabled = goal.isNotBlank(), modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("Run agent") }
        Text("Model output can be wrong. Verify source claims and test generated code. PDFs need a text layer; OCR is not included.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
    }
}
