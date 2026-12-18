package com.rishav.shopvisit.sync

import com.rishav.shopvisit.domain.model.Visit

interface VisitApi {
    suspend fun submit(visit: Visit)
}
