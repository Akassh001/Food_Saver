package com.foodsaver.app.feature.foundation

import org.junit.Assert.assertEquals
import org.junit.Test

class FoundationViewModelTest {
  @Test
  fun initialStateDescribesNativeFoundation() {
    val state = FoundationViewModel().uiState.value

    assertEquals("FoodSaver", state.title)
    assertEquals("Native Android foundation is ready.", state.message)
  }
}
