fun <T> Collection<T>.countWhere(predicate: (T) -> Boolean): Int {
    var result = 0
    this.forEach { if (predicate(it)) result++ }
    return result
}
fun List<Message>.hasUnreadMessages(): Boolean =
    this.any { !it.isRead && !it.isDeleted }
val isActiveMessage: (Message) -> Boolean = { !it.isDeleted }
val isUnreadMessage: (Message) -> Boolean = { !it.isRead && !it.isDeleted }