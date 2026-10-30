package com.aistudio.pramanix.data.repository

import com.aistudio.pramanix.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class PramanixRepository(context: android.content.Context) {
    private val prefs = context.getSharedPreferences("pramanix_workspace", 0)
    private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
    private fun persist() {
        prefs.edit().putString("projects", json.encodeToString(kotlinx.serialization.builtins.ListSerializer(WorkspaceProject.serializer()), _projects.value)).putString("active", _activeProjectId.value).apply()
    }


    private val initialProject = WorkspaceProject(id = "personal-project", name = "My engineering project", domain = "Engineering", description = "")
    private val _projects = MutableStateFlow(runCatching { json.decodeFromString(kotlinx.serialization.builtins.ListSerializer(WorkspaceProject.serializer()), prefs.getString("projects", "") ?: "") }.getOrNull()?.takeIf { it.isNotEmpty() } ?: listOf(initialProject))
    val projects: StateFlow<List<WorkspaceProject>> = _projects.asStateFlow()

    private val _activeProjectId = MutableStateFlow(prefs.getString("active", null) ?: _projects.value.first().id)
    val activeProjectId: StateFlow<String> = _activeProjectId.asStateFlow()

    // Default Repo Data
    fun selectProject(id: String) {
        _activeProjectId.value = id
        persist()
    }

    fun addProject(project: WorkspaceProject) {
        _projects.value = listOf(project) + _projects.value
        _activeProjectId.value = project.id
        persist()
    }

    fun updateProject(updated: WorkspaceProject) {
        _projects.value = _projects.value.map { if (it.id == updated.id) updated else it }
        persist()
    }

    fun deleteProject(id: String) {
        if (_projects.value.size <= 1) return
        val filtered = _projects.value.filter { it.id != id }
        _projects.value = filtered
        if (_activeProjectId.value == id) {
            _activeProjectId.value = filtered.first().id
        }
        persist()
    }

    fun addTaskToActiveProject(title: String, priority: String, dueDate: String, milestone: String) {
        val current = _projects.value.find { it.id == _activeProjectId.value } ?: return
        val newTask = ProjectTask(
            id = "t-" + UUID.randomUUID().toString().take(6),
            title = title,
            status = "todo",
            priority = priority,
            milestone = milestone,
            dueDate = dueDate,
            progress = 0
        )
        val updated = current.copy(
            tasks = current.tasks + newTask,
            updatedAt = System.currentTimeMillis()
        )
        updateProject(updated)
    }

    fun toggleTaskStatus(taskId: String) {
        val current = _projects.value.find { it.id == _activeProjectId.value } ?: return
        val updatedTasks = current.tasks.map { task ->
            if (task.id == taskId) {
                val nextStatus = when (task.status) {
                    "todo" -> "in_progress"
                    "in_progress" -> "done"
                    "done" -> "todo"
                    else -> "todo"
                }
                val nextProgress = when (nextStatus) {
                    "done" -> 100
                    "in_progress" -> 50
                    else -> 0
                }
                task.copy(status = nextStatus, progress = nextProgress)
            } else task
        }
        updateProject(current.copy(tasks = updatedTasks, updatedAt = System.currentTimeMillis()))
    }

    fun updateTaskProgress(taskId: String, progress: Int) {
        val current = _projects.value.find { it.id == _activeProjectId.value } ?: return
        val updatedTasks = current.tasks.map { task ->
            if (task.id == taskId) {
                val newStatus = if (progress >= 100) "done" else if (progress > 0) "in_progress" else "todo"
                task.copy(progress = progress, status = newStatus)
            } else task
        }
        updateProject(current.copy(tasks = updatedTasks, updatedAt = System.currentTimeMillis()))
    }

    fun deleteTask(taskId: String) {
        val current = _projects.value.find { it.id == _activeProjectId.value } ?: return
        val updatedTasks = current.tasks.filter { it.id != taskId }
        updateProject(current.copy(tasks = updatedTasks, updatedAt = System.currentTimeMillis()))
    }

    fun saveFileToActiveProject(name: String, content: String, language: String) {
        val current = _projects.value.find { it.id == _activeProjectId.value } ?: return
        val exists = current.files.any { it.name == name }
        val updatedFiles = if (exists) {
            current.files.map { if (it.name == name) it.copy(content = content, language = language) else it }
        } else {
            current.files + ProjectFile(name = name, content = content, language = language)
        }
        updateProject(current.copy(files = updatedFiles, updatedAt = System.currentTimeMillis()))
    }

    fun saveNotesToActiveProject(notes: String) {
        val current = _projects.value.find { it.id == _activeProjectId.value } ?: return
        updateProject(current.copy(notes = notes, updatedAt = System.currentTimeMillis()))
    }
}
