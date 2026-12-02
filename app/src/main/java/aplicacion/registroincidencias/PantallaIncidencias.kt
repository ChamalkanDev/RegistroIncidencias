package aplicacion.registroincidencias

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun PantallaIncidencias(estado: EstadoLista, onVolver: () -> Unit) {
    BackHandler(onBack = onVolver)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onVolver) {
            Text("Volver al formulario")
        }

        Text(
            text = "Incidencias guardadas",
            style = MaterialTheme.typography.headlineSmall
        )

        when (estado) {
            EstadoLista.Cargando -> Text("Cargando incidencias…")

            EstadoLista.Error -> {
                Text("No se pudieron cargar las incidencias. Vuelva a abrir la lista.")
            }

            is EstadoLista.Disponible -> {
                if (estado.incidencias.isEmpty()) {
                    Text("Aún no hay incidencias guardadas.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(estado.incidencias, key = { it.id }) { incidencia ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = incidencia.titulo,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(incidencia.descripcion)
                                    Text("Tipo: ${incidencia.tipoProblema}")
                                    Text("Prioridad: ${incidencia.prioridad}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}