package com.mizanidev.testmlkit.utils

import android.graphics.Color
import android.os.Vibrator
import android.util.Log
import android.widget.TextView
import com.google.mlkit.vision.face.Face
import com.mizanidev.testmlkit.ChallengesEnum
import com.mizanidev.testmlkit.domain.Challenges
import com.mizanidev.testmlkit.domain.FaceThreshold
import kotlin.random.Random

internal class ChallengeUtils(private val facesThreshold: FaceThreshold) {
    var challengesList: MutableList<Challenges>? = null

    fun initChallenges(numberOfChallenges: Int = 4) {
        Log.i("lista", "iniciando desafios")
        val allChallenges = ChallengesEnum.entries
        val listChallengesEnum = allChallenges.shuffled(Random).take(numberOfChallenges)

        val list = listChallengesEnum.map {
            Challenges(it, false)
        }

        challengesList = list.toMutableList()
        Log.i("lista", "desafios $challengesList")
    }

    fun receiveChallenges(): List<Challenges>? {
        if (challengesList == null) {
            initChallenges(4)
        }

        return challengesList?.toList()
    }

    fun performChallenge(
        challenge: ChallengesEnum,
        face: Face,
        textToChange: TextView,
        vibrator: Vibrator?
    ) {
        when (challenge) {
            ChallengesEnum.HEAD_LEFT -> {
                requestHeadLeft(face, vibrator, textToChange)
            }

            ChallengesEnum.HEAD_RIGHT -> {
                requestHeadRight(face, vibrator, textToChange)
            }

            ChallengesEnum.HEAD_UP -> {
                requestHeadUp(face, vibrator, textToChange)
            }

            ChallengesEnum.EYES_CLOSED -> {
                requestEyesClosed(face, vibrator, textToChange)
            }

            ChallengesEnum.SMILE -> {
                requestSmile(face, vibrator, textToChange)
            }

//            ChallengesEnum.STAY_STILL -> {
//                textToChange.text = "Mantenha seu rosto parado"
//                requestStayStill(
//                    face,
//                    faceThreshold.thresholdFaceMovingUp,
//                    faceThreshold.thresholdFaceMovingDown,
//                    faceThreshold.thresholdFaceMovingLeft,
//                    faceThreshold.thresholdFaceMovingRight,
//                    faceThreshold.thresholdFaceMovingZ
//                )
//            }
        }
    }

    private fun requestHeadLeft(face: Face, vibrator: Vibrator?, textToChange: TextView) {
        textToChange.text = "Mova sua cabeça para esquerda"
        if (FaceUtils.faceIsTurnedRight(face, facesThreshold.thresholdFaceRight)
            || FaceUtils.faceIsTurnedUp(face, facesThreshold.thresholdFaceUp)
        ) {
            Log.i("lista", "iniciando nova lista: cabeça pra esquerda falhou")
            vibrator?.vibrate(300)
            textToChange.text = "Volte o rosto para posição neutra"
            initChallenges(4)
        } else if (FaceUtils.faceIsTurnedLeft(face, facesThreshold.thresholdFaceLeft)) {
            val challenge = challengesList?.find { it.challenge == ChallengesEnum.HEAD_LEFT }
            if (challenge != null && !challenge.isCompleted) {
                vibrator?.vibrate(100)
                textToChange.text = "Volte o rosto para posição neutra"
                setChallengeAsDone(challenge, textToChange)
            }
        }
    }

    private fun requestHeadRight(face: Face, vibrator: Vibrator?, textToChange: TextView) {
        textToChange.text = "Mova sua cabeça para direita"
        if (FaceUtils.faceIsTurnedLeft(face, facesThreshold.thresholdFaceLeft)
            || FaceUtils.faceIsTurnedUp(face, facesThreshold.thresholdFaceUp)
        ) {
            Log.i("lista", "iniciando nova lista: cabeça pra direita falhou")
            vibrator?.vibrate(300)
            textToChange.text = "Volte o rosto para posição neutra"
            initChallenges(4)
        } else if (FaceUtils.faceIsTurnedRight(face, facesThreshold.thresholdFaceRight)) {
            val challenge = challengesList?.find { it.challenge == ChallengesEnum.HEAD_RIGHT }
            if (challenge != null && !challenge.isCompleted) {
                vibrator?.vibrate(100)
                textToChange.text = "Volte o rosto para posição neutra"
                setChallengeAsDone(challenge, textToChange)
            }
        }
    }

