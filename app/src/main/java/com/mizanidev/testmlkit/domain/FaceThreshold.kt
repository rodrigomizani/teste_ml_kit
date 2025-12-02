package com.mizanidev.testmlkit.domain

internal data class FaceThreshold (
    val thresholdFaceLeft: Float,
    val thresholdFaceRight: Float,
    val thresholdFaceUp: Float,
    val thresholdFaceDown: Float,
    val thresholdFaceSmiling: Float,
    val thresholdFaceLeftEye: Float,
    val thresholdFaceRightEye: Float,
    val thresholdFaceMovingUp: Float,
    val thresholdFaceMovingDown: Float,
    val thresholdFaceMovingLeft: Float,
    val thresholdFaceMovingRight: Float,
    val thresholdFaceMovingZ: Float
)

internal val defaultFaceThreshold = FaceThreshold(
    thresholdFaceLeft = 20f,
    thresholdFaceRight = -20f,
    thresholdFaceUp = 15f,
    thresholdFaceDown = -20f,
    thresholdFaceSmiling = 0.65f,
    thresholdFaceLeftEye = 0.1f,
    thresholdFaceRightEye = 0.1f,
    thresholdFaceMovingUp = 0.1f, // validar
    thresholdFaceMovingDown = 0.1f, // validar
    thresholdFaceMovingLeft = 0.1f, // validar
    thresholdFaceMovingRight = 0.1f, // validar
    thresholdFaceMovingZ = 0.1f // validar
)
