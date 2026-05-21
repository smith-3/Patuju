package com.stellaridea.patujupdf.ui.caseuses.common

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.navigation.GraphRoot
import com.stellaridea.patujupdf.ui.caseuses.login.SingUpViewModel

@Composable
fun Exit(navController: NavHostController, viewModel: SingUpViewModel = androidx.lifecycle.viewmodel.compose.viewModel()){
    viewModel.signOut {
        navController.navigate(GraphRoot.LOGIN){
            popUpTo(navController.graph.startDestinationId)
            launchSingleTop = true
        }
    }
}