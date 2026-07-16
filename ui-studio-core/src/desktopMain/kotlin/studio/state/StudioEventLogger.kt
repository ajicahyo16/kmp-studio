package studio.state


import androidx.compose.runtime.mutableStateListOf

data class StudioLoggedEvent(
    val timestamp: Long,
    val source: String,
    val action: String,
)

class StudioEventLogger {
    private val mutableEvents = mutableStateListOf<StudioLoggedEvent>()
    val events: List<StudioLoggedEvent> get() = mutableEvents

    fun log(source: String, action: String) {
        mutableEvents.add(0, StudioLoggedEvent(System.currentTimeMillis(), source, action))
        if (mutableEvents.size > 100) mutableEvents.removeAt(mutableEvents.lastIndex)
    }

    fun clear() = mutableEvents.clear()
}
