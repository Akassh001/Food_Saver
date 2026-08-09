package com.foodsaver.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodsaver.app.core.navigation.AppNavHost
import com.foodsaver.app.core.session.AppSessionViewModel
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing

@Composable
fun FoodSaverApp(
  viewModel: AppSessionViewModel = hiltViewModel(),
) {
  val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
  val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(viewModel) {
    viewModel.messages.collect(snackbarHostState::showSnackbar)
  }

  Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
      if (!isOnline) {
        Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
          Text(
            "Offline: backend actions are unavailable until your connection returns.",
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(FoodSaverSpacing.Medium),
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
      AppNavHost(
        sessionState = sessionState,
        onCompleteOnboarding = viewModel::completeOnboarding,
        onLogout = viewModel::logout,
        onReloadProfile = viewModel::reloadProfile,
      )
    }
    SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
  }
}