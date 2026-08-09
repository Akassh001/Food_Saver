package com.foodsaver.app.feature.foundation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FoundationUiState(
  val title: String = "FoodSaver",
  val message: String = "Native Android foundation is ready.",
)

@HiltViewModel
class FoundationViewModel @Inject constructor() : ViewModel() {
  private val mutableUiState = MutableStateFlow(FoundationUiState())
  val uiState: StateFlow<FoundationUiState> = mutableUiState.asStateFlow()
}
