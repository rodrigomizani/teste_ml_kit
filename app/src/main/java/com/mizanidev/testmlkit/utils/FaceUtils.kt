package com.mizanidev.testmlkit.utils

import com.google.mlkit.vision.face.Face

internal object FaceUtils {
    private var lastTrackingId: Int? = null

    fun trackingIdHasChanged(trackingId: Int): Boolean {
        if (lastTrackingId == null) {
            lastTrackingId = trackingId
            return false
        }
        val hasChanged =  lastTrackingId != trackingId
        resetTrackingId()
        return hasChanged
    }

    private fun resetTrackingId() {
        lastTrackingId = null
    }

    fun faceIsTurnedLeft(
        face: Face,
        threshold: Float = DEFAULT_THRESHOLD_FACE_TURNED_LEFT
    ): Boolean {
        return face.headEulerAngleY > threshold
    }

    fun faceIsTurnedRight(
        face: Face,
        threshold: Float = DEFAULT_THRESHOLD_FACE_TURNED_RIGHT
    ): Boolean {
        return face.headEulerAngleY < threshold
    }

    fun faceIsTurnedUp(face: Face, threshold: Float = DEFAULT_THRESHOLD_FACE_TURNED_UP): Boolean {
        return face.headEulerAngleX > threshold
    }

    private fun faceIsTurnedDown(
        face: Face,
        threshold: Float = DEFAULT_THRESHOLD_FACE_TURNED_DOWN
    ): Boolean {
        return face.headEulerAngleX < threshold
    }

    private fun faceIsMovingZ(
        face: Face,
        threshold: Float = DEFAULT_THRESHOLD_FACE_MOVING_Z
    ): Boolean {
        return face.headEulerAngleZ > threshold
    }

    fun faceIsSmiling(face: Face, threshold: Float = DEFAULT_THRESHOLD_FACE_SMILING): Boolean {
        face.smilingProbability?.let {
            return it > threshold
        }

        return false
    }

    fun faceIsMoving(
        face: Face,
        thresholdUp: Float = DEFAULT_THRESHOLD_FACE_MOVING_UP,
        thresholdDown: Float = DEFAULT_THRESHOLD_FACE_MOVING_DOWN,
        thresholdLeft: Float = DEFAULT_THRESHOLD_FACE_MOVING_LEFT,
        thresholdRight: Float = DEFAULT_THRESHOLD_FACE_MOVING_RIGHT,
        thresholdZ: Float = DEFAULT_THRESHOLD_FACE_MOVING_Z
    ): Boolean {
        val isMovingUp = faceIsTurnedUp(face, thresholdUp)
        val isMovingDown = faceIsTurnedDown(face, thresholdDown)
        val isMovingLeft = faceIsTurnedLeft(face, thresholdLeft)
        val isMovingRight = faceIsTurnedRight(face, thresholdRight)
        val isMovingZ = faceIsMovingZ(face, thresholdZ)

        return !isMovingUp && !isMovingDown && !isMovingLeft && !isMovingRight && !isMovingZ
    }

    fun faceIsBlinking(
        face: Face,
        thresholdLeftEye: Float = DEFAULT_THRESHOLD_FACE_LEFT_EYE,
        thresholdRightEye: Float = DEFAULT_THRESHOLD_FACE_RIGHT_EYE
    ): Boolean {
        return rightEyeBlinking(face, thresholdRightEye) && leftEyeBlinking(face, thresholdLeftEye)
    }

    private fun rightEyeBlinking(face: Face, threshold: Float): Boolean {
        // trocamos a propriedade devido a camera estar invertida
        face.leftEyeOpenProbability?.let {
            return it < threshold
        }

        return false
    }

    private fun leftEyeBlinking(face: Face, threshold: Float): Boolean {
        // trocamos a propriedade devido a camera estar invertida
        face.rightEyeOpenProbability?.let {
            return it < threshold
        }

        return false
    }

    private const val DEFAULT_THRESHOLD_FACE_TURNED_LEFT = 30f
    private const val DEFAULT_THRESHOLD_FACE_TURNED_RIGHT = -30f
    private const val DEFAULT_THRESHOLD_FACE_TURNED_UP = 25f
    private const val DEFAULT_THRESHOLD_FACE_TURNED_DOWN = -25f
    private const val DEFAULT_THRESHOLD_FACE_SMILING = 0.7f
    private const val DEFAULT_THRESHOLD_FACE_RIGHT_EYE = 0.1f
    private const val DEFAULT_THRESHOLD_FACE_LEFT_EYE = 0.1f

    //TODO validar valores
    private const val DEFAULT_THRESHOLD_FACE_MOVING_UP = 0.1f
    private const val DEFAULT_THRESHOLD_FACE_MOVING_DOWN = 0.1f
    private const val DEFAULT_THRESHOLD_FACE_MOVING_LEFT = 0.1f
    private const val DEFAULT_THRESHOLD_FACE_MOVING_RIGHT = 0.1f
    private const val DEFAULT_THRESHOLD_FACE_MOVING_Z = 0.1f
}