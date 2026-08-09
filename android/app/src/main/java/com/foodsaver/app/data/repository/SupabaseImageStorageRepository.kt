package com.foodsaver.app.data.repository

import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.core.di.IoDispatcher
import com.foodsaver.app.core.network.SupabaseClientProvider
import com.foodsaver.app.data.remote.supabase.SupabaseErrorMapper
import com.foodsaver.app.domain.model.ImageBucket
import com.foodsaver.app.domain.model.ImageUpload
import com.foodsaver.app.domain.model.storagePath
import com.foodsaver.app.domain.repository.ImageStorageRepository
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.CoroutineDispatcher

@Singleton
class SupabaseImageStorageRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : ImageStorageRepository {
  override suspend fun uploadImage(upload: ImageUpload): DataResult<String> =
    store(upload, upsert = false)

  override suspend fun replaceImage(upload: ImageUpload): DataResult<String> =
    store(upload, upsert = true)

  private suspend fun store(upload: ImageUpload, upsert: Boolean): DataResult<String> {
    if (upload.bytes.isEmpty() || upload.bytes.size > MAX_BYTES || upload.mimeType !in ALLOWED_TYPES) {
      return DataResult.Failure(com.foodsaver.app.core.common.AppError.Validation("image"))
    }
    return dataCall(dispatcher, errors, storageOperation = true) {
      val bucket = provider.client.storage.from(upload.bucket.bucketName)
      val path = upload.storagePath()
      bucket.upload(path, upload.bytes) {
        this.upsert = upsert
        contentType = ContentType.parse(upload.mimeType)
      }
      bucket.createSignedUrl(path, 1.hours)
    }
  }

  override suspend fun deleteImage(bucket: ImageBucket, ownerId: String): DataResult<Unit> =
    dataCall(dispatcher, errors, storageOperation = true) {
      provider.client.storage.from(bucket.bucketName).delete("${ownerId}/${bucket.fileName}")
      Unit
    }

  override suspend fun createSignedUrl(bucket: ImageBucket, ownerId: String): DataResult<String> =
    dataCall(dispatcher, errors, storageOperation = true) {
      provider.client.storage.from(bucket.bucketName).createSignedUrl("${ownerId}/${bucket.fileName}", 1.hours)
    }

  private companion object {
    const val MAX_BYTES = 5 * 1024 * 1024
    val ALLOWED_TYPES = setOf("image/jpeg", "image/png", "image/webp")
  }
}
