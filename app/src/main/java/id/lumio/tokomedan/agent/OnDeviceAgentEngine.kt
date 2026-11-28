package id.lumio.tokomedan.agent

// ML Kit GenAI only in this file: Firebase uses the same class names.
import com.google.mlkit.genai.common.FunctionArgValue
import com.google.mlkit.genai.prompt.Content
import com.google.mlkit.genai.prompt.FunctionCallPart
import com.google.mlkit.genai.prompt.FunctionResponsePart
import com.google.mlkit.genai.prompt.GenerateContentRequest
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.content
import com.google.mlkit.genai.schema.tools.FunctionDeclaration
import com.google.mlkit.genai.schema.tools.FunctionSchema
import com.google.mlkit.genai.schema.tools.FunctionType

/**
 * Step 4c: the same agent loop on Gemini Nano 4 with ML Kit function calling.
 * Requires a supported phone + AICore Developer Preview enrollment.
 */
class OnDeviceAgentEngine(
    private val model: GenerativeModel,  // from Generation.getClient(), see AgentRouter
    private val maxTurns: Int = 5,
) : AgentEngine {
    override val label = "On-device · Gemini Nano 4"

    private fun orderIdParam(description: String) = FunctionSchema(
        type = FunctionType.OBJECT,
        properties = mapOf(
            "order_id" to FunctionSchema(type = FunctionType.STRING, description = description)
        ),
        required = listOf("order_id")
    )

    private val tools = listOf(
        FunctionDeclaration(
            name = OrderTools.GET_ORDER,
            description = "Get the status and delivery time of one order.",
            parameters = orderIdParam("The order ID, for example A123.")
        ),
        FunctionDeclaration(
            name = OrderTools.LIST_ORDERS,
            description = "List the customer's recent orders with their status.",
            parameters = FunctionSchema(type = FunctionType.OBJECT, properties = emptyMap())
        ),
        FunctionDeclaration(
            name = OrderTools.CANCEL_ORDER,
            description = "Cancel an order that has not been delivered yet.",
            parameters = orderIdParam("The order ID to cancel.")
        ),
    )

    private val history = mutableListOf<Content>()

    override suspend fun send(message: String): String {
        // The instructions ride on the first user turn to keep the request simple.
        val text = if (history.isEmpty())
            "You are the order assistant for Toko Medan. Use the tools.\n\n$message"
        else message
        history += content(Content.Role.USER) { addPart(TextPart(text)) }

        repeat(maxTurns) {
            val request = GenerateContentRequest.Builder(history).setTools(tools).build()
            val candidate = model.generateContent(request).candidates.firstOrNull()
                ?: return "No response from the model."
            val calls = candidate.functionCalls
            if (calls.isEmpty()) {
                val answer = candidate.text.orEmpty()
                history += content(Content.Role.MODEL) { addPart(TextPart(answer)) }
                return answer
            }
            history += content(Content.Role.MODEL) { calls.forEach { addPart(FunctionCallPart(it)) } }
            history += content(Content.Role.USER) {
                calls.forEach { call ->
                    val args = call.arguments.mapValues {
                        (it.value as? FunctionArgValue.StringValue)?.value.orEmpty()
                    }
                    addPart(
                        FunctionResponsePart(
                            id = call.id,
                            name = call.name,
                            response = OrderTools.execute(call.name, args)
                        )
                    )
                }
            }
        }
        return "Sorry, I couldn't finish that request."
    }
}
