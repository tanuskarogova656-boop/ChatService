data class Chat(
    val id: String = java.util.UUID.randomUUID().toString(),
    val peerId: Long,
    val messages: MutableList<Message> = mutableListOf()
) {
    val hasUnread: Boolean
        get() = messages.hasUnreadMessages()

    val lastMessage: Message?
        get() = messages.lastOrNull(isActiveMessage)
}