package com.stellaridea.patujupdf.ui.caseuses.login

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person2
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.stellaridea.patujupdf.R
import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.ui.caseuses.common.TransparentButton
import com.stellaridea.patujupdf.ui.theme.PatujuPDFTheme
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.delay


@Composable
fun SingUpScreen(
    navController: NavHostController
) {
    val colors = listOf(
        Color(0xFFE91E36),
        Color.Black,
        Color(0xFFFF9800)
    )
    val currentColorIndex = remember { mutableStateOf(0) }
    val backgroundColor = colors[currentColorIndex.value]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
            LogoApp(
                modifier = Modifier
                    .padding(70.dp)
                    .align(Alignment.TopCenter)
            )
            Inferior(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                navController
            )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            currentColorIndex.value = (currentColorIndex.value + 1) % colors.size
        }
    }
}

@Composable
fun LogoApp(modifier: Modifier) {
    Box(modifier = modifier.size(width = 500.dp, height = 600.dp)) {
        Image(
            painter = painterResource(id = R.drawable.logo_transparent),
            contentDescription = "logo",
            modifier = Modifier
                .align(Alignment.Center)
                .size(120.dp)
        )
    }
}

@Composable
fun Inferior(modifier: Modifier, navController: NavHostController,viewModel: SingUpViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    var clicked by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .height(170.dp),
        shape = RoundedCornerShape(topEnd = 50.dp, topStart = 50.dp),
        color = Color.White
    ) {
        Column(modifier = modifier.padding(25.dp)) {
            GoogleButton(modifier = modifier, navController, viewModel)
            TransparentButton(
                modifier = modifier,
                text = "  Anonimo",
                isImageVector = true,
                imageVector = Icons.Filled.Person2,
                color = Color(0xFFE91E36),
                colorText = Color.White,
                clicked = clicked,
                action = {
                    clicked = true
                    clicked = viewModel.loginAnimation { navController.navigate(Graph.PRESENTATION) }
                }
            )
        }
    }
}

@Composable
fun GoogleButton(modifier: Modifier, navController: NavHostController,viewModel: SingUpViewModel) {
    val token = "1088420792525-4bhqdt6grgn6j50jf7n24l90d70fv0iu.apps.googleusercontent.com"
    val context = LocalContext.current
    var clicked by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = {
            val task = GoogleSignIn.getSignedInAccountFromIntent(it.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                clicked = viewModel.loginGoogle(credential) { navController.navigate(Graph.PRESENTATION) }
            } catch (ex: Exception) {
                Log.d("PatujuPDF", "Google fall")
                clicked = false
            }
        })

    TransparentButton(
        modifier = modifier,
        text = "   Continua con Google",
        isImageVector = false,
        imagePainter = painterResource(R.drawable.google),
        color = Color.Black,
        colorText = Color.White,
        clicked = clicked,
        action = {
            clicked = true
            val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(token)
                .requestEmail()
                .build()
            val googleSingInClient = GoogleSignIn.getClient(context, options)
            googleSingInClient.signOut()
            launcher.launch(googleSingInClient.signInIntent)
        }
    )
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PatujuPDFTheme(
        content = {
            val navController = rememberNavController()
            SingUpScreen(navController)
        }
    )
}