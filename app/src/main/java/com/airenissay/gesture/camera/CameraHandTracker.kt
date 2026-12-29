package com.airenissay.gesture.camera

import android.content.Context
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.airenissay.gesture.domain.model.CameraSettings
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CameraHandTracker(
    private val context: Context,
    private val handLandmarkerHelper: HandLandmarkerHelper,
    private val onCameraReady: () -> Unit,
    private val onCameraError: (String) -> Unit
) {
    private var cameraProvider: ProcessCameraProvider? = null
    private var analysisExecutor: ExecutorService? = null

    @Volatile
    private var minFrameIntervalMs: Long = 40L

    @Volatile
    private var lastProcessedMs: Long = 0L

    fun start(lifecycleOwner: LifecycleOwner, settings: CameraSettings) {
        updateSettings(settings)
        val executor = Executors.newSingleThreadExecutor()
        analysisExecutor = executor

        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                bindAnalysisUseCase(provider, lifecycleOwner, settings, executor)
                onCameraReady()
            } catch (e: Exception) {
                onCameraError(e.message ?: "Camera unavailable")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun updateSettings(settings: CameraSettings) {
        val fps = settings.targetFps.coerceIn(10, 30)
        minFrameIntervalMs = (1000L / fps)
        handLandmarkerHelper.updateSettings(settings.detectionConfidence, settings.selectedHand)
    }

    private fun bindAnalysisUseCase(
        provider: ProcessCameraProvider,
        lifecycleOwner: LifecycleOwner,
        settings: CameraSettings,
        executor: ExecutorService
    ) {
        provider.unbindAll()

        val targetSize = Size(settings.resolutionPreset.width, settings.resolutionPreset.height)
        val resolutionSelector = ResolutionSelector.Builder()
            .setResolutionStrategy(
                ResolutionStrategy(
                    targetSize,
                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                )
            )
            .build()

        val imageAnalysis = ImageAnalysis.Builder()
            .setResolutionSelector(resolutionSelector)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .build()

        imageAnalysis.setAnalyzer(executor) { imageProxy ->
            val now = android.os.SystemClock.uptimeMillis()
            if (now - lastProcessedMs >= minFrameIntervalMs) {
                lastProcessedMs = now
                handLandmarkerHelper.detectLiveFrame(imageProxy)
            } else {
                imageProxy.close()
            }
        }

        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
        if (!provider.hasCamera(cameraSelector)) {
            onCameraError("Front camera not available")
            return
        }

        provider.bindToLifecycle(lifecycleOwner, cameraSelector, imageAnalysis)
    }

    fun stop() {
        try {
            cameraProvider?.unbindAll()
        } catch (_: Exception) {
        } finally {
            cameraProvider = null
        }
        analysisExecutor?.shutdownNow()
        analysisExecutor = null
    }
}
