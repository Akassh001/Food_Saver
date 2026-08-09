package com.foodsaver.app.core.common

sealed interface DataResult<out T> {
  data class Success<T>(val data: T) : DataResult<T>
  data class Failure(val error: AppError) : DataResult<Nothing>
}

sealed interface AppError {
  data object NetworkUnavailable : AppError
  data object AuthenticationRequired : AppError
  data object PermissionDenied : AppError
  data object NotFound : AppError
  data class Validation(val field: String? = null) : AppError
  data object Conflict : AppError
  data object RateLimited : AppError
  data object Server : AppError
  data object RealtimeDisconnected : AppError
  data object StorageUploadFailed : AppError
  data object ConfigurationMissing : AppError
  data object Unknown : AppError
}

data class PageResult<T>(
  val items: List<T>,
  val nextOffset: Int?,
  val hasMore: Boolean,
)

fun <T> pageOf(items: List<T>, offset: Int, limit: Int): PageResult<T> {
  require(offset >= 0 && limit in 1..100)
  val hasMore = items.size > limit
  return PageResult(
    items = items.take(limit),
    nextOffset = if (hasMore) offset + limit else null,
    hasMore = hasMore,
  )
}
