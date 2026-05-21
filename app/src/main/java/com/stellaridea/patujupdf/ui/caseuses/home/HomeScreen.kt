package com.stellaridea.patujupdf.ui.caseuses.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.stellaridea.patujupdf.navigation.Graph
import com.stellaridea.patujupdf.ui.caseuses.common.Barra
import com.stellaridea.patujupdf.ui.caseuses.common.ButtonNewDocument
import com.stellaridea.patujupdf.ui.caseuses.common.RowProfile
import com.stellaridea.patujupdf.ui.caseuses.common.RowSearchDocument
import com.stellaridea.patujupdf.ui.theme.PatujuPDFTheme

@Composable
fun HomeScreen(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Barra(modifier = Modifier) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    RowProfile(
                        modifier = Modifier.align(Alignment.CenterStart),
                        navHostController = navController
                    )
                    RowSearchDocument(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        navHostController = navController
                    )
                }
            }
        }
        ButtonNewDocument(
            modifier = Modifier.align(Alignment.BottomEnd),
            navHostController = navController
        )
    }
}



@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PatujuPDFTheme() {
        val navController = rememberNavController()
        HomeScreen(navController)
    }
}