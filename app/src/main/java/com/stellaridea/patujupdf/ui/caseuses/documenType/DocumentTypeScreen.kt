package com.stellaridea.patujupdf.ui.caseuses.documenType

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiFind
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.ui.caseuses.common.ButtonHome
import com.stellaridea.patujupdf.ui.caseuses.common.TransparentTextField
import com.stellaridea.patujupdf.ui.caseuses.home.HomeScreen
import com.stellaridea.patujupdf.ui.theme.PatujuPDFTheme

@Composable
fun DocumentTypeScreen(navController: NavHostController) {
    var name by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ButtonHome(Modifier.align(Alignment.CenterVertically), navController)
                TransparentTextField(
                    onTextFieldChanged = {name = it},
                    value = name,
                    textLabel = "Buscar",
                    keyboardCapitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Default,
                    keyboardActions = KeyboardActions(),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Icon",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(color = Color.Transparent) {
                LazyColumn {
                    items(myListEm) { name ->
                        ListItemsM3(name ,navController)
                    }
                }
            }
        }

    }
}
data class DocumentType(
    val name: String,
    val route: String
)

val myListEm = listOf(
    DocumentType("Carnet", Graph.REPORT_IEE),
    DocumentType("Informe", Graph.REPORT_IEE),
    DocumentType("Collage", Graph.REPORT_IEE),
    DocumentType("Carta", Graph.REPORT_IEE),
    DocumentType("Mejorado", Graph.PDF_CREATE),
)


@Composable
fun ListItemsM3(document: DocumentType, navController: NavHostController) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(10.dp)
            .clickable { navController.navigate(document.route) },
        color = MaterialTheme.colorScheme.secondary,
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(horizontalArrangement = Arrangement.Start) {
                Icon(imageVector = Icons.Filled.Image, contentDescription = "", tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(20.dp))
                Text(text = document.name, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PatujuPDFTheme() {
        val navController = rememberNavController()

        DocumentTypeScreen(navController)
    }
}
