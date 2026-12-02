package aplicacion.registroincidencias

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import aplicacion.registroincidencias.data.AppDatabase
import aplicacion.registroincidencias.data.Incidencia
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal data class EstadoGuardado(
    val guardando: Boolean = false,
    val mensaje: String = "Aún no hay reporte creado"
)

internal sealed interface EstadoLista {
    data object Cargando : EstadoLista
    data class Disponible(val incidencias: List<Incidencia>) : EstadoLista
    data object Error : EstadoLista
}

internal class IncidenciasViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.obtener(application).incidenciaDao()
    private val _estadoGuardado = MutableStateFlow(EstadoGuardado())
    val estadoGuardado = _estadoGuardado.asStateFlow()

    val estadoLista: Flow<EstadoLista> = dao.listar()
        .map<List<Incidencia>, EstadoLista> { EstadoLista.Disponible(it) }
        .catch { error ->
            Log.e("Incidencias", "Error al cargar las incidencias", error)
            emit(EstadoLista.Error)
        }

    fun mostrarMensaje(mensaje: String) {
        _estadoGuardado.value = _estadoGuardado.value.copy(mensaje = mensaje)
    }

    fun guardar(titulo: String, descripcion: String, tipoProblema: String, prioridad: String) {
        if (_estadoGuardado.value.guardando) return

        if (titulo.isBlank() || descripcion.isBlank()) {
            mostrarMensaje("Complete el título y la descripción")
            return
        }

        val incidencia = Incidencia(
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            tipoProblema = tipoProblema,
            prioridad = prioridad
        )
        _estadoGuardado.value = EstadoGuardado(
            guardando = true,
            mensaje = "Guardando incidencia…"
        )

        viewModelScope.launch {
            try {
                dao.insertar(incidencia)
                _estadoGuardado.value = EstadoGuardado(
                    mensaje = "Incidencia guardada correctamente\n" +
                            "Problema: ${incidencia.titulo}\n" +
                            "Tipo: ${incidencia.tipoProblema}\n" +
                            "Prioridad: ${incidencia.prioridad}"
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("Incidencias", "Error al guardar la incidencia", error)
                _estadoGuardado.value = EstadoGuardado(
                    mensaje = "No se pudo guardar la incidencia. Intente de nuevo."
                )
            }
        }
    }
}