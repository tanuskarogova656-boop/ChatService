import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Assertions.*

class ChatServiceTest {

    private lateinit var service: ChatService

    @BeforeEach
    fun setUp() {
        service = ChatService(currentUserId = 1L)
    }

    @Test
    fun createChat_createsChat() {
        service.createChat(100L)
        assertEquals(1, service.getChats().size)
    }

    @Test
    fun createChat_throwsWhenChatExists() {
        service.createChat(100L)
        assertThrows<ValidationException> { service.createChat(100L) }
    }

    @Test
    fun createChat_throwsWhenChatWithSelf() {
        assertThrows<ValidationException> { service.createChat(1L) }
    }

    @Test
    fun deleteChat_removesChat() {
        service.createChat(100L)
        service.deleteChat(100L)
        assertTrue(service.getChats().isEmpty())
    }

    @Test
    fun deleteChat_throwsWhenChatNotFound() {
        assertThrows<ChatNotFoundException> { service.deleteChat(999L) }
    }

    @Test
    fun firstMessage_createsChat() {
        service.createMessage(100L, "Hello")
        assertEquals(1, service.getChats().size)
    }

    @Test
    fun createMessage_throwsWhenTextBlank() {
        assertThrows<ValidationException> { service.createMessage(100L, "  ") }
    }

    @Test
    fun editMessage_changesText() {
        val msg = service.createMessage(100L, "old")
        service.editMessage(100L, msg.id, "new")
        assertEquals("new", msg.text)
    }

    @Test
    fun editMessage_throwsWhenMessageNotFound() {
        service.createMessage(100L, "text")
        assertThrows<MessageNotFoundException> {
            service.editMessage(100L, "xxx", "new")
        }
    }

    @Test
    fun deleteMessage_marksAsDeleted() {
        val msg = service.createMessage(100L, "text")
        service.deleteMessage(100L, msg.id)
        assertTrue(msg.isDeleted)
    }

    @Test
    fun getMessages_returnsLastAndMarksRead() {
        service.createMessage(100L, "1")
        service.createMessage(100L, "2")
        service.createMessage(100L, "3")
        val last = service.getMessages(100L, 2)
        assertEquals(listOf("2", "3"), last.map { it.text })
        assertTrue(last.all { it.isRead })
    }

    @Test
    fun getMessages_throwsWhenCountNotPositive() {
        service.createMessage(100L, "1")
        assertThrows<ValidationException> { service.getMessages(100L, 0) }
    }

    @Test
    fun getMessages_throwsWhenChatNotFound() {
        assertThrows<ChatNotFoundException> { service.getMessages(999L, 5) }
    }

    @Test
    fun getUnreadChatsCount_countsUnreadChats() {
        service.createMessage(100L, "a")
        service.createMessage(200L, "b")
        assertEquals(2, service.getUnreadChatsCount())
        service.getMessages(100L, 1)
        assertEquals(1, service.getUnreadChatsCount())
    }

    @Test
    fun getLastMessages_returnsNoMessagesWhenAllDeleted() {
        val msg = service.createMessage(100L, "a")
        service.deleteMessage(100L, msg.id)
        assertTrue(service.getLastMessages().first().endsWith("нет сообщений"))
    }
}