package com.stellaridea.patujupdf.ui.caseuses.pdfType.reportIee

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pages
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.stellaridea.patujupdf.ui.caseuses.common.Barra
import com.stellaridea.patujupdf.ui.caseuses.common.RowHome
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.hilt.navigation.compose.hiltViewModel
import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.ui.caseuses.common.ButtonIconX
import com.stellaridea.patujupdf.ui.caseuses.image.ImageViewModel
import com.stellaridea.patujupdf.utils.Constants

@Composable
fun ReportIeeScreen(navController: NavHostController) {
    val pdfViewModel: PdfViewModel = hiltViewModel()
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }

    var descripcion by remember { mutableStateOf("") }
    var pdfText by remember { mutableStateOf("") }
    var clickedMic by remember { mutableStateOf(false) }
    var clickedPDF by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            Barra(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    RowHome(
                        modifier = Modifier.align(Alignment.CenterStart),
                        navHostController = navController
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = "SOLICITA TU DOCUMENTO",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
                Titles(modifier = Modifier, title = " DATOS:")
                TextFieldX(label = "Nombre del Documento", name = name,validator = { !it.contains(" ") }) { name = it }
                TextFieldX(label = "Titulo del Informe", name = title) { title = it }
                TextFieldX(
                    label = "Descripción",
                    name = descripcion,
                    write_ai = !pdfViewModel.transcript && !pdfViewModel.recording
                ) {
                    descripcion = it
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ButtonRecord(clickedMic, LocalContext.current, { clickedMic = it }) {
                            descripcion += it
                        }
                        ButtonX(
                            modifier = Modifier,
                            text = "Resumir",
                            imageVector = Icons.Filled.Pages,
                            clicked = !pdfViewModel.resumen
                        ) {
                            pdfViewModel.resumir(descripcion) { descripcion = it }
                        }
                    }
                }

                Titles(modifier = Modifier, title = " IMAGENES ADICIONALES:")

                TextFieldX(
                    label = "INFORME",
                    name = pdfText,
                    write_ai = !pdfViewModel.generarpdf
                ) {
                    pdfText = it
                }
            }
            Barra(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                        .align(Alignment.CenterHorizontally),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    Gallery()
                    ButtonX(
                        modifier = Modifier,
                        text = " GENERAR PDF",
                        imageVector = Icons.Filled.PictureAsPdf,
                        clicked = !pdfViewModel.generarpdf
                    ) {
                        pdfViewModel.geterarPdf(descripcion, context, name) { pdfText = it }
                    }
                    ButtonIconX(modifier = Modifier, imageVector = Icons.Filled.Camera) {
                        navController.navigate(
                            "${Graph.CAMERA}/true"
                        )
                    }

                }
            }

        }
    }

}

@Composable
fun Gallery(viewModel: ImageViewModel = hiltViewModel()) {
    val galleryLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { imageUri ->
            imageUri?.let {
                viewModel.addImageToStorage(imageUri)
            }
        }

    ButtonIconX(
        modifier = Modifier,
        imageVector = Icons.Filled.ImageSearch
    ) {
        galleryLauncher.launch(Constants.ALL_IMAGES)
    }
}

@Composable
fun ButtonRecord(
    clickedMic: Boolean,
    context: Context,
    onChange: (Boolean) -> Unit,
    onChageText: (String) -> Unit
) {
    val pdfViewModel: PdfViewModel = hiltViewModel()
    ButtonX(
        modifier = Modifier,
        text = if (clickedMic) "Detener" else "Iniciar",
        imageVector = Icons.Filled.Mic,
        clicked = clickedMic
    ) {
        onChange(!clickedMic)
        pdfViewModel.recordAudio(context, onChageText)
    }
}

@Composable
fun ButtonX(
    modifier: Modifier,
    text: String,
    imageVector: ImageVector,
    clicked: Boolean,
    action: () -> Unit
) {
    Box(
        modifier = modifier
            .width(175.dp)
            .height(55.dp)
    ) {
        Button(
            onClick = { action() },
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.onSecondary,
                contentColor = MaterialTheme.colorScheme.primary,
                disabledContentColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                Icon(
                    imageVector = imageVector,
                    contentDescription = "Bottom",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    modifier = modifier.align(Alignment.CenterVertically),
                    text = "$text ",
                    color = MaterialTheme.colorScheme.primary
                )
                if (clicked) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .height(20.dp)
                            .width(20.dp),
                        color = Color.White,
                        strokeWidth = 4.dp
                    )
                }
            }
        }
    }
}

@Composable
fun Titles(modifier: Modifier, title: String) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Text(
            modifier = Modifier.align(Alignment.TopStart),
            text = title,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextFieldX(
    label: String,
    name: String,
    write_ai: Boolean = false,
    validator: (String) -> Boolean = { true },
    onChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .padding(10.dp)
            .fillMaxWidth()
            .clickable {
            }
    ) {
        TextField(
            value = name,
            onValueChange = { if (validator(it)) {
                onChange(it)
            } },
            label = { Text(label) },
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            shape = RoundedCornerShape(20.dp),
            colors = TextFieldDefaults.textFieldColors(
                textColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.secondary,
                focusedLabelColor = MaterialTheme.colorScheme.onPrimary,
                disabledIndicatorColor = MaterialTheme.colorScheme.primary,
                focusedIndicatorColor = MaterialTheme.colorScheme.onPrimary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
                cursorColor = Color.Gray,
                selectionColors = TextSelectionColors(
                    MaterialTheme.colorScheme.onPrimary,
                    MaterialTheme.colorScheme.primary
                )
            ),
            trailingIcon = {
                if (write_ai) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .height(20.dp)
                            .width(20.dp)
                            .align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 4.dp
                    )
                }
            }
        )
    }
}