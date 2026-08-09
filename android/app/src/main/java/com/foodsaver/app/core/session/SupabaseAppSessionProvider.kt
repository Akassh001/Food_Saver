@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.foodsaver.app.core.session

import com.foodsaver.app.core.di.ApplicationScope
import com.foodsaver.app.domain.repository.AuthRepository
import com.foodsaver.app.domain.repository.AuthenticationState
import com.foodsaver.app.domain.repository.PreferencesRepository
import com.foodsaver.app.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Singleton
class SupabaseAppSessionProvider @Inject constructor(
  private val authRepository: AuthRepository,
  private val userRepository: UserRepository,
  private val preferencesRepository: PreferencesRepository,
  @ApplicationScope scope: CoroutineScope,
) : AppSessionProvider {
  private val refreshRequest = MutableStateFlow(0)

  override val sessionState: StateFlow<AppSessionState> = combine(
    authRepository.observeAuthenticationState(),
    preferencesRepository.observeOnboardingCompleted(),
    refreshRequest,
  ) { auth, onboarding, _ -> auth to onboarding }
    .flatMapLatest { (auth, onboarding) -> resolve(auth, onboarding) }
    .stateIn(scope, SharingStarted.Eagerly, AppSessionState.Loading)

  override suspend fun completeOnboarding() {
    preferencesRepository.setOnboardingCompleted(true)
  }

  override suspend fun signOut() {
    authRepository.signOut()
  }

  override fun reloadProfile() {
    refreshRequest.value += 1
  }

  private fun resolve(auth: AuthenticationState, onboarding: Boolean): Flow<AppSessionState> = when (auth) {
    AuthenticationState.Restoring -> flowOf(AppSessionState.Loading)
    AuthenticationState.SignedOut, AuthenticationState.SessionExpired ->
      flowOf(AppSessionState.Unauthenticated(onboarding))
    AuthenticationState.Unavailable ->
      flowOf(AppSessionState.Error(CONFIGURATION_MESSAGE))
    is AuthenticationState.SignedIn -> userRepository.observeCurrentUserProfile()
      .map { ProfileSessionResolver.resolve(it, onboarding) }
  }

  private companion object {
    const val CONFIGURATION_MESSAGE =
      "Supabase is not configured. Add SUPABASE_URL and SUPABASE_ANON_KEY to android/local.properties."
  }
}