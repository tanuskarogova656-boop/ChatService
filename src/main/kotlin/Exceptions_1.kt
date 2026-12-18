class ChatNotFoundException(msg:String): RuntimeException(msg)
class MessageNotFoundException(msg: String) : RuntimeException(msg)
class ValidationException(msg: String) : RuntimeException(msg)