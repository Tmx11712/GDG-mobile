package id.lumio.tokomedan.agent

/** Step 4a: one interface, so the UI never knows which model answers. */
interface AgentEngine {
    val label: String
    suspend fun send(message: String): String
}
