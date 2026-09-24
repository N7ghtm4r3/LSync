package com.tecknobit.lsync.repositories

import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.ui.screens.home.data.LSync
import kotlin.random.Random

object LSyncRepository {

    suspend fun retrieveLSyncList(
        page: Int
    ): PaginatedResponse<LSync> {
        return PaginatedResponse(
            data = List(Random.nextInt(100)) {
                LSync(
                    id = "gg $it"
                )
            },
            page = 1,
            pageSize = 10,
            isLastPage = false
        )
    }

    suspend fun retrieveLSync(
        lSyncId: String
    ): LSync {
        return LSync(
            id = lSyncId
        )
    }

}