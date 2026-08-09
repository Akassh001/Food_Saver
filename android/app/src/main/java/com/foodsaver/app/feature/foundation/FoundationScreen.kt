package com.foodsaver.app.feature.foundation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun FoundationRoute(viewModel: FoundationViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  FoundationScreen(uiState = uiState)
}

@Composable
fun FoundationScreen(uiState: FoundationUiState) {
  Scaffold { innerPadding ->
    FoundationContent(
      uiState = uiState,
      contentPadding = innerPadding,
    )
  }
}

@Composable
private fun FoundationContent(
  uiState: FoundationUiState,
  contentPadding: PaddingValues,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(contentPadding)
      .padding(horizontal = 24.dp, vertical = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = uiState.title,
      style = MaterialTheme.typography.headlineLarge,
    )
    Text(
      modifier = Modifier.padding(top = 12.dp),
      text = uiState.message,
      style = MaterialTheme.typography.bodyLarge,
      textAlign = TextAlign.Center,
    )
  }
}
