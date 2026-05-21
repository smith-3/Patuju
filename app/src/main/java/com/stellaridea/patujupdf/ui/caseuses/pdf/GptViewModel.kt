package com.stellaridea.patujupdf.ui.caseuses.pdf

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okio.source
import java.io.File
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class GptViewModel @Inject constructor() : ViewModel() {
    private var openAI = OpenAI(
        token = "YOUR_OPENAI_API_KEY",
        logging = LoggingConfig(LogLevel.All)
    )
    var generarpdf by mutableStateOf(false)


    @OptIn(BetaOpenAI::class)
    private var chatHistory = mutableListOf<ChatMessage>()
    private val conf = "audio.mp3"
    private var info: String by mutableStateOf("")

    private var recorder: AudioRecorder? = null
    private var audiofile: File? = null

    fun recordAudio(
        context: Context,
        rec: Boolean,
        onChangeRec: (Boolean) -> Unit,
        onChangeTrigger: (Boolean) -> Unit,
        onChange: (String) -> Unit
    ) = viewModelScope.launch {
        try {
            if (rec) {
                onChangeRec(!rec)
                recorder?.stopRecord()
                loadInfo(audiofile, onChangeTrigger, onChange)
            } else {
                if (recorder == null) {
                    recorder = AudioRecorder(context)
                }
                File(context.cacheDir, conf).also {
                    recorder?.startRecord(it)
                    audiofile = it
                    onChangeRec(!rec)
                }
            }
        } catch (e: IOException) {
            info = "Error de flujo: ${e.message}"
        } catch (e: Exception) {
            info = "Error durante la grabación: ${e.message}"
        }
    }

    @OptIn(BetaOpenAI::class)
    private fun loadInfo(
        file: File?,
        onChangeTrigger: (Boolean) -> Unit,
        onChange: (String) -> Unit
    ) = viewModelScope.launch {
        var transcript = true
        onChangeTrigger(true)
        while (transcript) {
            try {
                file?.source()?.let {
                    val transcriptionRequest = TranscriptionRequest(
                        audio = FileSource(name = conf, source = it),
                        model = ModelId("whisper-1"),
                        language = "es"
                    )
                    val transcription = openAI.transcription(transcriptionRequest)
                    info = transcription.text
                    onChange(info)
                    transcript = false  // Si llegamos aquí, la operación fue exitosa
                    onChangeTrigger(false)
                }
            } catch (e: IOException) {
                print("Error de flujo durante la transcripción: ${e.message}")
                delay(100)
            } catch (e: Exception) {
                print("Error general durante la transcripción: ${e.message}")
                delay(100)
            }
        }
    }

    @OptIn(BetaOpenAI::class)
    fun askBot(message: String, onChangeTrigger: (Boolean) -> Unit, onChange: (String) -> Unit) =
        viewModelScope.launch {
            var resumen = true
            onChangeTrigger(true)
            while (resumen) {  // Mientras no sea exitoso, sigue intentando
                try {
                    val textSystem = ChatMessage(
                        role = ChatRole.System,
                        content = "Eres un chat bot, asistente llamado Patuju, que ayuda a al usuario a expresar lo que necesita referente a su tarea, ya sea nombres creativos, listado de puntos a investigar sobre un tema, por donde debe empezar, cual seria al mejor estructura de investigacion o el nombre mas adecuado para ciertas cosas, de respuesta algo conciso directo, no comentes la respuesta, solo pon el nombre, o la lista, o el conjunto de solicitudes, pero ser directo"
                    )
                    val textChat = ChatMessage(
                        role = ChatRole.User,
                        content = message
                    )
                    val chatRequest = ChatCompletionRequest(
                        model = ModelId("gpt-3.5-turbo"),
                        messages = listOf(textSystem, textChat)
                    )

                    var res =
                        openAI.chatCompletion(chatRequest).choices.first().message?.content.toString()
                    onChange(res)
                    resumen = false
                    onChangeTrigger(false)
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
    fun askBotPro(
        systemChat: String,
        message: String,
        onChangeTrigger: (Boolean) -> Unit,
        onChange: (String) -> Unit
    ) = viewModelScope.launch {
        // Añadir el mensaje del sistema y del usuario al historial
        chatHistory.add(ChatMessage(role = ChatRole.System, content = systemChat))
        chatHistory.add(ChatMessage(role = ChatRole.User, content = message))

        var resumen = true
        onChangeTrigger(true)
        while (resumen) {  // Mientras no sea exitoso, sigue intentando
            try {
                val chatRequest = ChatCompletionRequest(
                    model = ModelId("gpt-3.5-turbo"),
                    messages = chatHistory  // Utilizar el historial de chat
                )

                val res =
                    openAI.chatCompletion(chatRequest).choices.first().message?.content.toString()

                // Añadir el mensaje del bot al historial
                chatHistory.add(ChatMessage(role = ChatRole.Assistant, content = res))

                onChange(res)
                resumen = false
                onChangeTrigger(false)
            } catch (e: IOException) {
                print("Error de flujo durante el resumen: ${e.message}")
                delay(500)  // Espera 0.5 segundos antes de volver a intentar
            } catch (e: Exception) {
                print("Error general durante el resumen: ${e.message}")
                delay(500)  // Espera 0.5 segundos antes de volver a intentar
            }
        }
    }

    fun processGptResponse(response: String): List<String>? {
        try {
            // Encuentra el índice del primer corchete '['
            val startIndex = response.indexOf("[")

            // Encuentra el índice del último corchete ']'
            val endIndex = response.lastIndexOf("]")

            // Verifica si ambos corchetes existen en la cadena
            if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {

                // Extrae la subcadena entre los corchetes
                val subString = response.substring(startIndex + 1, endIndex)

                // Divide la subcadena por comas y crea una lista
                val list = subString.split(",").map { it.trim() }

                // Devuelve la lista
                return list
            } else {
                println("No se encontraron corchetes válidos en la respuesta.")
                return null
            }
        } catch (e: Exception) {
            // Manejar cualquier error aquí
            println("Error al procesar la respuesta: ${e.message}")
            return null
        }
    }

    @OptIn(BetaOpenAI::class)
    fun geterarPdf(text: String, context: Context, onChage: (String) -> Unit) =
        viewModelScope.launch {
            generarpdf = true
            while (generarpdf) {  // Mientras no sea exitoso, sigue intentando
                try {
                    val textSystem = "Es un profesinal escribiendo informes formales, donde el titulo principal siempre centrado:" +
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
                                "[u]: subrayado [/u],"

                    chatHistory.add(ChatMessage(role = ChatRole.System, content = textSystem))
                    chatHistory.add(ChatMessage(role = ChatRole.User, content = text))

                    val chatRequest = ChatCompletionRequest(
                        model = ModelId("gpt-3.5-turbo"),
                        messages = chatHistory
                    )

                    var res =
                        openAI.chatCompletion(chatRequest).choices.first().message?.content.toString()
                    onChage(res)
                    clearChatHistory()
                    generarpdf = false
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
    fun clearChatHistory() {
        chatHistory.clear()
    }
}