package com.stellaridea.patujupdf.ui.caseuses.user

import android.content.res.Resources.Theme
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.rememberScaffoldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.stellaridea.patujupdf.R

import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.ui.caseuses.common.Barra
import com.stellaridea.patujupdf.ui.caseuses.common.RowHome
import com.stellaridea.patujupdf.ui.caseuses.common.TransparentButton
import com.stellaridea.patujupdf.ui.caseuses.image.AddImageToStorage
import com.stellaridea.patujupdf.ui.caseuses.image.ImageViewModel
import com.stellaridea.patujupdf.ui.theme.PatujuPDFTheme
import com.stellaridea.patujupdf.utils.Constants.ALL_IMAGES

@Composable
fun UserScreen(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column() {
            Barra(modifier = Modifier) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    RowHome(
                        modifier = Modifier.align(Alignment.CenterStart),
                        navHostController = navController
                    )
                }
            }


            Box(
                modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    InfoUser()

                    Spacer(modifier = Modifier.height(15.dp))
                    Text(
                        text = "Usuario PtujuPDF",
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "usuarioPatujuPDF@gmail.com",
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    //Parte inferior de Navegacion
                    Box(modifier = Modifier.padding(10.dp).fillMaxSize().align(Alignment.Start)) {
                        val myListEm = listOf(
                            ButtonProfile.Acerca,
                            ButtonProfile.Preferencias,
                            ButtonProfile.Suscripcion,
                            ButtonProfile.Ayuda,
                            ButtonProfile.Evaluar,
                            ButtonProfile.Compartir,
                            ButtonProfile.CerrarSesion
                        )
                        LazyColumn(modifier = Modifier.align(Alignment.TopStart)) {
                            items(myListEm) { name ->
                                ButtonBox(
                                    image = name.image,
                                    text = name.title
                                ) { navController.navigate(name.rute) }
                            }
                        }
                    }
                }
            }
        }
    }

}

@Composable
fun ButtonBox(image: ImageVector, text: String, action: () -> Unit) {
    Box(modifier = Modifier
        .fillMaxWidth().height(60.dp)
        .clickable { action() }) {
        Row(modifier = Modifier.fillMaxSize(),verticalAlignment = Alignment.CenterVertically) {
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = image,
                contentDescription = "Bottom",
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                modifier = Modifier.align(Alignment.CenterVertically),
                text = text,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun InfoUser(viewModel: ImageViewModel = hiltViewModel()) {

    val galleryLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { imageUri ->
            imageUri?.let {
                viewModel.addImageToStorage(imageUri)
            }
        }

    Box(modifier = Modifier.padding(10.dp)) {
        Image(
            painter = painterResource(id = R.drawable.logoblack),
            contentDescription = "perfil",
            modifier = Modifier
                .padding(top = 20.dp, start = 10.dp)
                .size(100.dp)
                .clip(CircleShape)
                .border(
                    2.dp,
                    MaterialTheme.colorScheme.onPrimary,
                    CircleShape
                )
                .background(MaterialTheme.colorScheme.primary)
                .align(Alignment.Center),
            contentScale = ContentScale.Crop
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(30.dp)
                .clickable {
                    galleryLauncher.launch(ALL_IMAGES)
                },
            shape = RoundedCornerShape(50.dp),
            color = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Boton EDIT",
                modifier = Modifier
                    .align(
                        Alignment.Center
                    )
                    .padding(5.dp)
                    .background(Color.Transparent),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }

    AddImageToStorage(addImageToDatabase = { downloadUrl ->
        viewModel.addImageToDatabase(
            downloadUrl
        )
    })
}


sealed class ButtonProfile(
    val title: String,
    val rute: String,
    val image: ImageVector,
) {
    object Acerca : ButtonProfile("Acerca de PatujuPDF", "", Icons.Default.Info)
    object Preferencias : ButtonProfile("Preferencias", "", Icons.Default.Settings)
    object Suscripcion : ButtonProfile("Suscripcion", "", Icons.Default.Subscriptions)
    object Ayuda : ButtonProfile("Ayuda", "", Icons.Default.Help)
    object Evaluar : ButtonProfile("Evaluar la Aplicacion", "", Icons.Default.Star)
    object Compartir : ButtonProfile("Compartir Aplicacion", "", Icons.Default.Share)
    object CerrarSesion : ButtonProfile("Cerrar Sesión", Graph.EXIT, Icons.Rounded.ExitToApp)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PatujuPDFTheme() {
        val navController = rememberNavController()

        UserScreen(navController)
    }
}
