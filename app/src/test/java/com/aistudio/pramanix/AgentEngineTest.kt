package com.aistudio.pramanix

import com.aistudio.pramanix.data.service.AgentEngine
import com.aistudio.pramanix.data.service.AgentState
import com.aistudio.pramanix.data.model.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AgentEngineTest {
    private val project = WorkspaceProject("p", "Test", "Engineering", "", files = listOf(ProjectFile("source.md", "Use PostgreSQL", "markdown")))
    @Test fun plansReadsDraftsAndFinishes() = runBlocking {
        val actions = listOf("""{"action":"plan","steps":["Read context","Write spec"]}""", """{"action":"workspace_read","name":"source.md"}""", """{"action":"artifact","name":"SRS.md","content":"# PostgreSQL system"}""", """{"action":"finish","answer":"Based on source.md, use PostgreSQL."}""")
        var calls = 0
        val engine = AgentEngine(null) { _, history ->
            if (calls == 2) assertTrue(history.any { it.second.contains("Use PostgreSQL") })
            actions[calls++]
        }
        val result = engine.execute(ModuleId.BUILDER, "Design a project", project, emptyList()) {}
        assertFalse(result.running); assertEquals(3, result.activity.size); assertEquals("SRS.md", result.artifacts.first().name); assertEquals(2, result.conversation.size)
    }
    @Test fun rejectsInvalidDraftAndRecovers() = runBlocking {
        var calls = 0
        val engine = AgentEngine(null) { _, _ -> if (calls++ == 0) """{"action":"artifact","name":"../secret","content":"x"}""" else """{"action":"finish","answer":"No artifact created."}""" }
        val result = engine.execute(ModuleId.AGENT, "Test", project, emptyList()) {}
        assertTrue(result.artifacts.isEmpty()); assertTrue(result.activity.first().failed)
    }
    @Test fun stopsAtBoundedStepLimit() = runBlocking {
        var calls = 0
        val engine = AgentEngine(null) { _, _ -> calls++; """{"action":"workspace_read","name":"source.md"}""" }
        try { engine.execute(ModuleId.AGENT, "Test", project, emptyList()) {}; fail("Must stop at limit") } catch(e: IllegalStateException) { assertTrue(e.message!!.contains("10-step")) }
        assertEquals(10, calls)
    }
    @Test fun retainsConversationForFollowUp() = runBlocking {
        val previous = listOf(ChatMessage("1","user","What database?"), ChatMessage("2","assistant","PostgreSQL"))
        val engine = AgentEngine(null) { _, history -> assertTrue(history.any { it.second == "PostgreSQL" }); """{"action":"finish","answer":"Use a unique constraint."}""" }
        val result = engine.execute(ModuleId.CHAT,"How do I prevent duplicates?",project,previous) {}
        assertEquals(4,result.conversation.size)
    }
}
