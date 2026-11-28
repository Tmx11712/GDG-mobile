package id.lumio.tokomedan.agent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import id.lumio.tokomedan.data.OrderRepository

/**
 * Step 1 + Step 5: the app's tools, shared by both engines.
 * Knows nothing about any model: takes a tool name + string args, returns a small map.
 */
object OrderTools {
    const val GET_ORDER = "get_order_status"
    const val LIST_ORDERS = "list_recent_orders"
    const val CANCEL_ORDER = "cancel_order"

    private val ORDER_ID = Regex("^[A-Z]\\d{3}$")

    /** Step 5b: the model can only propose a cancel; the user confirms it in the UI. */
    var pendingCancel by mutableStateOf<String?>(null)

    /** Step 5a: reject anything that is not an ID like A123. */
    private fun validId(args: Map<String, String>): String? =
        args["order_id"]?.trim()?.uppercase()?.takeIf { ORDER_ID.matches(it) }

    fun execute(name: String, args: Map<String, String>): Map<String, String> {
        return when (name) {
            GET_ORDER -> {
                val id = validId(args) ?: return mapOf("error" to "Order IDs look like A123")
                val order = OrderRepository.find(id)
                    ?: return mapOf("error" to "No order with ID $id")
                mapOf(
                    "id" to order.id, "item" to order.item,
                    "status" to order.status, "eta" to order.eta
                )
            }
            LIST_ORDERS -> mapOf(
                "orders" to OrderRepository.recent()
                    .joinToString("; ") { "${it.id}: ${it.item} (${it.status})" }
            )
            CANCEL_ORDER -> {
                val id = validId(args) ?: return mapOf("error" to "Order IDs look like A123")
                pendingCancel = id
                mapOf(
                    "status" to "waiting_for_user_confirmation",
                    "note" to "Tell the user to tap Confirm to cancel $id."
                )
            }
            // Models sometimes return near-miss names: report instead of crashing.
            else -> mapOf("error" to "Unknown tool: $name")
        }
    }

    /** Called only from the Confirm button, never by the model. */
    fun confirmCancel(): String {
        val id = pendingCancel ?: return "Nothing to cancel."
        pendingCancel = null
        return if (OrderRepository.cancel(id)) "Order $id cancelled."
        else "Order $id can't be cancelled (already delivered or not found)."
    }

    fun dismissCancel() {
        pendingCancel = null
    }
}
