package com.rishav.shopvisit.di

import android.content.Context
import androidx.core.content.edit
import com.rishav.shopvisit.data.OfflineSetting
import com.rishav.shopvisit.data.RoomVisitRepository
import com.rishav.shopvisit.data.VisitDatabase
import com.rishav.shopvisit.domain.repository.OfflineMode
import com.rishav.shopvisit.domain.repository.VisitRepository
import com.rishav.shopvisit.domain.sync.SyncWorkScheduler
import com.rishav.shopvisit.sync.FakeVisitApi
import com.rishav.shopvisit.sync.SyncRunner
import com.rishav.shopvisit.sync.SyncScheduler

/**
 * Manual dependency container. Owns the app-wide singletons; screen-level objects
 * (use cases, ViewModels) are created in [AppViewModelFactory].
 */
class AppGraph private constructor(context: Context) {
    val offlineMode: OfflineMode = OfflineSetting(context)
    val visitRepository: VisitRepository =
        RoomVisitRepository(VisitDatabase.get(context).visitDao())
    val syncScheduler: SyncWorkScheduler = SyncScheduler(context)

    private val fakeServerPreferences =
        context.getSharedPreferences("fake_visit_server", Context.MODE_PRIVATE)
    private val api = FakeVisitApi(
        isOffline = { offlineMode.isOffline.value },
        initialAcceptedIds = fakeServerPreferences
            .getStringSet(KEY_ACCEPTED_VISITS, emptySet())
            .orEmpty(),
        onAccepted = { ids ->
            fakeServerPreferences.edit(commit = true) { putStringSet(KEY_ACCEPTED_VISITS, ids) }
        }
    )
    val syncRunner = SyncRunner(visitRepository, api)

    companion object {
        private const val KEY_ACCEPTED_VISITS = "accepted_visit_ids"

        @Volatile private var instance: AppGraph? = null

        fun get(context: Context): AppGraph =
            instance ?: synchronized(this) {
                instance ?: AppGraph(context.applicationContext).also { instance = it }
            }
    }
}
