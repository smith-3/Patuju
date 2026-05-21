package com.stellaridea.patujupdf.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import com.stellaridea.patujupdf.ui.caseuses.camera.CameraScreen
import com.stellaridea.patujupdf.ui.caseuses.carrusel.CarruselScreen
import com.stellaridea.patujupdf.ui.caseuses.common.Exit
import com.stellaridea.patujupdf.ui.caseuses.documenType.DocumentTypeScreen
import com.stellaridea.patujupdf.ui.caseuses.home.HomeScreen
import com.stellaridea.patujupdf.ui.caseuses.login.SingUpScreen
import com.stellaridea.patujupdf.ui.caseuses.pdf.PdfScreen
import com.stellaridea.patujupdf.ui.caseuses.pdfType.reportIee.ReportIeeScreen
import com.stellaridea.patujupdf.ui.caseuses.user.UserScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun RootNavigationGraph(navController: NavHostController) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    val startDestination = if (currentUser == null) GraphRoot.LOGIN else GraphRoot.HOME

    NavHost(
        navController = navController,
        route = GraphRoot.ROOT,
        startDestination = GraphRoot.HOME
    ) {
        homeNav(navController)
        composable(route = GraphRoot.LOGIN) {
            SingUpScreen(navController)
        }
    }
}

fun NavGraphBuilder.homeNav(navController: NavHostController) {
    navigation(
        startDestination = Graph.HOME,
        route = GraphRoot.HOME
    ) {
        composable(route = Graph.PROFILE) {
            UserScreen(navController)
        }
        composable(route = Graph.HOME) {
            HomeScreen(navController)
        }
        composable(route = Graph.PDF_TYPE_SELECTION) {
            DocumentTypeScreen(navController)
        }
        composable(route = Graph.REPORT_IEE) {
            ReportIeeScreen(navController = navController)
        }
        composable(route = Graph.MORE_OPTIONS) {
            //MoreOptionsScreen(navController)
        }
        composable(route = Graph.RECENT_PDFS) {
            //RecentPDFsScreen(navController)
        }
        composable(
            route = "${Graph.CAMERA}/{valor}",
            arguments = listOf(navArgument("valor") { type = NavType.BoolType })
        ) { backStackEntry ->
            CameraScreen(
                navController = navController,
                backStackEntry.arguments?.getBoolean("valor") ?: true
            )
        }
        composable(route = Graph.SEARCH_DOCUMENT) {
            //CameraScreen(navController)
        }
        composable(route = Graph.PDF_CREATE) {
            PdfScreen(navController = navController)
        }
        composable(route = Graph.EXIT) {
            Exit(navController)
        }
    }

}

object GraphRoot {
    const val ROOT = "root"
    const val LOGIN = "loginRoot"
    const val HOME = "homeRoot"
    const val PROFILE = "profileRoot"
}

object Graph {
    const val EXIT = "exitGraph"
    const val AUTHENTICATION = "authGraph"
    const val PRESENTATION = "presentation"
    const val HOME = "homeGraph"
    const val LOGIN = "login"
    const val PDF_CREATE = "register"
    const val GOOGLE_LOGIN = "googleLogin"
    const val REPORT_IEE = "reportIee"
    const val PDF_TYPE_SELECTION = "pdfTypeSelection"
    const val DOCUMENT_GENERATOR = "documentGenerator"
    const val MORE_OPTIONS = "moreOptions"
    const val RECENT_PDFS = "recentPDFs"
    const val PROFILE = "profile"
    const val HELP = "help"
    const val ABOUT = "about"
    const val PREFERENCES = "preferences"
    const val CAMERA = "camera"
    const val SEARCH_DOCUMENT = "searchDocument"
    const val GALLERY = "galleryImage"
}
