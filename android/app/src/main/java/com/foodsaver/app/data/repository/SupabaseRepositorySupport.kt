package com.foodsaver.app.data.repository

import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.data.remote.supabase.SupabaseErrorMapper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

internal suspend fun <T> dataCall(
  dispatcher: CoroutineDispatcher,
  errorMapper: SupabaseErrorMapper,
  storageOperation: Boolean = false,
  block: suspend () -> T,
): DataResult<T> = withContext(dispatcher) {
  runCatching { block() }.fold(
    onSuccess = { DataResult.Success(it) },
    onFailure = { DataResult.Failure(errorMapper.map(it, storageOperation)) },
  )
}

internal fun <T, R> Flow<T>.mapDataResult(
  errorMapper: SupabaseErrorMapper,
  transform: (T) -> R,
): Flow<DataResult<R>> = map<T, DataResult<R>> { DataResult.Success(transform(it)) }
  .catch { emit(DataResult.Failure(errorMapper.map(it))) }
