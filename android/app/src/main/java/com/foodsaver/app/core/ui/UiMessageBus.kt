package com.foodsaver.app.core.ui

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class UiMessageBus @Inject constructor() {
  private val mutableMessages = MutableSharedFlow<String>(extraBufferCapacity = 16)
  val messages: SharedFlow<String> = mutableMessages.asSharedFlow()

  suspend fun emit(message: String) {
    mutableMessages.emit(message)
  }

  fun tryEmit(message: String) {
    mutableMessages.tryEmit(message)
  }
}