package com.stellaridea.patujupdf.ui.caseuses.image

import androidx.compose.runtime.Composable
import com.stellaridea.patujupdf.modulo.Response.Loading
import com.stellaridea.patujupdf.modulo.Response.Success
import com.stellaridea.patujupdf.modulo.Response.Failure
import androidx.hilt.navigation.compose.hiltViewModel
import com.stellaridea.patujupdf.ui.caseuses.common.MyProgressBar

@Composable
fun GetImageFromDatabase(
    viewModel: ImageViewModel = hiltViewModel(),
    createImageContent: @Composable (imageUrl: String)->Unit
){
    when(val getImageFromDatabaseResponse = viewModel.getImageFromDatabaseResponse){
        is Loading -> MyProgressBar()
        is Success -> getImageFromDatabaseResponse.data?.let{imageUrl->createImageContent(imageUrl)}
        is Failure -> print(getImageFromDatabaseResponse.e)
    }
}