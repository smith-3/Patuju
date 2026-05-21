package com.stellaridea.patujupdf.ui.caseuses.pdfType.reportIee

import android.content.Context
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aallam.openai.api.BetaOpenAI
import com.aallam.openai.api.audio.TranscriptionRequest
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.file.FileSource
import com.aallam.openai.api.logging.LogLevel
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.LoggingConfig
import com.aallam.openai.client.OpenAI
import com.stellaridea.patujupdf.audio.AudioRecorder
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.ListItem
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Text
import com.itextpdf.layout.property.TextAlignment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okio.source
import java.io.File
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class PdfViewModel @Inject constructor() : ViewModel() {
    private var openAI = OpenAI(
        token = "YOUR_OPENAI_API_KEY",
        logging = LoggingConfig(LogLevel.All)
    )
    private var recorder: AudioRecorder? = null

    private var audiofile: File? = null
    var recording by mutableStateOf(false)
    var transcript by mutableStateOf(true)
    var resumen by mutableStateOf(true)
    var generarpdf by mutableStateOf(true)
    private val conf = "audio.mp3"
    private var info: String by mutableStateOf("")

    fun recordAudio(context: Context, onChage: (String) -> Unit) = viewModelScope.launch {
        try {
            if (recording) {
                recording = false
                transcript = false
                recorder?.stopRecord()
                loadInfo(audiofile, onChage)
            } else {
                if (recorder == null) {
                    recorder = AudioRecorder(context)
                }
                File(context.cacheDir, conf).also {
                    recorder?.startRecord(it)
                    audiofile = it
                    recording = true
                }
            }
        } catch (e: IOException) {
            info = "Error de flujo: ${e.message}"
        } catch (e: Exception) {
            info = "Error durante la grabación: ${e.message}"
        }
    }

    // Transcripción
    @OptIn(BetaOpenAI::class)
    private fun loadInfo(file: File?, onChage: (String) -> Unit) = viewModelScope.launch {
        while (!transcript) {  // Mientras no sea exitoso, sigue intentando
            try {
                file?.source()?.let {
                    val transcriptionRequest = TranscriptionRequest(
                        audio = FileSource(name = conf, source = it),
                        model = ModelId("whisper-1"),
                        language = "es"
                    )
                    val transcription = openAI.transcription(transcriptionRequest)
                    info = transcription.text
                    onChage(info)
                    transcript = true  // Si llegamos aquí, la operación fue exitosa
                }
            } catch (e: IOException) {
                print("Error de flujo durante la transcripción: ${e.message}")
                delay(500)  // Espera 3 segundos antes de volver a intentar
            } catch (e: Exception) {
                print("Error general durante la transcripción: ${e.message}")
                delay(500)  // Espera 3 segundos antes de volver a intentar
            }
        }
    }

    @OptIn(BetaOpenAI::class)
    fun resumir(text: String, onChage: (String) -> Unit) = viewModelScope.launch {
        resumen = false
        while (!resumen) {  // Mientras no sea exitoso, sigue intentando
            try {
                val textSystem = ChatMessage(
                    role = ChatRole.System,
                    content = "Eres un profesional explicando lo que necesitas de para hacer un buen informe de un tema en especifico"
                )
                val textChat = ChatMessage(
                    role = ChatRole.User,
                    content = "Organiza mejor la idea del tema de, destaca el formato de cada parrafo o linea: $text"
                )
                val chatRequest = ChatCompletionRequest(
                    model = ModelId("gpt-3.5-turbo"),
                    messages = listOf(textSystem, textChat)
                )

                var res =
                    openAI.chatCompletion(chatRequest).choices.first().message?.content.toString()
                onChage(res)
                resumen = true
            } catch (e: IOException) {
                print("Error de flujo durante el resumen: ${e.message}")
                delay(500)  // Espera 3 segundos antes de volver a intentar
            } catch (e: Exception) {
                print("Error general durante el resumen: ${e.message}")
                delay(500)  // Espera 3 segundos antes de volver a intentar
            }
        }
    }

    @OptIn(BetaOpenAI::class)
    fun geterarPdf(text: String, context: Context, name: String, onChage: (String) -> Unit) =
        viewModelScope.launch {
            generarpdf = false
            while (!generarpdf) {  // Mientras no sea exitoso, sigue intentando
                try {
                    val textSystem = ChatMessage(
                        role = ChatRole.System,
                        content = "Es un profesinal escribiendo informes formales, donde el titulo principal siempre centrado:" +
                                "Genera un informe con informacion real usando los siguientes marcadores:\n"+
                                "Toma en cuenta:solo puedes usar estos marcadores:"+
                                "Marcadores de estilo:\n" +
                                "[#]: Texto en negrita con tamaño de fuente de 24.\n" +
                                "[##]: Texto en negrita con tamaño de fuente de 18.\n" +
                                "[###]: Texto en negrita con tamaño de fuente de 14.\n" +
                                "Marcadores de alineación:\n" +
                                "[center]: Centra el texto.\n" +
                                "[left]: Alinea el texto a la izquierda.\n" +
                                "[right]: Alinea el texto a la derecha.\n" +
                                "[justified]: Justifica el texto.\n" +
                                "Otros marcadores:\n" +
                                "[list]: 1. Añade un margen izquierdo al texto, útil para listas.\n" +
                                "Funciones de texto que necesitan cerrar:\n" +
                                "[b]: negrita [/b]," +
                                "[i]: cursiva o italic [/i]," +
                                "[u]: subrayado [/u],")
                    val textChat = ChatMessage(
                        role = ChatRole.User,
                        content = "Titulo principal centrado,Titulos con negrita, subtitulos, subrrallados, titulo de introduccion cursiva y tambien su contenido,Contenido del informe debe ser de[respuesta debe ser solo el contenido con sus marcadores]: $text"
                    )
                    val chatRequest = ChatCompletionRequest(
                        model = ModelId("gpt-3.5-turbo"),
                        messages = listOf(textSystem, textChat)
                    )

                    var res =
                        openAI.chatCompletion(chatRequest).choices.first().message?.content.toString()
                    onChage(res)
                    generateAdvancedPDF(res, name)
                    generarpdf = true
                } catch (e: IOException) {
                    print("Error de flujo durante el resumen: ${e.message}")
                    delay(500)  // Espera 3 segundos antes de volver a intentar
                } catch (e: Exception) {
                    print("Error general durante el resumen: ${e.message}")
                    delay(500)  // Espera 3 segundos antes de volver a intentar
                }
            }
        }

    private fun generateAdvancedPDF(chatGPTText: String, name: String) {
        val document = initializeDocument(name)

        for (line in chatGPTText.split("\n")) {
            // Crea un nuevo objeto de párrafo para cada línea
            val paragraph = Paragraph()
            var content = StringBuilder()  // Variable para el contenido del párrafo

            // Divide la línea en segmentos basados en espacios (asumiendo que las instrucciones están separadas por espacios)
            var i = 0

            while (i < line.length) {
                when {
                    line.startsWith("[#]", i) -> {
                        paragraph.setBold().setFontSize(24f)
                        i += 3
                    }
                    line.startsWith("[##]", i) -> {
                        paragraph.setBold().setFontSize(18f)
                        i += 4
                    }
                    line.startsWith("[###]", i) -> {
                        paragraph.setBold().setFontSize(14f)
                        i += 5
                    }
                    line.startsWith("[center]", i) -> {
                        paragraph.setTextAlignment(TextAlignment.CENTER)
                        i += 8
                    }
                    line.startsWith("[left]", i) -> {
                        paragraph.setTextAlignment(TextAlignment.LEFT)
                        i += 6
                    }
                    line.startsWith("[right]", i) -> {
                        paragraph.setTextAlignment(TextAlignment.RIGHT)
                        i += 7
                    }
                    line.startsWith("[justified]", i) -> {
                        paragraph.setTextAlignment(TextAlignment.JUSTIFIED)
                        i += 11
                    }
                    line.startsWith("[list]", i) -> {
                        paragraph.setMarginLeft(25f)
                        i += 6
                    }
                    line.startsWith("[/#]", i) -> {
                        i += 4
                    }
                    line.startsWith("[/##]", i) -> {
                        i += 5
                    }
                    line.startsWith("[/###]", i) -> {
                        i += 6
                    }
                    line.startsWith("[/center]", i) -> {
                        i += 9
                    }
                    line.startsWith("[/left]", i) -> {
                        i += 7
                    }
                    line.startsWith("[/right]", i) -> {
                        i += 8
                    }
                    line.startsWith("[/justified]", i) -> {
                        i += 12
                    }
                    line.startsWith("[/list]", i) -> {
                        i += 7
                    }

                    else -> {
                        content.append(line[i])
                        i++
                    }
                }
            }
            paragraph.add(processText(content.toString()))
            document.add(paragraph)
        }
        document.close()
    }

    private fun initializeDocument(name: String): Document {
        val downloadsFolder =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsFolder, "$name.pdf")
        val pdfWriter = PdfWriter(file)
        val pdfDocument = PdfDocument(pdfWriter)
        return Document(pdfDocument)
    }

    private fun processText(line: String): Paragraph {
        val paragraph = Paragraph()
        var currentText = StringBuilder()
        var i = 0

        while (i < line.length) {
            when {
                line.startsWith("[b]", i) -> {
                    paragraph.add(Text(currentText.toString()))
                    currentText.clear()
                    i += 3
                }

                line.startsWith("[/b]", i) -> {
                    val textElement = Text(currentText.toString()).setBold()
                    paragraph.add(textElement)
                    currentText.clear()
                    i += 4
                }

                line.startsWith("[i]", i) -> {
                    paragraph.add(Text(currentText.toString()))
                    currentText.clear()
                    i += 3
                }

                line.startsWith("[/i]", i) -> {
                    val textElement = Text(currentText.toString()).setItalic()
                    paragraph.add(textElement)
                    currentText.clear()
                    i += 4
                }

                line.startsWith("[u]", i) -> {
                    paragraph.add(Text(currentText.toString()))
                    currentText.clear()
                    i += 3
                }

                line.startsWith("[/u]", i) -> {
                    val textElement = Text(currentText.toString()).setUnderline()
                    paragraph.add(textElement)
                    currentText.clear()
                    i += 4
                }

                else -> {
                    currentText.append(line[i])
                    i++
                }
            }
        }
        paragraph.add(Text(currentText.toString()))
        return paragraph
    }
}
