package com.example.tcccaio.dataClass

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.String

// Definição das propriedades da Perfil
@Serializable
data class DataClassPerfil(
    val username: String? = null,
    val password: String? = null,
    val academia: String? = null,
    val tipo: String? = null,
    val dthrstatus: String? = null,
    val dthrinclusao: String? = null,
    val dthralteracao: String? = null,
)



@Serializable
data class DataClassAlunoExercicio(
    val academia: String? = "",
    val username: String? = "",
    val exercicio: String? = "",
    val descricao: String? = "",
    val professor: String? = "",
    val serie: String? = "",
    val repeticao: String? = "",
    val duracao: String? = "",
    val diastreino: String = "1234567",
    val obs: String? = "",
    val status: String? = "",
    val enabled: String = "",
    val dthrstatus: String? = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
    val dthrinclusao: String? = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
    val dthralteracao: String? = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
)

@Serializable
data class DataClassAluno(
    val academia: String = "",
    val username: String = "",
    val professor: String = "",
    val nome: String? = "",
    val idade: Int = 0,
    val altura: Double = 0.0,
    val peso: Double = 0.0,
    val imc : Double = 0.0,
    val proposito: String? = "",
    val diastreino: String? = "",
    val obs: String? = "",
    val status : String? = "",
    val enabled : String? = "",
    val dthrstatus: String? = "",
    val dthrinclusao: String? = "",
    val dthralteracao: String? = ""
)

@Serializable
data class DataClassExercicio(
    val academia: String = "",
    val codigo: String = "",
    val descricao: String = "",
    val tipo: String = "",
    val serie: String = "",
    val repeticao: String = "",
    val duracao: String = "",
    val obs: String = "",
    val enabled: String = "",
    val status: String = "",
    val dthrstatus: String = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
    val dthrinclusao: String = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
    val dthralteracao: String = LocalDateTime.now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
)


// Adicionar esta classe no seu projeto
class SelecaoExercicioViewModel : ViewModel() {
    var exercicioSelecionado by mutableStateOf<DataClassExercicio?>(null)
        private set

    fun selecionarExercicio(dataClassExercicio: DataClassExercicio) {
        exercicioSelecionado = dataClassExercicio
    }

    fun limparSelecao() {
        exercicioSelecionado = null
    }
}


