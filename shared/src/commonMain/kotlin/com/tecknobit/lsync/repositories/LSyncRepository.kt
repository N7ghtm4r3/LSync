package com.tecknobit.lsync.repositories

import com.tecknobit.equinoxcore.pagination.PaginatedResponse
import com.tecknobit.lsync.models.LSync
import com.tecknobit.lsync.models.LSyncType
import kotlin.random.Random
import kotlin.uuid.Uuid

object LSyncRepository {

    suspend fun retrieveLSyncList(
        page: Int,
        query: String = "",
        type: LSyncType? = null
    ): PaginatedResponse<LSync> {
        return PaginatedResponse(
            data = List(Random.nextInt(100)) {
                LSync(
                    id = Uuid.random().toHexString(),
                    type = LSyncType.entries[Random.nextInt(LSyncType.entries.size)],
                    sourceDevice = "SourceDevice $it",
                    destinationDevice = "DestinationDevice"
                )
            }.filter { it.sourceDevice.contains(query) || query.isBlank() },
            page = 1,
            pageSize = 10,
            isLastPage = false
        )
    }

    suspend fun retrieveLSync(
        lSyncId: String
    ): LSync {
        return LSync(
            id = lSyncId,
            type = LSyncType.entries[Random.nextInt(LSyncType.entries.size)],
            sourceDevice = "SourceDevice",
            destinationDevice = "DestinationDevice"
        )
    }

}