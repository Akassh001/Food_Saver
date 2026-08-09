package com.foodsaver.app.data

import com.foodsaver.app.core.common.AppError
import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.data.remote.supabase.SupabaseErrorMapper
import com.foodsaver.app.data.repository.dataCall
import java.io.IOException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositorySupportTest {
  @Test fun repositoryCallReturnsSuccess() = runTest {
    val result = dataCall(StandardTestDispatcher(testScheduler), SupabaseErrorMapper()) { "ok" }
    assertEquals("ok", (result as DataResult.Success).data)
  }

  @Test fun repositoryCallMapsFailure() = runTest {
    val result = dataCall<String>(StandardTestDispatcher(testScheduler), SupabaseErrorMapper()) {
      throw IOException("offline")
    }
    assertTrue(result is DataResult.Failure)
    assertEquals(AppError.NetworkUnavailable, (result as DataResult.Failure).error)
  }
}
