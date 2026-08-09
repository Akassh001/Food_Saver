package com.foodsaver.app.core.session

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class DevelopmentSessionController @Inject constructor() {
  private val mutableState = MutableStateFlow<AppSessionState>(
    AppSessionState.Unauthenticated(onboardingCompleted = false),
  )
  val state: StateFlow<AppSessionState> = mutableState.asStateFlow()
  fun setState(state: AppSessionState) {
    mutableState.value = state
  }
}
