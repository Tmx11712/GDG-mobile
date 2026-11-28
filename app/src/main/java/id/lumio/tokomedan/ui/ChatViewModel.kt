package id.lumio.tokomedan.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.lumio.tokomedan.agent.AgentRouter
import id.lumio.tokomedan.agent.HybridWriter
import id.lumio.tokomedan.agent.OrderTools
import id.lumio.tokomedan.data.OrderRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

data class ChatMessage(val from: String, val text: String)

/** Step 4e: the engine and its history live here, so they survive rotation. */
class ChatViewModel : ViewModel() {
    val messages = mutableStateListOf<ChatMessage>()
    var engineLabel by mutableStateOf("Starting…")
        private set
    var busy by mutableStateOf(false)
        private set

    private val engine = viewModelScope.async { AgentRouter.create().also { engineLabel = it.label } }

    fun send(text: String) {
        if (text.isBlank() || busy) return
        viewModelScope.launch {
            busy = true
            messages += ChatMessage("You", text)
            val agent = engine.await()
            val reply = runCatching { agent.send(text) }.getOrElse { "Error: ${it.message}" }
            engineLabel = agent.label
            messages += ChatMessage("Agent", reply)
            busy = false
        }
    }

    /** Step 2 demo: hybrid single-turn on order A123. */
    fun hybridDemo() {
        viewModelScope.launch {
            busy = true
            val (text, source) = runCatching {
                HybridWriter.friendlyStatus(OrderRepository.find("A123")!!)
            }.getOrElse { "Error: ${it.message}" to "-" }
            messages += ChatMessage("Hybrid ($source)", text)
            busy = false
        }
    }

    fun confirmCancel() {
        messages += ChatMessage("App", OrderTools.confirmCancel())
    }

    fun dismissCancel() {
        OrderTools.dismissCancel()
        messages += ChatMessage("App", "Cancel dismissed.")
    }
}
