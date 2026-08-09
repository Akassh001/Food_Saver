package com.foodsaver.app.core.session

import kotlinx.coroutines.flow.StateFlow

interface AppSessionProvider {
  val sessionState: StateFlow<AppSessionState>
  suspend fun completeOnboarding()
  suspend fun signOut()
  fun reloadProfile()
}
