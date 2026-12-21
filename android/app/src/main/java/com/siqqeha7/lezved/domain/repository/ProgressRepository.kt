package com.siqqeha7.lezved.domain.repository

import com.siqqeha7.lezved.domain.model.Progress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<Progress>
    fun recordRound(score: Int, chain: Int, lanternsLit: Int)
    fun unlockRoom(roomIndex: Int)
}
