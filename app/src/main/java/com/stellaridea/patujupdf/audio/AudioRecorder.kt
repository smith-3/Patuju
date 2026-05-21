package com.stellaridea.patujupdf.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.io.FileOutputStream

class AudioRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null

    private fun create(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }
    }

    fun startRecord(file: File) {
        try {
            create().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(FileOutputStream(file).fd)

                prepare()
                start()

                recorder = this
            }
        } catch (e: Exception) {
            // Manejo de errores, puedes mostrar un mensaje al usuario o registrar el error
            Log.e("AudioRecorder", "Error durante la grabación: ${e.message}")
        }
    }

    fun stopRecord() {
        try {
            recorder?.stop()
            recorder?.reset()
        } catch (e: Exception) {
            // Manejo de errores, puedes mostrar un mensaje al usuario o registrar el error
            Log.e("AudioRecorder", "Error al detener la grabación: ${e.message}")
        } finally {
            recorder = null
        }
    }
}
