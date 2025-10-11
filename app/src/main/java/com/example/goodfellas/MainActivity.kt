package com.example.goodfellas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

//main
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GoodfellasTheme {
                GoodfellasHomeScreen()
            }
        }
    }
}

//Design
@Composable
fun GoodfellasTheme(content: @Composable () -> Unit) {
    val colorScheme = when {
        isSystemInDarkTheme() -> darkColorScheme()
        else -> lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF8B0000),
            onPrimary = androidx.compose.ui.graphics.Color.White,
            primaryContainer = androidx.compose.ui.graphics.Color(0xFFFFDADA),
            tertiaryContainer = androidx.compose.ui.graphics.Color(0xFFEBE0FF),
            onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFF2C0051)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}

//struttura della Home (per ora ho messo solo topbar, card di benvenuto, e due action)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoodfellasHomeScreen() {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("GameSpace", fontWeight = FontWeight.ExtraBold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "for gamers from gamers",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "find your favourite game community",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            // Pulsante di Azione 1 (magari i giochi salvati dall'utente)
            HomeActionButton(
                text = "Red Dead Redemption",
                icon = Icons.Filled.Star,
                onClick = { /* TODO: magari cliccando si apre una foto del gioco con le recensioni e i post attivi */ }
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Pulsante di Azione 2: Aggiungi videogioco
            HomeActionButton(
                text = "Add New Game",
                icon = Icons.Filled.Add,
                onClick = { /* TODO: idem come sopra */ }
            )

            // Placeholder(da aggiungere qua quello che serve)
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "(here will appear your most recent post)",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )
        }
    }
}

//composable per il pulsante
@Composable
fun HomeActionButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    ElevatedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(64.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

//preview in tempo reale (la fonte di ogni male mi sono dannato per risolverla)
@Preview(showBackground = true)
@Composable
fun GoodfellasHomeScreenPreview() {
    GoodfellasTheme {
        GoodfellasHomeScreen()
    }
}