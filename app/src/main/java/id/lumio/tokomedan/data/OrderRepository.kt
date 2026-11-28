package id.lumio.tokomedan.data

data class Order(val id: String, val item: String, var status: String, val eta: String)

/** Fake in-memory orders so the codelab needs no backend. */
object OrderRepository {
    private val orders = linkedMapOf(
        "A123" to Order("A123", "Bika Ambon (1 box)", "Out for delivery", "14:30"),
        "B456" to Order("B456", "Kopi Sidikalang 250 g", "Packed", "Tomorrow"),
        "C789" to Order("C789", "Bolu Meranti", "Delivered", "-"),
    )

    fun find(id: String): Order? = orders[id.uppercase()]

    fun recent(): List<Order> = orders.values.toList()

    fun cancel(id: String): Boolean {
        val order = find(id) ?: return false
        if (order.status == "Delivered") return false
        order.status = "Cancelled"
        return true
    }
}
