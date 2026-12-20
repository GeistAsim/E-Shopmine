package com.eshopmine.app.data.remote

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SessionInvalidatedEvent(
    val notice: String? = null,
)

@Singleton
class SessionEventNotifier @Inject constructor() {
    private val _events = MutableSharedFlow<SessionInvalidatedEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<SessionInvalidatedEvent> = _events.asSharedFlow()

    fun notifyInvalidated(notice: String? = null) {
        _events.tryEmit(SessionInvalidatedEvent(notice = notice))
    }
}
