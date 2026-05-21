package com.stellaridea.patujupdf.ui.caseuses.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.ui.theme.PatujuPDFTheme

@Composable
fun Barra(
    modifier: Modifier,
    contend: @Composable (() -> Unit),
) {
    Surface(
        modifier = modifier
            .fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
    ) {
        contend()
    }
}

@Composable
fun RowSearchDocument(modifier: Modifier, navHostController: NavHostController) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        ButtonSearchDocument(modifier = modifier, navHostController = navHostController)
        ButtonOptions(modifier = modifier, navHostController = navHostController)
    }
}

@Composable
fun ButtonSearchDocument(modifier: Modifier, navHostController: NavHostController) {
    ButtonIcon(
        modifier = modifier,
        imageVector = Icons.Filled.Search,
        navHostController = navHostController,
        route = Graph.SEARCH_DOCUMENT
    )
}

@Composable
fun ButtonOptions(modifier: Modifier, navHostController: NavHostController) {
    ButtonIcon(
        modifier = modifier,
        imageVector = Icons.Filled.MoreVert,
        navHostController = navHostController,
        route = Graph.PROFILE
    )
}

@Composable
fun RowProfile(modifier: Modifier, navHostController: NavHostController) {
    Row(
        modifier = modifier
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ButtonProfile(modifier, navHostController)
        AppName()
    }
}

@Composable
fun RowHome(modifier: Modifier, navHostController: NavHostController) {
    Row(
        modifier = modifier
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ButtonHome(modifier, navHostController)
        AppName()
    }
}

@Composable
fun ButtonIcon(
    modifier: Modifier,
    imageVector: ImageVector,
    navHostController: NavHostController,
    route: String,
    tint: Color = MaterialTheme.colorScheme.onPrimary
) {
    Box(modifier = modifier) {
        IconButton(onClick = { navHostController.navigate(route) }) {
            Icon(
                modifier = Modifier.align(Alignment.Center),
                imageVector = imageVector,
                contentDescription = "Icon",
                tint = tint
            )
        }
    }
}

@Composable
fun ButtonIconX(
    modifier: Modifier,
    imageVector: ImageVector,
    color: Color =MaterialTheme.colorScheme.primary,
    colorIcon: Color=MaterialTheme.colorScheme.onPrimary,
    action: () -> Unit
) {
    Box(modifier = modifier) {
        Button(
            onClick = { action() },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .size(50.dp),
            // Ajusta los colores de acuerdo con tu tema
            colors = ButtonDefaults.buttonColors(
                containerColor = color,
                disabledContainerColor = Color.Gray,
                contentColor = colorIcon,
                disabledContentColor = colorIcon
            ),
            contentPadding = PaddingValues(10.dp)
        ) {
            Icon(
                modifier = Modifier.align(Alignment.CenterVertically).size(60.dp),
                imageVector = imageVector,
                contentDescription = "Icon",
                tint = colorIcon
            )
        }
    }
}

@Composable
fun ButtonProfile(modifier: Modifier, navHostController: NavHostController) {
    ButtonIcon(
        modifier = modifier,
        imageVector = Icons.Filled.Person,
        navHostController = navHostController,
        route = Graph.PROFILE
    )
}

@Composable
fun ButtonHome(modifier: Modifier, navHostController: NavHostController) {
    ButtonIcon(
        modifier = modifier,
        imageVector = Icons.Filled.Home,
        navHostController = navHostController,
        route = Graph.HOME
    )
}

@Composable
fun ButtonNewDocument(modifier: Modifier, navHostController: NavHostController) {
    Surface(
        modifier = modifier.padding(20.dp),
        shape = RoundedCornerShape(25.dp),
        color = MaterialTheme.colorScheme.onPrimary
    ) {
        ButtonIcon(
            modifier = modifier,
            imageVector = Icons.Filled.AddBox,
            navHostController = navHostController,
            route = Graph.PDF_TYPE_SELECTION,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}


@Composable
fun AppName() {
    Box(modifier = Modifier) {
        Text(
            text = "Patuju PDF",
            modifier = Modifier.align(Alignment.TopCenter),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PatujuPDFTheme(darkTheme = true) {
        val navController = rememberNavController()
        AppName()
    }
}

