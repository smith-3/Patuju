package com.stellaridea.patujupdf.ui.caseuses.pdf

import android.os.Environment
import androidx.lifecycle.ViewModel
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Text
import com.itextpdf.layout.property.TextAlignment
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject

@HiltViewModel
class PdfViewModel @Inject constructor() : ViewModel() {

     fun generateAdvancedPDF(chatGPTText: String, name: String) {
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