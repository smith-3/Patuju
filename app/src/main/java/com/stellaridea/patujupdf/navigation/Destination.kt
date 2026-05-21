package com.stellaridea.patujupdf.navigation

import androidx.navigation.NamedNavArgument

sealed class Destination(
    val route: String,
    val arguments: List<NamedNavArgument>
){
    object PDFList: Destination("pdfList", emptyList())
    object PDFDetail: Destination("pdfDetail", emptyList())
}
