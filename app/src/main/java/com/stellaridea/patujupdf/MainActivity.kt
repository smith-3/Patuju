package com.stellaridea.patujupdf

import android.Manifest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.navigation.compose.rememberNavController
import com.stellaridea.patujupdf.navigation.RootNavigationGraph
import com.stellaridea.patujupdf.ui.caseuses.pdfType.reportIee.ReportIeeScreen
import com.stellaridea.patujupdf.ui.theme.PatujuPDFTheme
import com.google.firebase.firestore.util.Executors
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.components.ActivityComponent
import java.util.concurrent.Executor

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        ActivityCompat.requestPermissions(
            this, arrayOf(Manifest.permission.RECORD_AUDIO,Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE),0
        )
        super.onCreate(savedInstanceState)
        setContent {
            PatujuPDFTheme(darkTheme = false){
                Surface(modifier = Modifier.background(MaterialTheme.colors.background)) {
                    val navController = rememberNavController()
                    //ReportIeeScreen(navController = navController)
                    RootNavigationGraph(navController)
                }
            }
        }
    }

    
}
