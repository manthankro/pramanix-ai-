package com.aistudio.pramanix.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aistudio.pramanix.data.model.*
import com.aistudio.pramanix.data.repository.PramanixRepository
import com.aistudio.pramanix.data.service.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.util.UUID

class PramanixViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = PramanixViewModel(application) as T
        }
    }
    private val repository = PramanixRepository(application)
    val groqService = GroqApiService(application)
    private val engine = AgentEngine(groqService)
    private val prefs = application.getSharedPreferences("pramanix_agent_runs", 0)
    private val json = Json { ignoreUnknownKeys = true }
    private val _currentModule = MutableStateFlow(ModuleId.AGENT)
    val currentModule = _currentModule.asStateFlow()
    val projects = repository.projects
    val activeProjectId = repository.activeProjectId
    val activeProject = combine(projects, activeProjectId) { list, id -> list.find { it.id == id } ?: list.firstOrNull() }.stateIn(viewModelScope, SharingStarted.Eagerly, projects.value.firstOrNull())
    private val _isGroqActive = MutableStateFlow(groqService.isConfigured())
    val isGroqActive = _isGroqActive.asStateFlow()
    private val _currentGroqModel = MutableStateFlow(groqService.getSelectedModel())
    val currentGroqModel = _currentGroqModel.asStateFlow()
    private val restored = runCatching { json.decodeFromString<Map<String, AgentState>>(prefs.getString("runs", "{}") ?: "{}") }.getOrDefault(emptyMap()).mapValues { (_, s) -> if (s.running) s.copy(running = false, error = "Run interrupted. Start again to continue.") else s }
    private val _agentStates = MutableStateFlow(restored)
    val agentStates = _agentStates.asStateFlow()
    private var agentJob: Job? = null
    private var runningModule: ModuleId? = null

    private fun update(module: ModuleId, state: AgentState) {
        _agentStates.value = _agentStates.value + (module.name to state)
        // Only persist completed snapshots. Never persist API keys in run state.
        if (!state.running) prefs.edit().putString("runs", json.encodeToString(_agentStates.value)).apply()
    }
    fun runAgent(goal: String, context: String) {
        if (goal.isBlank() || agentJob?.isActive == true) return
        val module = _currentModule.value
        val previous = _agentStates.value[module.name]?.conversation.orEmpty()
        val prompt = goal.trim() + if (context.isNotBlank()) "\n\nUSER-SUPPLIED CONTEXT:\n${context.trim()}" else ""
        if (prompt.length > 24000) { update(module, AgentState(goal = goal, error = "Keep your goal and context under 24,000 characters.")); return }
        runningModule = module
        agentJob = viewModelScope.launch {
            try { engine.execute(module, prompt, activeProject.value, previous) { update(module, it) } }
            catch (e: CancellationException) {
                update(module, (_agentStates.value[module.name] ?: AgentState(goal = goal)).copy(running = false, error = "Run stopped. Completed drafts remain available."))
                throw e
            } catch (e: Exception) {
                update(module, (_agentStates.value[module.name] ?: AgentState(goal = goal)).copy(running = false, error = e.message ?: "Unable to complete the run."))
            } finally { runningModule = null }
        }
    }
    fun stopAgent() { agentJob?.cancel() }
    fun newConversation() { if (runningModule != _currentModule.value) update(_currentModule.value, AgentState()) }
    fun saveGroqSettings(apiKey: String, model: String) { groqService.setApiKey(apiKey); groqService.setSelectedModel(model); _isGroqActive.value = groqService.isConfigured(); _currentGroqModel.value = model }
    fun selectModule(module: ModuleId) { _currentModule.value = module }
    fun selectProject(id: String) { repository.selectProject(id) }
    fun createProject(name: String) {
        if (name.isBlank()) return
        repository.addProject(WorkspaceProject(id = UUID.randomUUID().toString(), name = name.trim(), domain = "Engineering", description = ""))
    }
    fun addTask(title: String, priority: String, dueDate: String, milestone: String) { repository.addTaskToActiveProject(title, priority, dueDate, milestone) }
    fun toggleTaskStatus(taskId: String) { repository.toggleTaskStatus(taskId) }
    fun updateTaskProgress(taskId: String, progress: Int) { repository.updateTaskProgress(taskId, progress) }
    fun deleteTask(taskId: String) { repository.deleteTask(taskId) }
    fun saveFile(name: String, content: String, language: String) { repository.saveFileToActiveProject(name, content, language) }
    fun saveNotes(notes: String) { repository.saveNotesToActiveProject(notes) }
    fun connectRepo(repo: String) {
        val current = activeProject.value ?: return
        require(repo.matches(Regex("[\\w.-]+/[\\w.-]+"))) { "Use owner/repository for a public GitHub repository." }
        repository.updateProject(current.copy(connectedRepo = repo))
    }
}
