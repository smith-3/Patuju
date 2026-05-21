package com.stellaridea.patujupdf.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.stellaridea.patujupdf.R

private val FiraCodeLight = FontFamily(
    Font(R.font.firacode_light)
)
private val FiraCodeRegular = FontFamily(
    Font(R.font.firacode_regular)
)

private val FiraCodeBold = FontFamily(
    Font(R.font.firacode_bold)
)

private val FiraCodeMedium = FontFamily(
    Font(R.font.firacode_medium)
)

private val FiraCodeSemiBold = FontFamily(
    Font(R.font.firacode_semibold)
)


// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FiraCodeMedium,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),

    displayLarge = TextStyle(
        fontFamily = FiraCodeRegular, // Fuente FiraCode
        fontWeight = FontWeight.Normal,
        fontSize = 48.sp, // Tamaño de fuente para displayLarge
        lineHeight = 56.sp, // Espaciado entre líneas para displayLarge
        letterSpacing = 0.15.sp // Espaciado entre caracteres para displayLarge
    ),
    displayMedium = TextStyle(
        fontFamily = FiraCodeMedium,
        fontWeight = FontWeight.Normal,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.25.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FiraCodeLight,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.4.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FiraCodeBold,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FiraCodeBold,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FiraCodeSemiBold,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
// Continúa configurando los demás estilos de texto de manera similar

)


