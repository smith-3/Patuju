package com.stellaridea.patujupdf.ui.caseuses.image

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.stellaridea.patujupdf.utils.Constants

@Composable
fun AbrirGaleria(viewModel: ImageViewModel = hiltViewModel()){
    val galleryLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { imageUri ->
            imageUri?.let {
                viewModel.addImageToStorage(imageUri)
            }
        }
    galleryLauncher.launch(Constants.ALL_IMAGES)
}