package com.example.tcccaio.retrofit

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassExercicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ExercicioViewModel : ViewModel() {

    // Estados do exercício
    private val _exercicioState = MutableStateFlow<ExercicioState>(ExercicioState.Idle)
    val exercicioState: StateFlow<ExercicioState> = _exercicioState

    sealed class ExercicioState {
        object Idle : ExercicioState()
        object Loading : ExercicioState()
        data class Success(val message: String, val data: Any? = null) : ExercicioState()
        data class Error(val message: String) : ExercicioState()
        data class ExercicioData(val exercicios: List<DataClassExercicio>) : ExercicioState()
        data class SingleExercicioData(val exercicio: DataClassExercicio) : ExercicioState()
        data class TiposData(val tipos: List<String>) : ExercicioState()
        data class DiasTreinoData(val diasTreino: List<String>) : ExercicioState()
        data class CodigoData(val codigo: String) : ExercicioState()
        data class ExisteData(val existe: Boolean) : ExercicioState()
    }

    // Operações possíveis para exercício
    sealed class ExercicioOperation {
        object ListarTodos : ExercicioOperation()
        object ListarAtivos : ExercicioOperation()
        data class BuscarPorCodigo(val codigo: String) : ExercicioOperation()
        data class BuscarPorAcademia(val academia: String) : ExercicioOperation()
        data class BuscarAtivosPorAcademia(val academia: String) : ExercicioOperation()
        data class BuscarCompleto(val academia: String, val codigo: String) : ExercicioOperation()
        data class BuscarPorTipo(val tipo: String) : ExercicioOperation()
        data class BuscarAtivosPorTipo(val tipo: String) : ExercicioOperation()
        data class BuscarPorDiasTreino(val diasTreino: String) : ExercicioOperation()
        data class BuscarPorDescricao(val descricao: String?) : ExercicioOperation()
        object ListarTiposDistintos : ExercicioOperation()
        object ListarDiasTreinoDistintos : ExercicioOperation()
        data class GerarProximoCodigo(val prefixo: String = "EX") : ExercicioOperation()
        data class VerificarExistencia(val codigo: String) : ExercicioOperation()
        data class CriarExercicio(val exercicio: DataClassExercicio) : ExercicioOperation()
        data class AtualizarExercicio(val codigo: String, val exercicio: DataClassExercicio) :
            ExercicioOperation()

        data class AtivarExercicio(val codigo: String) : ExercicioOperation()
        data class InativarExercicio(val codigo: String) : ExercicioOperation()
        data class ExcluirLogico(val codigo: String) : ExercicioOperation()
        data class ExcluirFisico(val codigo: String) : ExercicioOperation()
        data class ClonarExercicio(val codigo: String, val novoCodigo: String? = null) :
            ExercicioOperation()

        object ExportarAtivos : ExercicioOperation()
    }

    // Função principal para executar operações
    fun executeOperation(context: Context, operation: ExercicioOperation) {
        viewModelScope.launch {
            _exercicioState.value = ExercicioState.Loading
            val dataBase = DatabaseSqlLite(context, null)

            try {
                when (operation) {
                    is ExercicioOperation.ListarTodos -> listarTodos(context, dataBase)
                    is ExercicioOperation.ListarAtivos -> listarAtivos(context, dataBase)
                    is ExercicioOperation.BuscarPorCodigo -> buscarPorCodigo(
                        context,
                        dataBase,
                        operation.codigo
                    )

                    is ExercicioOperation.BuscarPorAcademia -> buscarPorAcademia(
                        context,
                        dataBase,
                        operation.academia
                    )

                    is ExercicioOperation.BuscarAtivosPorAcademia -> buscarAtivosPorAcademia(
                        context,
                        dataBase,
                        operation.academia
                    )

                    is ExercicioOperation.BuscarCompleto -> buscarCompleto(
                        context,
                        dataBase,
                        operation.academia,
                        operation.codigo
                    )

                    is ExercicioOperation.BuscarPorTipo -> buscarPorTipo(
                        context,
                        dataBase,
                        operation.tipo
                    )

                    is ExercicioOperation.BuscarAtivosPorTipo -> buscarAtivosPorTipo(
                        context,
                        dataBase,
                        operation.tipo
                    )

                    is ExercicioOperation.BuscarPorDiasTreino -> buscarPorDiasTreino(
                        context,
                        dataBase,
                        operation.diasTreino
                    )

                    is ExercicioOperation.BuscarPorDescricao -> buscarPorDescricao(
                        context,
                        dataBase,
                        operation.descricao
                    )

                    is ExercicioOperation.ListarTiposDistintos -> listarTiposDistintos(
                        context,
                        dataBase
                    )

                    is ExercicioOperation.ListarDiasTreinoDistintos -> listarDiasTreinoDistintos(
                        context,
                        dataBase
                    )

                    is ExercicioOperation.GerarProximoCodigo -> gerarProximoCodigo(
                        context,
                        dataBase,
                        operation.prefixo
                    )

                    is ExercicioOperation.VerificarExistencia -> verificarExistencia(
                        context,
                        dataBase,
                        operation.codigo
                    )

                    is ExercicioOperation.CriarExercicio -> criarExercicio(
                        context,
                        dataBase,
                        operation.exercicio
                    )

                    is ExercicioOperation.AtualizarExercicio -> atualizarExercicio(
                        context,
                        dataBase,
                        operation.codigo,
                        operation.exercicio
                    )

                    is ExercicioOperation.AtivarExercicio -> ativarExercicio(
                        context,
                        dataBase,
                        operation.codigo
                    )

                    is ExercicioOperation.InativarExercicio -> inativarExercicio(
                        context,
                        dataBase,
                        operation.codigo
                    )

                    is ExercicioOperation.ExcluirLogico -> excluirLogico(
                        context,
                        dataBase,
                        operation.codigo
                    )

                    is ExercicioOperation.ExcluirFisico -> excluirFisico(
                        context,
                        dataBase,
                        operation.codigo
                    )

                    is ExercicioOperation.ClonarExercicio -> clonarExercicio(
                        context,
                        dataBase,
                        operation.codigo,
                        operation.novoCodigo
                    )

                    is ExercicioOperation.ExportarAtivos -> exportarAtivos(context, dataBase)
                }
            } catch (ex: Exception) {
                _exercicioState.value = ExercicioState.Error("Erro na operação: ${ex.message}")
                Log.e("ExercicioViewModel", "Erro na operação: ${ex.message}", ex)
            } finally {
                dataBase.close()
            }
        }
    }

    // Métodos privados para cada operação
    private suspend fun listarTodos(context: Context, dataBase: DatabaseSqlLite) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.listarTodos()

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    Log.d("ExercicioViewModel", "Recebidos ${lista.size} exercícios")

                    // Sincroniza com banco local
                    lista.forEach { exercicio ->
                        dataBase.onInsertOrUpdateExercicio(exercicio)
                    }

                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value = ExercicioState.Success("Nenhum exercício encontrado")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro no servidor: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun listarAtivos(context: Context, dataBase: DatabaseSqlLite) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.listarAtivos()

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício ativo encontrado")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro no servidor: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun buscarPorCodigo(
        context: Context,
        dataBase: DatabaseSqlLite,
        codigo: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.buscarExercicio(codigo)

            if (response.isSuccessful) {
                val exercicio = response.body()
                exercicio?.let {
                    // Sincroniza com banco local
                    dataBase.onInsertOrUpdateExercicio(it)
                    _exercicioState.value = ExercicioState.SingleExercicioData(it)
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Exercício não encontrado")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun buscarPorAcademia(
        context: Context,
        dataBase: DatabaseSqlLite,
        academia: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.listarPorAcademia(academia)

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício encontrado para a academia")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun buscarAtivosPorAcademia(
        context: Context,
        dataBase: DatabaseSqlLite,
        academia: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.listarAtivosPorAcademia(academia)

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício ativo encontrado para a academia")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun buscarCompleto(
        context: Context,
        dataBase: DatabaseSqlLite,
        academia: String,
        codigo: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.buscarExercicioCompleto(academia, codigo)

            if (response.isSuccessful) {
                val exercicio = response.body()
                exercicio?.let {
                    _exercicioState.value = ExercicioState.SingleExercicioData(it)
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Exercício não encontrado")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun buscarPorTipo(context: Context, dataBase: DatabaseSqlLite, tipo: String) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.buscarPorTipo(tipo)

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício encontrado para o tipo")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun buscarAtivosPorTipo(
        context: Context,
        dataBase: DatabaseSqlLite,
        tipo: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.buscarAtivosPorTipo(tipo)

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício ativo encontrado para o tipo")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun buscarPorDiasTreino(
        context: Context,
        dataBase: DatabaseSqlLite,
        diasTreino: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.buscarPorDiasTreino(diasTreino)

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício encontrado para os dias de treino")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun buscarPorDescricao(
        context: Context,
        dataBase: DatabaseSqlLite,
        descricao: String?
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.buscarPorDescricao(descricao)

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício encontrado com a descrição")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun listarTiposDistintos(context: Context, dataBase: DatabaseSqlLite) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.listarTiposDistintos()

            if (response.isSuccessful) {
                val tipos = response.body()
                tipos?.let { lista ->
                    _exercicioState.value = ExercicioState.TiposData(lista)
                } ?: run {
                    _exercicioState.value = ExercicioState.Success("Nenhum tipo encontrado")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun listarDiasTreinoDistintos(context: Context, dataBase: DatabaseSqlLite) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.listarDiasTreinoDistintos()

            if (response.isSuccessful) {
                val diasTreino = response.body()
                diasTreino?.let { lista ->
                    _exercicioState.value = ExercicioState.DiasTreinoData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum dia de treino encontrado")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun gerarProximoCodigo(
        context: Context,
        dataBase: DatabaseSqlLite,
        prefixo: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.gerarProximoCodigo(prefixo)

            if (response.isSuccessful) {
                val codigo = response.body()
                codigo?.let {
                    _exercicioState.value = ExercicioState.CodigoData(it)
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Não foi possível gerar o código")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun verificarExistencia(
        context: Context,
        dataBase: DatabaseSqlLite,
        codigo: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.exercicioExiste(codigo)

            if (response.isSuccessful) {
                val existe = response.body()
                _exercicioState.value = ExercicioState.ExisteData(existe ?: false)
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun criarExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        exercicio: DataClassExercicio
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.criarExercicio(exercicio)

            if (response.isSuccessful) {
                val exercicioCriado = response.body()
                exercicioCriado?.let {
                    // Sincroniza com banco local
                    dataBase.onInsertOrUpdateExercicio(it)
                    _exercicioState.value =
                        ExercicioState.Success("Exercício criado com sucesso", it)
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Erro ao criar exercício")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun atualizarExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        codigo: String,
        exercicio: DataClassExercicio
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.atualizarExercicio(codigo, exercicio)

            if (response.isSuccessful) {
                val exercicioAtualizado = response.body()
                exercicioAtualizado?.let {
                    // Sincroniza com banco local
                    dataBase.onInsertOrUpdateExercicio(it)
                    _exercicioState.value =
                        ExercicioState.Success("Exercício atualizado com sucesso", it)
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Erro ao atualizar exercício")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun ativarExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        codigo: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.ativarExercicio(codigo)

            if (response.isSuccessful) {
                val exercicioAtivado = response.body()
                exercicioAtivado?.let {
                    _exercicioState.value =
                        ExercicioState.Success("Exercício ativado com sucesso", it)
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Erro ao ativar exercício")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun inativarExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        codigo: String
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.inativarExercicio(codigo)

            if (response.isSuccessful) {
                val exercicioInativado = response.body()
                exercicioInativado?.let {
                    _exercicioState.value =
                        ExercicioState.Success("Exercício inativado com sucesso", it)
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Erro ao inativar exercício")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun excluirLogico(context: Context, dataBase: DatabaseSqlLite, codigo: String) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.excluirExercicioLogico(codigo)

            if (response.isSuccessful) {
                _exercicioState.value =
                    ExercicioState.Success("Exercício excluído logicamente com sucesso")
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun excluirFisico(context: Context, dataBase: DatabaseSqlLite, codigo: String) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.excluirExercicioFisico(codigo)

            if (response.isSuccessful) {
                _exercicioState.value =
                    ExercicioState.Success("Exercício excluído fisicamente com sucesso")
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun clonarExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        codigo: String,
        novoCodigo: String?
    ) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.clonarExercicio(codigo, novoCodigo)

            if (response.isSuccessful) {
                val exercicioClonado = response.body()
                exercicioClonado?.let {
                    _exercicioState.value =
                        ExercicioState.Success("Exercício clonado com sucesso", it)
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Erro ao clonar exercício")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    private suspend fun exportarAtivos(context: Context, dataBase: DatabaseSqlLite) {
        try {
            val service = RetrofitClient.createService(ExercicioService::class.java)
            val response = service.exportarExerciciosAtivos()

            if (response.isSuccessful) {
                val exercicios = response.body()
                exercicios?.let { lista ->
                    _exercicioState.value = ExercicioState.ExercicioData(lista)
                } ?: run {
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício ativo para exportar")
                }
            } else {
                _exercicioState.value = ExercicioState.Error("Erro: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }
}