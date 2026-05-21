package com.stellaridea.patujupdf.ui.caseuses.start

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.stellaridea.patujupdf.ui.caseuses.common.MyProgressBar

@Composable
fun StartScreen(navController: NavController) {
    val startViewModel: StartViewModel = hiltViewModel()

    startViewModel.checkUserStatus(navController)
    // Lógica de progreso y permisos aquí.
    MyProgressBar()
}
