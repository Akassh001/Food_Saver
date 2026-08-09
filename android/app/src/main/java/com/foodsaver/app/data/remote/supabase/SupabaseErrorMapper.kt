package com.foodsaver.app.data.remote.supabase

import com.foodsaver.app.core.common.AppError
import java.io.IOException
import javax.inject.Inject

class SupabaseErrorMapper @Inject constructor() {
  fun map(throwable: Throwable, storageOperation: Boolean = false): AppError {
    if (throwable is IOException) return AppError.NetworkUnavailable
    val type = throwable::class.simpleName.orEmpty().lowercase()
    val safeCode = throwable.message.orEmpty().lowercase()
    return when {
      "unauthorized" in type || "authentication" in safeCode || "jwt" in safeCode -> AppError.AuthenticationRequired
      "forbidden" in type || "42501" in safeCode || "permission" in safeCode -> AppError.PermissionDenied
      "404" in safeCode || "not_found" in safeCode -> AppError.NotFound
      "409" in safeCode || "23505" in safeCode || "conflict" in safeCode -> AppError.Conflict
      "429" in safeCode || "rate" in safeCode -> AppError.RateLimited
      "400" in safeCode || "22023" in safeCode || "validation" in safeCode -> AppError.Validation()
      storageOperation -> AppError.StorageUploadFailed
      "5" in safeCode.take(1) -> AppError.Server
      else -> AppError.Unknown
    }
  }
}
