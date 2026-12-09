package com.example.a8ariketa

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a8ariketa.ui.theme._8AriketaTheme
import org.json.JSONArray

data class Txakurra(
    val irudia: String,
    val izena: String,
    val adina: Int,
    val deskribapena: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _8AriketaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TxakurrakAPP(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Hemen irakurtzen dira zuzenean assets/txakurrak.json fitxategiko datuak
fun kargatuTxakurrak(context: Context): List<Txakurra> {
    val zerrenda = mutableListOf<Txakurra>()
    try {
        val jsonString = context.assets.open("txakurrak.json")
            .bufferedReader()
            .use { it.readText() }
        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            zerrenda.add(
                Txakurra(
                    irudia = obj.getString("irudia"),
                    izena = obj.getString("izena"),
                    adina = obj.getInt("adina"),
                    deskribapena = obj.getString("deskribapena")
                )
            )
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return zerrenda
}

@Composable
fun TxakurrakAPP(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // JSON fitxategiko zerrenda kargatzen du
    val txakurrak = remember { kargatuTxakurrak(context) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 0.5.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(txakurrak) { txakurra ->
            TxakurraItem(txakurra = txakurra)
        }
    }
}

@Composable
fun TxakurraItem(txakurra: Txakurra, modifier: Modifier = Modifier) {
    var zabalduta by remember { mutableStateOf(false) }

    val malgukia = spring<androidx.compose.ui.unit.IntSize>(
        dampingRatio = Spring.DampingRatioHighBouncy,
        stiffness = Spring.StiffnessHigh
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.inversePrimary,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TxakurraIcon(irudiaIzena = txakurra.irudia)
                Spacer(modifier = Modifier.width(16.dp))
                TxakurraInformazioa(
                    izena = txakurra.izena,
                    adina = txakurra.adina,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { zabalduta = !zabalduta }) {
                    Icon(
                        imageVector = if (zabalduta) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (zabalduta) "Ezkutatu deskribapena" else "Erakutsi deskribapena"
                    )
                }
            }

            AnimatedVisibility(
                visible = zabalduta,
                enter = expandVertically(animationSpec = malgukia),
                exit = shrinkVertically(animationSpec = malgukia)
            ) {
                Text(
                    text = txakurra.deskribapena,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 80.dp, end = 8.dp)
                )
            }
        }
    }
}

@Composable
fun TxakurraIcon(irudiaIzena: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val imageResId = remember(irudiaIzena) {
        context.resources.getIdentifier(irudiaIzena, "drawable", context.packageName)
    }

    if (imageResId != 0) {
        Image(
            painter = painterResource(id = imageResId),
            contentDescription = irudiaIzena,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(64.dp)
                .clip(MaterialTheme.shapes.small)
        )
    }
}

@Composable
fun TxakurraInformazioa(
    izena: String,
    adina: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = izena,
            fontSize = 20.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "$adina urte",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TxakurraPreview() {
    _8AriketaTheme {
        TxakurrakAPP()
    }
}