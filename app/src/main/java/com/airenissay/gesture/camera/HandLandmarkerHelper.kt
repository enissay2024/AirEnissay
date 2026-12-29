package com.airenissay.gesture.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import androidx.camera.core.ImageProxy
import com.airenissay.gesture.domain.model.HandLandmarkPoint
import com.airenissay.gesture.domain.model.HandSide
import com.airenissay.gesture.domain.model.TrackedHand
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult

class HandLandmarkerHelper(
    private val context: Context,
    private val onResult: (TrackedHand?) -> Unit,
    private val onError: (String) -> Unit
) {
    private var handLandmarker: HandLandmarker? = null
    private var selectedHand: HandSide = HandSide.RIGHT
    private var minConfidence: Float = 0.6f

    @Volatile
    private var isClosed = false

    fun initialize(confidence: Float, handSide: HandSide): Boolean {
        minConfidence = confidence.coerceIn(0.3f, 0.95f)
        selectedHand = handSide
        clear()
        isClosed = false

        return try {
            val baseOptions = BaseOptions.builder()
                .setDelegate(Delegate.CPU)
                .setModelAssetPath("hand_landmarker.task")
                .build()

            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setMinHandDetectionConfidence(minConfidence)
                .setMinTrackingConfidence(minConfidence)
                .setMinHandPresenceConfidence(minConfidence)
                .setNumHands(1)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setResultListener { result, _ -> handleResult(result) }
                .setErrorListener { error ->
                    onError(error.message ?: "MediaPipe error")
                }
                .build()

            handLandmarker = HandLandmarker.createFromOptions(context, options)
            true
        } catch (e: Exception) {
            onError(e.message ?: "Failed to initialize HandLandmarker")
            false
        }
    }

    fun updateSettings(confidence: Float, handSide: HandSide) {
        selectedHand = handSide
        if (kotlin.math.abs(minConfidence - confidence) > 0.05f) {
            initialize(confidence, handSide)
        }
    }

    fun detectLiveFrame(imageProxy: ImageProxy) {
        if (isClosed) {
            imageProxy.close()
            return
        }
        val landmarker = handLandmarker
        if (landmarker == null) {
            imageProxy.close()
            return
        }

        try {
            val bitmap = imageProxy.toBitmap()
            val rotation = imageProxy.imageInfo.rotationDegrees
            val rotatedBitmap = if (rotation != 0) {
                val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                    .also { if (it !== bitmap) bitmap.recycle() }
            } else {
                bitmap
            }

            val mpImage = BitmapImageBuilder(rotatedBitmap).build()
            val frameTime = SystemClock.uptimeMillis()
            landmarker.detectAsync(mpImage, frameTime)
        } catch (e: Exception) {
            onError(e.message ?: "Frame processing error")
        } finally {
            imageProxy.close()
        }
    }

    private fun handleResult(result: HandLandmarkerResult) {
        if (isClosed) return
        val landmarksList = result.landmarks()
        if (landmarksList.isNullOrEmpty()) {
            onResult(null)
            return
        }

        val firstHandLandmarks = landmarksList[0]
        val handednessCategories = result.handednesses().firstOrNull()
        val category = handednessCategories?.firstOrNull()
        val detectedSide = when (category?.categoryName()?.lowercase()) {
            "left" -> HandSide.LEFT
            else -> HandSide.RIGHT
        }

        // Front camera image is mirrored, so MediaPipe's reported handedness may be inverted depending on device.
        // We emit the tracked hand with confidence; if the user explicitly filters, we allow tracking smoothly.
        val points = firstHandLandmarks.map { lm ->
            HandLandmarkPoint(x = lm.x(), y = lm.y(), z = lm.z())
        }
        val tracked = TrackedHand(
            landmarks = points,
            handSide = detectedSide,
            confidence = category?.score() ?: 0.8f,
            timestampMs = SystemClock.uptimeMillis()
        )
        onResult(tracked)
    }

    fun clear() {
        isClosed = true
        try {
            handLandmarker?.close()
        } catch (_: Exception) {
        } finally {
            handLandmarker = null
        }
    }
}
