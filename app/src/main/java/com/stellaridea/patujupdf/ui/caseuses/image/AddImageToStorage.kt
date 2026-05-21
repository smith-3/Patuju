package com.stellaridea.patujupdf.ui.caseuses.image

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import com.stellaridea.patujupdf.modulo.Response
import com.stellaridea.patujupdf.ui.caseuses.common.MyProgressBar

@Composable
fun AddImageToStorage(
    viewModel: ImageViewModel = hiltViewModel(),
    addImageToDatabase: (downloadUrl: Uri) -> Unit
) {
    when (val addImageStorageResponse = viewModel.addImageToStorageResponse) {
        is Response.Loading -> MyProgressBar()
        is Response.Success -> addImageStorageResponse.data?.let { downloadUrl ->
            LaunchedEffect(downloadUrl){
                addImageToDatabase(downloadUrl)
            }
        }
        is Response.Failure -> print(addImageStorageResponse.e)
    }
}