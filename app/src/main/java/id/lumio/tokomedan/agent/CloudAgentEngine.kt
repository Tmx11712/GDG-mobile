package id.lumio.tokomedan.agent

// Firebase AI Logic only in this file: ML Kit uses the same class names.
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

/** Step 3: describe the tools the way you'd brief a new teammate. */
private val orderToolDeclarations = listOf(
    FunctionDeclaration(
        OrderTools.GET_ORDER,
        "Get the status and delivery time of one order.",
        mapOf("order_id" to Schema.string("The order ID, for example A123."))
    ),
    FunctionDeclaration(
        OrderTools.LIST_ORDERS,
        "List the customer's recent orders with their status.",
        emptyMap()
    ),
    FunctionDeclaration(
        OrderTools.CANCEL_ORDER,
        "Cancel an order that has not been delivered yet.",
        mapOf("order_id" to Schema.string("The order ID to cancel."))
    ),
)

val cloudAgentModel: GenerativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
    .generativeModel(
        modelName = "gemini-3.5-flash-lite",
        generationConfig = generationConfig { temperature = 0f },  // Step 5: steadier tool choice
        systemInstruction = content {
            text(
                "You are the order assistant for Toko Medan. Use the tools to " +
                    "answer questions about orders. Reply in the user's language."
            )
        },
        tools = listOf(Tool.functionDeclarations(orderToolDeclarations))
    )

/** Step 4b: the agent loop on Gemini in the cloud. Firebase's chat keeps the history. */
class CloudAgentEngine(
    model: GenerativeModel = cloudAgentModel,
    private val maxTurns: Int = 5,
) : AgentEngine {
    override val label = "Cloud · Gemini"
    private val chat = model.startChat()

    override suspend fun send(message: String): String {
        var response = chat.sendMessage(message)
        repeat(maxTurns) {
            val calls = response.functionCalls
            if (calls.isEmpty()) return response.text.orEmpty()
            response = chat.sendMessage(content("user") {
                calls.forEach { call ->
                    val args = call.args.mapValues { it.value.jsonPrimitive.content }
                    val result = OrderTools.execute(call.name, args)
                    part(
                        FunctionResponsePart(
                            call.name,
                            JsonObject(result.mapValues { JsonPrimitive(it.value) })
                        )
                    )
                }
            })
        }
        return "Sorry, I couldn't finish that request."
    }
}
