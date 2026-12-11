package com.example.tiendaazulejos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.tiendaazulejos.ui.theme.TiendaAzulejosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TiendaAzulejosTheme {
                PantallaPrincipal()
            }
        }
    }
}

@Composable
fun PantallaPrincipal(){
    var mensajeError by rememberSaveable { mutableStateOf("") }
    var mostrarError by rememberSaveable { mutableStateOf(false) }
    var modeloInput by rememberSaveable { mutableStateOf("") }
    var formatoInput by rememberSaveable { mutableStateOf("") }
    var preciom2Input by rememberSaveable { mutableStateOf("") }
    var fabricanteInput by rememberSaveable { mutableStateOf("") }
    val listaAzulejo = rememberSaveable { mutableStateListOf<Azulejo>() }
    val limiteAzulejos = 11

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 8.dp)
        ) {
            Titulo(
                "Catálogo de azulejos",
                modifier = Modifier
                    .weight(1f)
                    .padding(4.dp)
            )

            Separador()

            Contador(
                contador = listaAzulejo.size,
                limiteMaximo = limiteAzulejos,
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 4.dp, top = 8.dp)
            )

            Formulario(
                modeloInput = modeloInput,
                alCambiarModelo = { modeloInput = it },
                formatoInput = formatoInput,
                alCambiarFormato = { formatoInput = it },
                preciom2Input = preciom2Input,
                alCambiarPreciom2 = { preciom2Input = it },
                fabricanteInput = fabricanteInput,
                alCambiarFabricante = { fabricanteInput = it },
                hayEspacioEnCatalogo = listaAzulejo.size < limiteAzulejos,
                alRegistrarAzulejo = {
                    if (modeloInput.isBlank()){
                        mensajeError = "El campo Modelo no puede estar vacío"
                        mostrarError = true
                    } else if (formatoInput.isBlank()){
                        mensajeError = "El campo Formato no puede estar vacío"
                        mostrarError = true
                    } else if (!validarPrecio(preciom2Input.toDoubleOrNull())){
                        mensajeError = "El campo Preciom2 no tiene un formato válido"
                        mostrarError = true
                    } else if (fabricanteInput.isBlank()){
                        mensajeError = "El campo Fabricante no puede estar vacío"
                        mostrarError = true
                    } else {
                        listaAzulejo.add(Azulejo(
                            identificador = obtenerIdAleatorio(listaAzulejo),
                            modelo = modeloInput.trim(),
                            formato = formatoInput.trim(),
                            preciom2 = preciom2Input.toDouble(),
                            fabricante = fabricanteInput.trim()
                        ))

                        modeloInput = ""
                        formatoInput = ""
                        preciom2Input = ""
                        fabricanteInput = ""
                    }
                },
                modifier = Modifier.weight(3f)
            )

            if (mostrarError){
                MensajeError(
                    mensajeError
                ) { mostrarError = false }
            }

            if (listaAzulejo.isEmpty()){
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(5f)
                ) {
                    Text("No hay azulejos registrados")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(5f)
                ) {
                    items(
                        listaAzulejo.size,
                        {indice -> listaAzulejo[indice].identificador}
                    ){
                            indice ->
                        val azulejo = listaAzulejo[indice]
                        FichaAzulejo(
                            azulejo = azulejo,
                            alEliminar = {
                                listaAzulejo.remove(azulejo)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Titulo(
    titulo: String,
    modifier: Modifier
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Text(
            text = titulo,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                .weight(1f)
        )
    }
}

@Composable
fun Contador(
    contador: Int,
    limiteMaximo: Int,
    modifier: Modifier
){
    Row(
         modifier = Modifier
             .fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Text("Azulejos registrados: $contador/$limiteMaximo")
    }
}

@Composable
fun Formulario(
    modeloInput: String,
    alCambiarModelo: (String) -> Unit,
    formatoInput: String,
    alCambiarFormato: (String) -> Unit,
    preciom2Input: String,
    alCambiarPreciom2: (String) -> Unit,
    fabricanteInput: String,
    alCambiarFabricante: (String) -> Unit,
    hayEspacioEnCatalogo: Boolean,
    alRegistrarAzulejo: () -> Unit,
    modifier: Modifier
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        TextoEditable(
            etiqueta = "Modelo",
            valor = modeloInput,
            cambioTexto = alCambiarModelo,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        )
        TextoEditable(
            etiqueta = "Formato",
            valor = formatoInput,
            cambioTexto = alCambiarFormato,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        )
        TextoEditable(
            etiqueta = "Precio por m2",
            valor = preciom2Input.toString(),
            cambioTexto = alCambiarPreciom2,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        )
        TextoEditable(
            etiqueta = "Fabricante",
            valor = fabricanteInput,
            cambioTexto = alCambiarFabricante,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        )

        Button(
            onClick = alRegistrarAzulejo,
            enabled = hayEspacioEnCatalogo
        ) {
            Text("Registrar azulejo")
        }
    }
}

@Composable
fun TextoEditable(
    etiqueta: String,
    valor: String,
    cambioTexto: (String) -> Unit,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier
){
    TextField(
        value = valor,
        onValueChange = cambioTexto,
        modifier = modifier
            .padding(bottom = 4.dp),
        label = {
            Text(etiqueta)
        },
        singleLine = true,
        keyboardOptions = keyboardOptions,
    )
}

@Composable
fun FichaAzulejo(
    azulejo: Azulejo,
    alEliminar: () -> Unit
){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Column(Modifier.weight(5f)) {
                Text(azulejo.modelo)
                Text(azulejo.formato)
                Text(azulejo.fabricante)
            }
            Column(Modifier.weight(5f)) {
                Text(
                    text = "Precio: ${azulejo.preciom2} €/m2"
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Button(
                onClick = alEliminar
            ) {
                Text("Eliminar")
            }
        }
    }
}

@Composable
fun MensajeError(
    mensaje: String,
    onDismissRequest: () -> Unit
){
    Dialog(
        onDismissRequest = { onDismissRequest() }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(16.dp)
        ) {
            Text(
                text = mensaje,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
            )
        }
    }
}

@Composable
fun Separador(){
    HorizontalDivider(
        modifier = Modifier
            .padding(4.dp),
        thickness = 4.dp,
        color = MaterialTheme.colorScheme.tertiary
    )
}

data class Azulejo(
    val identificador: Int,
    val modelo: String,
    val formato: String,
    val preciom2: Double,
    val fabricante: String
)

fun validarPrecio(
    preciom2: Double?
): Boolean{
    var esPrecioValido = true
    if (
        preciom2 == null
        ||
        preciom2 <= 0
        ||
        preciom2 > 999
    ){
        esPrecioValido = false
    }
    return esPrecioValido
}

fun obtenerIdAleatorio(
    listaAzulejo: List<Azulejo>
): Int{
    var idAsignable = 0
    var idValido = false

    while (!idValido){
        idValido = true
        idAsignable = (0..999999).random()

        for (azulejo in listaAzulejo){
            if (idAsignable == azulejo.identificador){
                idValido = false
            }
        }
    }

    return idAsignable
}