package com.aistudio.pramanix.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.pramanix.data.model.ModuleId
import com.aistudio.pramanix.data.service.AgentState
import com.aistudio.pramanix.ui.components.*
import com.aistudio.pramanix.ui.viewmodel.PramanixViewModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(viewModel: PramanixViewModel = viewModel(), modifier: Modifier = Modifier) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val module by viewModel.currentModule.collectAsState()
    val active by viewModel.isGroqActive.collectAsState()
    val model by viewModel.currentGroqModel.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val project by viewModel.activeProject.collectAsState()
    val states by viewModel.agentStates.collectAsState()
    var settings by remember { mutableStateOf(false) }
    var newProject by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("") }
    BackHandler(drawer.isOpen || module != ModuleId.AGENT) { if (drawer.isOpen) scope.launch { drawer.close() } else viewModel.selectModule(ModuleId.AGENT) }
    if (settings) GroqSettingsDialog(initialApiKey = viewModel.groqService.getApiKey(), initialModel = model, groqService = viewModel.groqService, onSave = { key, selected -> viewModel.saveGroqSettings(key, selected); scope.launch { snackbar.showSnackbar("Settings saved. Test connection to verify model access.") } }, onDismiss = { settings = false })
    if (newProject) AlertDialog(onDismissRequest = { newProject = false }, title = { Text("New engineering project") }, text = { OutlinedTextField(value = projectName, onValueChange = { projectName = it }, label = { Text("Project name") }) }, confirmButton = { TextButton(onClick = { viewModel.createProject(projectName); newProject = false; projectName = "" }, enabled = projectName.isNotBlank()) { Text("Create") } }, dismissButton = { TextButton(onClick = { newProject = false }) { Text("Cancel") } })
    ModalNavigationDrawer(drawerState = drawer, drawerContent = { PramanixDrawerContent(module, { viewModel.selectModule(it); scope.launch { drawer.close() } }, project?.name) }) {
        Scaffold(topBar = { PramanixHeader(currentModule = module, activeProjectName = project?.name, isGroqActive = active, onOpenGroqSettings = { settings = true }, onOpenNav = { scope.launch { drawer.open() } }, onDownloadZip = { val repo = project?.connectedRepo.orEmpty(); if (repo.matches(Regex("[\\w.-]+/[\\w.-]+"))) context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/$repo/archive/HEAD.zip"))) }) }, snackbarHost = { SnackbarHost(snackbar) }, floatingActionButton = { if (module == ModuleId.WORKSPACE) FloatingActionButton(onClick = { newProject = true }) { Icon(Icons.Default.Add, "New project") } }, modifier = modifier.fillMaxSize()) { padding ->
            if (module == ModuleId.WORKSPACE) ProjectWorkspaceScreen(projects = projects, activeProject = project, onSelectProject = viewModel::selectProject, onAddTask = viewModel::addTask, onToggleTaskStatus = viewModel::toggleTaskStatus, onUpdateTaskProgress = viewModel::updateTaskProgress, onDeleteTask = viewModel::deleteTask, onSaveFile = viewModel::saveFile, onSaveNotes = viewModel::saveNotes, modifier = Modifier.padding(padding))
            else AgentStudioScreen(module = module, state = states[module.name] ?: AgentState(), project = project, anyRunning = states.values.any { it.running }, onRun = viewModel::runAgent, onStop = viewModel::stopAgent, onNew = viewModel::newConversation, onSave = { file -> viewModel.saveFile(file.name, file.content, file.language); scope.launch { snackbar.showSnackbar("${file.name} saved to project") } }, onConnectRepo = viewModel::connectRepo, modifier = Modifier.padding(padding))
        }
    }
}
