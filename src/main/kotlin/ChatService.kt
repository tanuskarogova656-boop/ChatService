class ChatService(private val currentUserId: Long) {

    private val chats = mutableMapOf<String, Chat>()

    fun createChat(peerId: Long): Chat {
        if (peerId == currentUserId)
            throw ValidationException("Нельзя чат с собой")
        if (chats.values.any { it.peerId == peerId })
            throw ValidationException("Чат уже существует")

        val chat = Chat(peerId = peerId)
        chats[chat.id] = chat
        return chat
    }

    fun deleteChat(peerId: Long) {
        val chat = findChat(peerId)
            ?: throw ChatNotFoundException("Чат $peerId не найден")
        chats.remove(chat.id)
    }

    fun getChats(): List<Chat> = chats.values.toList()
    fun getUnreadChatsCount(): Int =
        chats.values.countWhere { it.hasUnread }

    fun createMessage(peerId: Long, text: String): Message {
        if (text.isBlank()) throw ValidationException("Сообщение не может быть пустым")
        val chat = findChat(peerId) ?: createChat(peerId)
        val msg = Message(senderId = currentUserId, text = text)
        chat.messages.add(msg)
        return msg
    }

    fun editMessage(peerId: Long, messageId: String, newText: String) {
        if (newText.isBlank()) throw ValidationException("Сообщение не может быть пустым")
        val chat = findChat(peerId) ?: throw ChatNotFoundException("Чат $peerId не найден")
        val msg = chat.messages.firstOrNull { it.id == messageId && isActiveMessage(it) }
            ?: throw MessageNotFoundException("Сообщение $messageId не найдено")
        msg.text = newText
    }

    fun deleteMessage(peerId: Long, messageId: String) {
        val chat = findChat(peerId) ?: throw ChatNotFoundException("Чат $peerId не найден")
        val msg = chat.messages.firstOrNull { it.id == messageId && isActiveMessage(it) }
            ?: throw MessageNotFoundException("Сообщение $messageId не найдено")
        msg.isDeleted = true
    }

    fun getMessages(peerId: Long, count: Int): List<Message> {
        if (count <= 0) throw ValidationException("Количество сообщений должно быть положительным")
        val chat = findChat(peerId) ?: throw ChatNotFoundException("Чат $peerId не найден")
        return chat.messages
            .filter(isActiveMessage)
            .takeLast(count)
            .onEach { it.isRead = true }
    }

    fun getLastMessages(): List<String> =
        chats.values.map { chat ->
            "[${chat.peerId}] ${chat.lastMessage?.text ?: "нет сообщений"}"
        }

    private fun findChat(peerId: Long): Chat? =
        chats.values.firstOrNull { it.peerId == peerId }
}

fun main() {
    val service = ChatService(currentUserId = 1L)

    service.createMessage(100L, "Привет")
    service.createMessage(100L, "Как дела?")
    service.createMessage(200L, "Как жизнь?")

    println("Чатов: ${service.getChats().size}")
    println("Непрочитанных чатов: ${service.getUnreadChatsCount()}")
    println("Последние: ${service.getLastMessages()}")

    val msgs = service.getMessages(100L, 1)
    println("Прочитали: ${msgs.map { it.text }}")
    println("Непрочитанных после: ${service.getUnreadChatsCount()}")
}
