package aplicacion.registroincidencias

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import aplicacion.registroincidencias.data.AppDatabase
import aplicacion.registroincidencias.data.Incidencia
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IncidenciaPersistenciaTest {
    @Test
    fun recuperaIncidenciaDespuesDeReabrirBaseLocal() = runBlocking {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val nombre = "prueba-incidencias-${UUID.randomUUID()}.db"
        val incidencia = Incidencia(
            titulo = "Computadora no enciende",
            descripcion = "El equipo no muestra imagen.",
            tipoProblema = "Hardware",
            prioridad = "Alta"
        )

        try {
            val primeraBase = Room.databaseBuilder(contexto, AppDatabase::class.java, nombre).build()
            try {
                primeraBase.incidenciaDao().insertar(incidencia)
            } finally {
                primeraBase.close()
            }

            val baseReabierta = Room.databaseBuilder(contexto, AppDatabase::class.java, nombre).build()
            try {
                val recuperada = withTimeout(10_000) {
                    baseReabierta.incidenciaDao().listar().first()
                }.single()
                assertTrue(recuperada.id > 0)
                assertEquals(incidencia, recuperada.copy(id = 0))
            } finally {
                baseReabierta.close()
            }
        } finally {
            contexto.deleteDatabase(nombre)
        }
    }
}
