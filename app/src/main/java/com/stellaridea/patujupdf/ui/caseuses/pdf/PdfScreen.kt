package com.stellaridea.patujupdf.ui.caseuses.pdf

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.ui.caseuses.common.Barra
import com.stellaridea.patujupdf.ui.caseuses.common.ButtonIconX
import com.stellaridea.patujupdf.ui.caseuses.common.RowHome
import com.stellaridea.patujupdf.ui.caseuses.pdfType.reportIee.ButtonX
import com.stellaridea.patujupdf.ui.caseuses.pdfType.reportIee.Gallery

@Composable
fun PdfScreen(navController: NavHostController) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Barra(modifier = Modifier) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    RowHome(
                        modifier = Modifier.align(Alignment.CenterStart),
                        navHostController = navController
                    )
                }
            }
            ContentColumn(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState), navController
            )
        }
    }
}

@Composable
fun ContentColumn(modifier: Modifier, navController: NavHostController) {
    val gptViewModel: GptViewModel = hiltViewModel()

    // Usa un estado gestionado para las etiquetas
    val context = LocalContext.current
    var archivo by remember { mutableStateOf("") }//Contenido
    var pdfFormat by remember { mutableStateOf("") }//Contenido

    val labels = remember { mutableStateListOf<String>() }
    val parts = remember { mutableStateListOf<String>() }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextFieldPdf(label = "Nombre del Archivo", pdfFormat = pdfFormat,onChange = {archivo = it})
        TextFieldGpt(
            label = "Tema de investigacion",
            affair = "Generar Preguntas",
            color = MaterialTheme.colorScheme.tertiary,
            system = "Generas listas de preguntas que necesites del usuario para generar el pdf, la respuesta debe tener el siguiente formato abrir corchetes y separar cada elemento con comas ',' y cerrar corchetes, sin saltos de linea: [elemento1,elemento2,elemento3,maselementos]",
            onChange = {
                if (it != "") {
                    val newLabels = gptViewModel.processGptResponse(it)
                    if (newLabels != null) {
                        labels.clear()
                        labels.addAll(newLabels)
                    }
                }
            })
        // Usa el estado gestionado aquí
        labels.forEachIndexed { index, label ->
            TextFieldUser(label = label, delete = {
                labels.removeAt(index)
            }) {/*contenido del text*/}
        }

        TextFieldGpt(
            label = "Como quieres los titulos, subtitulos, etc",
            affair = "Generar un listado Titulos subtitulos sobre el tema",
            color = MaterialTheme.colorScheme.tertiary,
            system = "Generas listas titulos, subtitulos, al resputas debe cumplir con siguiente formato abrir corchetes y separar cada elemento con comas y cerrar corchetes, sin saltos de linea ejemplo: [titulo principal,introduccion,subtitulo,conclusion]",
            onChange = {
                if (it != "") {
                    val newParts = gptViewModel.processGptResponse(it)
                    if (newParts != null) {
                        parts.clear()
                        parts.addAll(newParts)
                    }
                }
            })
        // Usa el estado gestionado aquí
        parts.forEachIndexed { index, part ->
            TextFieldUser(label = part, system = "Actua como especificador de texto es decir si dicho titulo o subtitulo, como tambien el contenido del titulo o subtitulo debe estar: Alienado(Centrado, derecha, izquierda, justificado), Formato de texto(negrita, cursiva, subrayado), Tamaño(Grande, Intermedio, Mediano, normal)", delete = {
                labels.removeAt(index)
            }) {/*contenido del text*/}
        }
        CustomTextField(label = "Respuesta", content = pdfFormat, onChange = {pdfFormat = it}, buttonLeft = { /*TODO*/ }) {}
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
                    text = " GENERAR",
                    imageVector = Icons.Filled.PictureAsPdf,
                    clicked = gptViewModel.generarpdf
                ) {
                    pdfFormat = ""
                    gptViewModel.geterarPdf("Genera el informe con sus respectivos marcadores", context) { pdfFormat = it }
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


sealed class DocumentType(
    val label: String,
    initialMessage: String = ""
) {
    var message: MutableState<String> = mutableStateOf(initialMessage)
}

@Composable
fun TextFieldUser(
    label: String,
    delete: () -> Unit,
    system: String = "Respondes a las dudas del cliente con lenguaje natural, omite que no tienes datos actualizados, y responde que si no sabes algo que desconoces y que mejor te brinde informacion, tus respuestas deben ser super puntuales",
    onChange: (String) -> Unit,
) {
    var content by remember { mutableStateOf("") }//Contenido
    onChange(content)
    var chatbot by remember { mutableStateOf(false) }

    CustomTextField(label = label, content = content, onChange = { content = it }, buttonLeft = {
        IconButton(
            onClick = { delete() }) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Bottom",
                tint = MaterialTheme.colorScheme.tertiary
            )
        }
    }) {

        IconButton(
            onClick = { chatbot = !chatbot }) {
            if (chatbot) {
                Icon(
                    imageVector = Icons.Filled.MarkChatRead,
                    contentDescription = "Bottom",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.ChatBubble,
                    contentDescription = "Bottom",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
    if (chatbot) {
        TextFieldGpt(label = "Chat Patuju", ask = label, affair = label, system = system, onChange = {
            if (it != "") {
                content = it
            }
        })
    }

}

@Composable
fun TextFieldGpt(
    label: String,
    affair: String,
    color: Color = MaterialTheme.colorScheme.onPrimary,
    ask: String = "",
    system: String = "Respondes a las dudas del cliente con lenguaje natural, omite que no tienes datos actualizados, y responde que si no sabes algo que desconoces y que mejor te brinde informacion, tus respuestas deben ser super puntuales",
    onChange: (String) -> Unit
) {
    var content by remember { mutableStateOf(ask) }//Contenido
    var res by remember { mutableStateOf("") }//Contenido
    var sending by remember { mutableStateOf(false) }
    val gptViewModel: GptViewModel = hiltViewModel()
    onChange(res)
    if(res != ""){
        res = ""
    }
    CustomTextField(
        label = label,
        content = content,
        color = color,
        onChange = { content = it },
        black = true,
        buttonLeft = {}
    ) {
        IconButton(
            enabled = content != "",
            onClick = {
                gptViewModel.askBotPro(system,
                    "Asunto: $affair, Message user: $content",
                    { sending = it }, { res = it }
                )
            }
        ) {
            if (sending) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .height(20.dp)
                        .width(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 4.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Send,
                    contentDescription = "Bottom",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTextField(
    label: String,
    content: String,
    onChange: (String) -> Unit,
    senitized: Boolean = false,
    black: Boolean = false,
    maxLines: Int = 10,
    color: Color = MaterialTheme.colorScheme.onPrimary,
    buttonLeft: @Composable () -> Unit,
    buttonRight: @Composable () -> Unit
) {
    val tint = if (black) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onPrimary
    }
    onChange(content)
    Box(modifier = Modifier.padding(6.dp)) {
        TextField(
            value = content,
            onValueChange = {
                val sanitizedInput = it.replace(" ", "_").replace("\n", "")
                onChange(
                    if (senitized) {
                        sanitizedInput
                    } else {
                        it
                    }
                )
            },
            label = { Text(label, color = tint) },
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = if (!black) {
                TextFieldDefaults.textFieldColors(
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
                )
            } else {
                TextFieldDefaults.textFieldColors(
                    textColor = MaterialTheme.colorScheme.primary,
                    containerColor = color,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    disabledIndicatorColor = color,
                    focusedIndicatorColor = color,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    cursorColor = Color.Gray,
                    selectionColors = TextSelectionColors(
                        MaterialTheme.colorScheme.primary,
                        color
                    )
                )
            },
            leadingIcon = {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    buttonLeft()
                    Record(tint) {
                        onChange(content + it)
                    }
                }
            },
            trailingIcon = {
                if (content.length > 23) {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        IconButton(
                            onClick = { onChange("") }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Bottom",
                                tint = tint
                            )
                        }

                        buttonRight()
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxHeight(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (content != "") {
                            IconButton(
                                onClick = { onChange("") }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Bottom",
                                    tint = tint
                                )
                            }
                        }
                        buttonRight()
                    }
                }
            },
            maxLines = maxLines
        )
    }
}

@Composable
fun Record(
    color: Color,
    onChangeValueAdd: (String) -> Unit
) {
    var recording by remember { mutableStateOf(false) }//Grabacion
    var trigger by remember { mutableStateOf(false) }//Grabacion
    val context = LocalContext.current
    val gptViewModel: GptViewModel = hiltViewModel()
    Column(
        modifier = Modifier
            .fillMaxHeight()
    ) {
        IconButton(
            onClick = {
                if (!trigger) {
                    gptViewModel.recordAudio(
                        context,
                        recording,
                        { recording = it },
                        { trigger = it },
                        { onChangeValueAdd(it) }
                    )
                }
            }
        ) {
            if (recording) {
                Icon(
                    imageVector = Icons.Rounded.Pause,
                    contentDescription = "Bottom",
                    tint = color
                )
            } else if (trigger) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .height(20.dp)
                        .width(20.dp),
                    color = color,
                    strokeWidth = 4.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Bottom",
                    tint = color
                )
            }
        }
    }
}

@Composable
fun TextFieldPdf(
    label: String,
    pdfFormat: String,
    onChange: (String) -> Unit
) {
    val pdfViewModel: PdfViewModel = hiltViewModel()
    var content by remember { mutableStateOf("") }//Contenido
    var clicked by remember { mutableStateOf(false) }//Grabacion
    Box(
        modifier = Modifier
            .padding(10.dp)
            .fillMaxWidth()
    ) {
        onChange(content)
        CustomTextField(
            label = label,
            content = content,
            onChange = { content = it },
            maxLines = 1,
            senitized = true,
            buttonLeft = {}
        ) {
            if(content != "") {
                IconButton(
                    onClick = { pdfViewModel.generateAdvancedPDF(pdfFormat,content) }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = "Bottom",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
