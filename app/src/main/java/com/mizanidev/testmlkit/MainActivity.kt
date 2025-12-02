package com.mizanidev.testmlkit

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Vibrator
import android.util.Log
import android.util.Size
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.mizanidev.testmlkit.databinding.ActivityMainBinding
import com.mizanidev.testmlkit.domain.Challenges
import com.mizanidev.testmlkit.domain.defaultFaceThreshold
import com.mizanidev.testmlkit.extensions.viewBinding
import com.mizanidev.testmlkit.utils.ChallengeUtils
import java.util.Timer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.collections.average
import kotlin.collections.sumOf
import kotlin.math.abs
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {
    private val _binding by viewBinding(ActivityMainBinding::inflate)

    private val challengeUtil: ChallengeUtils by lazy {
        ChallengeUtils(defaultFaceThreshold)
    }

    private var vibrator: Vibrator? = null

    private var mCameraProvider: ProcessCameraProvider? = null
    private var imageCapture: ImageCapture? = null
    private var cameraExecutor: ExecutorService? = null

    private var moveAwayPhone: Boolean = false
    private var moveNearPhone: Boolean = false

    private var varianceArray = DoubleArray(100) { index ->
        index.toDouble() / (100 - 1)
    }

    private val timer = Timer()
    private var runScanner: Boolean = true

    private var analysisUseCase: ImageAnalysis = ImageAnalysis.Builder()
        .setTargetResolution(Size(1280, 720))
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()

    // High-accuracy landmark detection and face classification
    private val highAccuracyOpts = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
        .enableTracking()
        .build()

    // Real-time contour detection
    private val realTimeOpts = FaceDetectorOptions.Builder()
        .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
        .build()

    private val detector = FaceDetection.getClient(highAccuracyOpts)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(_binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

        checkPermissions()
        configExecutors()
    }

    private fun checkPermissions() {
        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }
    }

    private fun configExecutors() {
        cameraExecutor = Executors.newSingleThreadExecutor()
        analysisUseCase.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
            processImageProxy(imageProxy)
        }
    }

    private var changingChallenges: List<Challenges>? = challengeUtil.receiveChallenges()

    @OptIn(ExperimentalGetImage::class)
    private fun processImageProxy(imageProxy: ImageProxy) {
        imageProxy.image?.let { mediaImage ->
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            val result = detector.process(image)
                .addOnSuccessListener { faces ->
                    changingChallenges?.map { challenge ->
                        faces.map { face ->
                            if (runScanner) {
                                challengeUtil.performChallenge(challenge.challenge, face, _binding.mainActivityFeedback, vibrator)
                                changingChallenges = challengeUtil.receiveChallenges()
                                timer()
                            }
                        }
                    }
                }
                .addOnCompleteListener {
                    mediaImage.close()
                    imageProxy.close()
                }
                .addOnFailureListener { error ->
                    Log.e("detalhes", "Error: $error")
                }
        }
    }

    private fun timer() {
        runScanner = false
        Handler().postDelayed( {
            runScanner = true
        }, 1500)
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
            mCameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build()
                .also {
                    it.surfaceProvider = _binding.mainActivityPreview.surfaceProvider
                }

            imageCapture = ImageCapture.Builder().build()

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture, analysisUseCase)

        }, ContextCompat.getMainExecutor(this))
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startCamera()
            } else {
                Toast.makeText(this, "Permissão não concedida", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor?.shutdown()
    }

        companion object {
            private const val REQUEST_CODE_PERMISSIONS = 10
            private val REQUIRED_PERMISSIONS = mutableListOf(Manifest.permission.CAMERA).toTypedArray()
        }
}
