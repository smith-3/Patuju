package com.stellaridea.patujupdf.ui.caseuses.camera


import android.content.Context
import android.media.MediaPlayer
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.stellaridea.patujupdf.R
import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.ui.caseuses.common.Barra
import com.stellaridea.patujupdf.ui.caseuses.common.ButtonIconX
import com.stellaridea.patujupdf.ui.caseuses.common.RowHome
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Composable
fun CameraScreen(navController: NavHostController, value: Boolean) {
    val cameraViewModel: CameraViewModel = hiltViewModel()
    val cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    val file = File.createTempFile("img", ".jpg")
    val context = LocalContext.current
    val cameraController = remember { LifecycleCameraController(context) }

    val currentCameraSelector = if (value) {
        CameraSelector.DEFAULT_BACK_CAMERA
    } else {
        CameraSelector.DEFAULT_FRONT_CAMERA
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Barra(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                RowHome(
                    modifier = Modifier.align(Alignment.CenterStart),
                    navHostController = navController
                )
            }
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            CameraPreview(
                imageCapture = cameraViewModel.imageCapture,
                cameraSelector = currentCameraSelector,
                cameraController = cameraController
            )
        }

        Barra(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                        .align(Alignment.Center),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    ButtonIconX(
                        modifier = Modifier,
                        imageVector = Icons.Filled.Cameraswitch
                    ) {
                        val newValue = !value
                        navController.popBackStack()
                        navController.navigate("${Graph.CAMERA}/${newValue}")
                    }
                    ButtonIconX(
                        modifier = Modifier,
                        imageVector = Icons.Filled.DocumentScanner
                    ) {}

                    ButtonIconX(
                        modifier = Modifier,
                        imageVector = Icons.Filled.Camera,
                        color = MaterialTheme.colorScheme.onPrimary,
                        colorIcon = MaterialTheme.colorScheme.primary
                    ) {
                        cameraViewModel.captureImage(context, cameraExecutor, file)
                        // Reproduce el sonido de la cámara
                        val mediaPlayer = MediaPlayer.create(context, R.raw.camera_click)
                        mediaPlayer.start()

                        // Opcional: Libera los recursos del MediaPlayer una vez que se ha reproducido el sonido
                        mediaPlayer.setOnCompletionListener { mp ->
                            mp.release()
                        }
                    }

                    ButtonIconX(modifier = Modifier, imageVector = Icons.Filled.FlashOff) {
                        cameraViewModel.toggleFlashMode()
                    }
                    ButtonIconX(modifier = Modifier, imageVector = Icons.Filled.Image) {}

                }
            }
        }
    }
}

@Composable
fun CameraPreview(
    imageCapture: ImageCapture,
    cameraSelector: CameraSelector,
    cameraController: LifecycleCameraController
) {
    val cameraViewModel: CameraViewModel = hiltViewModel()
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    AndroidView(factory = { context ->
        val previewView = PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }.also { previewView ->
            previewView.controller = cameraController
            cameraController.bindToLifecycle(lifecycleOwner)
        }

        val previewUseCase = Preview.Builder()
            .build()
        previewUseCase.setSurfaceProvider(previewView.surfaceProvider)
        coroutineScope.launch {
            val cameraProvider = context.cameraProvider()
            cameraProvider.unbindAll()
            val camera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                previewUseCase,
                imageCapture
            )
            cameraViewModel.cameraControl = camera.cameraControl
        }
        previewView
    })
}

suspend fun Context.cameraProvider(): ProcessCameraProvider = suspendCancellableCoroutine { cont ->
    val listenableFuture = ProcessCameraProvider.getInstance(this)
    listenableFuture.addListener({
        cont.resume(listenableFuture.get())
    }, ContextCompat.getMainExecutor(this))
}
