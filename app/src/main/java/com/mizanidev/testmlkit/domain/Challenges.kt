package com.mizanidev.testmlkit.domain

import com.mizanidev.testmlkit.ChallengesEnum

internal data class Challenges (
    val challenge: ChallengesEnum,
    val isCompleted: Boolean
)
