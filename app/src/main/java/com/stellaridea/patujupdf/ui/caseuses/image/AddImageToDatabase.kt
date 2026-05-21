package com.stellaridea.patujupdf.ui.caseuses.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import com.stellaridea.patujupdf.modulo.Response.Loading
import com.stellaridea.patujupdf.modulo.Response.Success
import com.stellaridea.patujupdf.modulo.Response.Failure
import com.stellaridea.patujupdf.ui.caseuses.common.MyProgressBar

@Composable
fun AddImageToDatabase(
    viewModel: ImageViewModel = hiltViewModel(),
    action: (isImageAddedToDatabase: Boolean)->Unit
){
    when(val addImageToDatabaseResponse = viewModel.addImageToDatabaseResponse){
        is Loading -> MyProgressBar()
        is Success -> addImageToDatabaseResponse.data?.let{isImageAddedToDatabase->
            LaunchedEffect(isImageAddedToDatabase){
                action(isImageAddedToDatabase)
            }
        }
        is Failure -> print(addImageToDatabaseResponse.e)
    }
}