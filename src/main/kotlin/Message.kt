data class Message(
    val id: String = java.util.UUID.randomUUID().toString(),
    val senderId: Long,
    var text: String,
    var isRead: Boolean = false,
    var isDeleted: Boolean = false
)