    private fun requestHeadUp(face: Face, vibrator: Vibrator?, textToChange: TextView) {
        textToChange.text = "Mova sua cabeça para cima"
        if (FaceUtils.faceIsTurnedRight(face, facesThreshold.thresholdFaceRight)
            || FaceUtils.faceIsTurnedLeft(face, facesThreshold.thresholdFaceLeft)
        ) {
            Log.i("lista", "iniciando nova lista: cabeça pra cima falhou")
            vibrator?.vibrate(300)
            textToChange.text = "Volte o rosto para posição neutra"
            initChallenges(4)
        } else if (FaceUtils.faceIsTurnedUp(face, facesThreshold.thresholdFaceUp)) {
            val challenge = challengesList?.find { it.challenge == ChallengesEnum.HEAD_UP }
            if (challenge != null && !challenge.isCompleted) {
                vibrator?.vibrate(100)
                textToChange.text = "Volte o rosto para posição neutra"
                setChallengeAsDone(challenge, textToChange)
            }
        }
    }

    private fun requestEyesClosed(face: Face, vibrator: Vibrator?, textToChange: TextView) {
        textToChange.text = "Feche os olhos"
        if (FaceUtils.faceIsTurnedRight(face, facesThreshold.thresholdFaceRight)
            || FaceUtils.faceIsTurnedUp(face, facesThreshold.thresholdFaceUp)
            || FaceUtils.faceIsTurnedLeft(face, facesThreshold.thresholdFaceLeft)
        ) {
            Log.i("lista", "iniciando nova lista: olhos fechados falhou")
            vibrator?.vibrate(300)
            textToChange.text = "Volte o rosto para posição neutra"
            initChallenges(4)
        } else if (FaceUtils.faceIsBlinking(
                face,
                facesThreshold.thresholdFaceLeftEye,
                facesThreshold.thresholdFaceRightEye
            )
        ) {
            val challenge = challengesList?.find { it.challenge == ChallengesEnum.EYES_CLOSED }
            if (challenge != null && !challenge.isCompleted) {
                vibrator?.vibrate(100)
                textToChange.text = "Volte o rosto para posição neutra"
                setChallengeAsDone(challenge, textToChange)
            }
        }
    }

    private fun requestSmile(face: Face, vibrator: Vibrator?, textToChange: TextView) {
        textToChange.text = "Sorria"
        if (FaceUtils.faceIsTurnedRight(face, facesThreshold.thresholdFaceRight)
            || FaceUtils.faceIsTurnedUp(face, facesThreshold.thresholdFaceUp)
            || FaceUtils.faceIsTurnedLeft(face, facesThreshold.thresholdFaceLeft)
        ) {
            Log.i("lista", "iniciando nova lista: smile falhou")
            vibrator?.vibrate(300)
            textToChange.text = "Volte o rosto para posição neutra"
            initChallenges(4)
        } else if (FaceUtils.faceIsSmiling(face, facesThreshold.thresholdFaceSmiling)) {
            val challenge = challengesList?.find { it.challenge == ChallengesEnum.SMILE }
            if (challenge != null && !challenge.isCompleted) {
                vibrator?.vibrate(100)
                textToChange.text = "Volte o rosto para posição neutra"
                setChallengeAsDone(challenge, textToChange)
            }
        }
    }

    private fun setChallengeAsDone(challenge: Challenges, textToChange: TextView) {
        challengesList?.remove(challenge)
        Log.i("lista", "tamanho da lista: ${challengesList?.size}")
        if (challengesList?.size == 0) {
            textToChange.text = "Acabou"
            textToChange.setBackgroundColor(Color.GREEN)
            Log.i("lista", "acabou")
        }
    }

    //FIXME arrumar
//    private fun requestStayStill(
//        face: Face,
//        thresholdMovingUp: Float,
//        thresholdMovingDown: Float,
//        thresholdMovingLeft: Float,
//        thresholdMovingRight: Float,
//        thresholdMovingZ: Float
//    ) {
//        if (FaceUtils.faceIsMoving(
//                face,
//                thresholdMovingUp,
//                thresholdMovingDown,
//                thresholdMovingLeft,
//                thresholdMovingRight,
//                thresholdMovingZ
//            )
//        ) {
//            receiveNewChallenges(4)
//        } else {
//            challengesToComplete = challengesToComplete?.minus(1)
//        }
//    }
}
