package com.entrion.jarvis.data.vision

import android.content.Context
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.abs

enum class TouchlessGesture {
    OPEN_PALM_STOP,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    THUMBS_UP_CONFIRM
}

/**
 * Privacy-first, on-demand CameraX + MediaPipe local gesture & head-tracking controller.
 * Camera is bound ONLY when touchless mode is explicitly enabled by the user.
 * Includes dwell-time and cooldown gating to prevent accidental triggers.
 */
class TouchlessVisionController(
    private val context: Context,
    private val onHandGesture: (TouchlessGesture) -> Unit,
    private val onHeadFocusChanged: (Int) -> Unit,
    private val onCameraStateChanged: (Boolean) -> Unit
) {
    private var cameraProvider: ProcessCameraProvider? = null
    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var handLandmarker: HandLandmarker? = null
    private var faceLandmarker: FaceLandmarker? = null

    private var lastWristX: Float? = null
    private var lastGestureTimestamp = 0L
    private var dwellStartTimestamp = 0L
    private var pendingFocusIndex = -1

    fun start(
        lifecycleOwner: LifecycleOwner,
        enableHands: Boolean,
        enableFace: Boolean,
        dwellMs: Long,
        sensitivity: Float
    ) {
        if (!enableHands && !enableFace) {
            stop()
            return
        }

        initLandmarkers(enableHands, enableFace)

        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()
            cameraProvider = provider

            val analysis = ImageAnalysis.Builder()
                .setTargetResolution(Size(480, 360))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                processFrame(imageProxy, enableHands, enableFace, dwellMs, sensitivity)
            }

            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_FRONT_CAMERA,
                analysis
            )
            onCameraStateChanged(true)
        }, ContextCompat.getMainExecutor(context))
    }

    private fun initLandmarkers(enableHands: Boolean, enableFace: Boolean) {
        if (enableHands && handLandmarker == null) {
            runCatching {
                val options = HandLandmarker.HandLandmarkerOptions.builder()
                    .setBaseOptions(BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build())
                    .setRunningMode(RunningMode.IMAGE)
                    .setNumHands(1)
                    .build()
                handLandmarker = HandLandmarker.createFromOptions(context, options)
            }
        }
        if (enableFace && faceLandmarker == null) {
            runCatching {
                val options = FaceLandmarker.FaceLandmarkerOptions.builder()
                    .setBaseOptions(BaseOptions.builder().setModelAssetPath("face_landmarker.task").build())
                    .setRunningMode(RunningMode.IMAGE)
                    .setNumFaces(1)
                    .build()
                faceLandmarker = FaceLandmarker.createFromOptions(context, options)
            }
        }
    }

    private fun processFrame(
        imageProxy: ImageProxy,
        enableHands: Boolean,
        enableFace: Boolean,
        dwellMs: Long,
        sensitivity: Float
    ) {
        try {
            val bitmap = imageProxy.toBitmap()
            val mpImage = BitmapImageBuilder(bitmap).build()
            val now = System.currentTimeMillis()

            if (enableHands && handLandmarker != null) {
                val result = handLandmarker!!.detect(mpImage)
                val landmarks = result.landmarks().firstOrNull()
                if (landmarks != null && landmarks.size >= 21 && now - lastGestureTimestamp > 900L) {
                    val wrist = landmarks[0]
                    val indexTip = landmarks[8]
                    val middleTip = landmarks[12]
                    val ringTip = landmarks[16]
                    val pinkyTip = landmarks[20]
                    val thumbTip = landmarks[4]

                    // Open palm: all 4 fingers extended above wrist
                    val isOpenPalm = indexTip.y() < landmarks[6].y() &&
                        middleTip.y() < landmarks[10].y() &&
                        ringTip.y() < landmarks[14].y() &&
                        pinkyTip.y() < landmarks[18].y()

                    // Thumbs up: thumb extended upward while fingers are curled
                    val isThumbsUp = thumbTip.y() < landmarks[2].y() &&
                        indexTip.y() > landmarks[6].y() &&
                        middleTip.y() > landmarks[10].y()

                    val prevX = lastWristX
                    lastWristX = wrist.x()
                    val swipeThreshold = 0.22f * (1.4f - sensitivity)

                    when {
                        prevX != null && (wrist.x() - prevX) > swipeThreshold -> {
                            lastGestureTimestamp = now
                            onHandGesture(TouchlessGesture.SWIPE_RIGHT)
                        }
                        prevX != null && (prevX - wrist.x()) > swipeThreshold -> {
                            lastGestureTimestamp = now
                            onHandGesture(TouchlessGesture.SWIPE_LEFT)
                        }
                        isThumbsUp -> {
                            lastGestureTimestamp = now
                            onHandGesture(TouchlessGesture.THUMBS_UP_CONFIRM)
                        }
                        isOpenPalm -> {
                            lastGestureTimestamp = now
                            onHandGesture(TouchlessGesture.OPEN_PALM_STOP)
                        }
                    }
                }
            }

            if (enableFace && faceLandmarker != null) {
                val faceResult = faceLandmarker!!.detect(mpImage)
                val face = faceResult.faceLandmarks().firstOrNull()
                if (face != null && face.size > 1) {
                    val noseX = face[1].x() // 0.0 (left) .. 1.0 (right)
                    val targetSlot = when {
                        noseX < 0.38f -> 0
                        noseX > 0.62f -> 2
                        else -> 1
                    }
                    if (targetSlot != pendingFocusIndex) {
                        pendingFocusIndex = targetSlot
                        dwellStartTimestamp = now
                    } else if (abs(now - dwellStartTimestamp) >= dwellMs) {
                        onHeadFocusChanged(targetSlot)
                    }
                }
            }
        } finally {
            imageProxy.close()
        }
    }

    fun stop() {
        cameraProvider?.unbindAll()
        onCameraStateChanged(false)
        lastWristX = null
    }

    fun release() {
        stop()
        handLandmarker?.close()
        faceLandmarker?.close()
        analysisExecutor.shutdown()
    }
}
