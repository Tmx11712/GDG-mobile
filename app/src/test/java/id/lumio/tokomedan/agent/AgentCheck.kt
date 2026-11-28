package id.lumio.tokomedan.agent

import id.lumio.tokomedan.data.OrderRepository

/** Assert-based self-check for OrderTools guardrails (Step 5a/5b) and FallbackEngine (Step 5c). */
suspend fun runAgentSelfCheck() {
    // 1. Unknown tool returns error instead of throwing
    check("error" in OrderTools.execute("wrong_tool", emptyMap()))

    // 2. Step 5a: invalid order IDs rejected before hitting repository
    check(OrderTools.execute(OrderTools.GET_ORDER, mapOf("order_id" to "DROP TABLE"))["error"] == "Order IDs look like A123")
    check(OrderTools.execute(OrderTools.CANCEL_ORDER, mapOf("order_id" to "123"))["error"] == "Order IDs look like A123")

    // 3. Valid lowercase/padded ID normalized and found
    val a123 = OrderTools.execute(OrderTools.GET_ORDER, mapOf("order_id" to " a123 "))
    check(a123["id"] == "A123" && a123["status"] == "Out for delivery")

    // 4. Step 5b: cancel_order only sets pendingCancel, keeps order status untouched until confirmed
    OrderTools.dismissCancel()
    val proposal = OrderTools.execute(OrderTools.CANCEL_ORDER, mapOf("order_id" to "b456"))
    check(proposal["status"] == "waiting_for_user_confirmation")
    check(OrderTools.pendingCancel == "B456")
    check(OrderRepository.find("B456")?.status == "Packed")

    val confirmed = OrderTools.confirmCancel()
    check(confirmed == "Order B456 cancelled.")
    check(OrderTools.pendingCancel == null)
    check(OrderRepository.find("B456")?.status == "Cancelled")

    // Delivered order C789 cannot be cancelled even if confirmed
    OrderTools.execute(OrderTools.CANCEL_ORDER, mapOf("order_id" to "C789"))
    check(OrderTools.confirmCancel().contains("can't be cancelled"))
    check(OrderRepository.find("C789")?.status == "Delivered")

    // 5. Step 5c: FallbackEngine switches to backup and updates label on primary failure
    val failingPrimary = object : AgentEngine {
        override val label = "On-device · Gemini Nano 4"
        override suspend fun send(message: String): String = error("AICore BUSY")
    }
    val workingBackup = object : AgentEngine {
        override val label = "Cloud · Gemini"
        override suspend fun send(message: String): String = "Fallback reply: $message"
    }
    val routerEngine = FallbackEngine(primary = failingPrimary, backup = workingBackup)
    check(routerEngine.label == "On-device · Gemini Nano 4")
    check(routerEngine.send("Is A123 here?") == "Fallback reply: Is A123 here?")
    check(routerEngine.label == "Cloud · Gemini")
}
