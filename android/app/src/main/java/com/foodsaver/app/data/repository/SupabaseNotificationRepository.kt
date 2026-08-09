@file:OptIn(io.github.jan.supabase.annotations.SupabaseExperimental::class)

package com.foodsaver.app.data.repository

import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.core.common.AppError
import com.foodsaver.app.core.di.IoDispatcher
import com.foodsaver.app.core.network.SupabaseClientProvider
import com.foodsaver.app.data.mapper.toDomain
import com.foodsaver.app.data.remote.supabase.SupabaseErrorMapper
import com.foodsaver.app.data.remote.supabase.dto.AppNotificationDto
import com.foodsaver.app.data.remote.supabase.dto.NotificationReadUpdateDto
import com.foodsaver.app.domain.model.AppNotification
import com.foodsaver.app.domain.repository.AuthRepository
import com.foodsaver.app.domain.repository.NotificationRepository
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.selectAsFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@Singleton
class SupabaseNotificationRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val auth: AuthRepository,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : NotificationRepository {
  override fun observeNotifications(userId: String): Flow<DataResult<List<AppNotification>>> {
    if (auth.currentUserId() == null) return flowOf(DataResult.Failure(AppError.AuthenticationRequired))
    return provider.client.from("notifications").selectAsFlow(
      AppNotificationDto::id,
      filter = io.github.jan.supabase.postgrest.query.filter.FilterOperation(
        "user_id",
        io.github.jan.supabase.postgrest.query.filter.FilterOperator.EQ,
        userId,
      ),
    ).mapDataResult(errors) { rows -> rows.sortedByDescending { it.createdAt }.map { it.toDomain() } }
  }

  override suspend fun markRead(id: String): DataResult<Unit> = dataCall(dispatcher, errors) {
    provider.client.from("notifications").update(NotificationReadUpdateDto(true)) { filter { eq("id", id) } }
    Unit
  }

  override suspend fun markAllRead(userId: String): DataResult<Unit> = dataCall(dispatcher, errors) {
    provider.client.from("notifications").update(NotificationReadUpdateDto(true)) { filter { eq("user_id", userId) } }
    Unit
  }
}