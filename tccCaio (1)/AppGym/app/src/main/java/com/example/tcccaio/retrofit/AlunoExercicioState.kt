package com.example.tcccaio.retrofit
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassAlunoExercicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AlunoExercicioViewModel : ViewModel() {

    // Expõe estado imutável do exercício externamente enquanto mantém versão mutável internamente
    private val _exercicioState = MutableStateFlow<ExercicioState>(ExercicioState.Idle)
    val exercicioState: StateFlow<ExercicioState> = _exercicioState

    // Define estados possíveis do exercício com dados específicos para cada caso
    sealed class ExercicioState {
        object Idle : ExercicioState()
        object Loading : ExercicioState()
        data class Success(val message: String) : ExercicioState()
        data class Error(val message: String) : ExercicioState()
    }

    // Define operações CRUD possíveis para exercício com parâmetros específicos
    sealed class ExercicioOperation {
        object GetAll : ExercicioOperation()
        data class GetByAcademiaUsernameExercicio(
            val academia: String,
            val username: String,
            val exercicio: String
        ) : ExercicioOperation()
        data class GetByAluno(val academia: String, val username: String) : ExercicioOperation()
        data class DeleteByAcademiaUsernameExercicio(
            val academia: String,
            val username: String,
            val exercicio: String
        ) : ExercicioOperation()
        object Post : ExercicioOperation()
        object Put : ExercicioOperation()
        object Patch : ExercicioOperation()
        object PatchStatus : ExercicioOperation()
        object PatchEnabled : ExercicioOperation()
    }

    // Função que recebe registros de exercício executando uma operação específica no contexto fornecido
    fun receivingRecords(
        context: Context,
        operation: ExercicioOperation,
        dataClassAlunoExercicio: DataClassAlunoExercicio? = null,
        extraParam1: String? = null,
        extraParam2: String? = null
    ) {
        viewModelScope.launch {
            _exercicioState.value = ExercicioState.Loading
            val dataBase = DatabaseSqlLite(context, null)

            try {
                // Operações....
                when (operation) {
                    is ExercicioOperation.GetAll -> getExercicioByAlls(context, dataBase)
                    is ExercicioOperation.GetByAcademiaUsernameExercicio -> getExercicioByAcademiaUsernameExercicio(
                        context,
                        dataBase,
                        operation.academia,
                        operation.username,
                        operation.exercicio
                    )
                    is ExercicioOperation.GetByAluno -> getExerciciosByAluno(
                        context,
                        dataBase,
                        operation.academia,
                        operation.username
                    )
                    is ExercicioOperation.DeleteByAcademiaUsernameExercicio -> deleteExercicioByAcademiaUsernameExercicio(
                        context,
                        dataBase,
                        operation.academia,
                        operation.username,
                        operation.exercicio
                    )
                    is ExercicioOperation.Post -> {
                        if (dataClassAlunoExercicio != null) {
                            postExercicio(context, dataBase, dataClassAlunoExercicio)
                        } else {
                            _exercicioState.value = ExercicioState.Error("Dados do exercício não fornecidos")
                        }
                    }
                    is ExercicioOperation.Put -> {
                        if (dataClassAlunoExercicio != null) {
                            putExercicio(context, dataBase, dataClassAlunoExercicio)
                        } else {
                            _exercicioState.value = ExercicioState.Error("Dados do exercício não fornecidos")
                        }
                    }
                    is ExercicioOperation.Patch -> {
                        if (dataClassAlunoExercicio != null) {
                            patchExercicio(context, dataBase, dataClassAlunoExercicio)
                        } else {
                            _exercicioState.value = ExercicioState.Error("Dados do exercício não fornecidos")
                        }
                    }
                    is ExercicioOperation.PatchStatus -> {
                        if (dataClassAlunoExercicio != null && extraParam1 != null) {
                            patchExercicioStatus(
                                context,
                                dataBase,
                                dataClassAlunoExercicio,
                                extraParam1
                            )
                        } else {
                            _exercicioState.value = ExercicioState.Error("Dados insuficientes para atualizar status")
                        }
                    }
                    is ExercicioOperation.PatchEnabled -> {
                        if (dataClassAlunoExercicio != null && extraParam1 != null) {
                            patchExercicioEnabled(
                                context,
                                dataBase,
                                dataClassAlunoExercicio,
                                extraParam1
                            )
                        } else {
                            _exercicioState.value = ExercicioState.Error("Dados insuficientes para atualizar enabled")
                        }
                    }
                }
            } catch (ex: Exception) {
                _exercicioState.value =
                    ExercicioState.Error("Connection to server was aborted: ${ex.message}")
                Log.e("AlunoExercicioViewModel", "Erro na operação: ${ex.message}", ex)
            } finally {
                dataBase.close()
            }
        }
    }

    // Recebe todos os registros da tabela exercício da API
    private suspend fun getExercicioByAlls(context: Context, dataBase: DatabaseSqlLite) {
        try {
            // Cria uma instância de serviço para consumo de API usando Retrofit
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.getAllExercicios()

            if (response.isSuccessful) {
                val list = response.body()
                if (!list.isNullOrEmpty()) {
                    Log.d("AlunoExercicioViewModel", "Recebidos ${list.size} exercícios da API")

                    list.forEach { exercicio ->
                        // Grava os registros no Banco de dados
                        dataBase.onInsertOrUpdateAlunoExercicio(exercicio)
                    }
                    _exercicioState.value =
                        ExercicioState.Success("${list.size} exercícios sincronizados com sucesso")
                } else {
                    Log.d("AlunoExercicioViewModel", "Nenhum exercício encontrado na API")
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício encontrado")
                }
            } else {
                Log.e("AlunoExercicioViewModel", "Erro na resposta do servidor: ${response.code()}")
                _exercicioState.value =
                    ExercicioState.Error("Erro no servidor: ${response.code()}")
            }
        } catch (t: Throwable) {
            Log.e("AlunoExercicioViewModel", "Falha na conexão: ${t.message}")
            _exercicioState.value =
                ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que busca um exercício específico pela academia, username e exercício (chave composta)
    private suspend fun getExercicioByAcademiaUsernameExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        academia: String,
        username: String,
        exercicio: String
    ) {
        try {
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.getExercicioById(academia, username, exercicio)

            if (response.isSuccessful) {
                val exercicioData = response.body()
                exercicioData?.let {
                    // Grava os dados no banco local
                    dataBase.onInsertOrUpdateAlunoExercicio(exercicioData)
                    _exercicioState.value =
                        ExercicioState.Success("Exercício $exercicio do aluno $username da academia $academia carregado")
                } ?: run {
                    _exercicioState.value = ExercicioState.Error("Exercício não encontrado")
                }
            } else {
                _exercicioState.value =
                    ExercicioState.Error("Erro: ${response.code()} - ${response.message()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value =
                ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que busca todos os exercícios de um aluno específico
    private suspend fun getExerciciosByAluno(
        context: Context,
        dataBase: DatabaseSqlLite,
        academia: String,
        username: String
    ) {
        try {
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.getExerciciosByAluno(academia, username)

            if (response.isSuccessful) {
                val list = response.body()
                if (!list.isNullOrEmpty()) {
                    Log.d("AlunoExercicioViewModel", "Recebidos ${list.size} exercícios do aluno $username")

                    list.forEach { exercicio ->
                        // Grava os registros no Banco de dados
                        dataBase.onInsertOrUpdateAlunoExercicio(exercicio)
                    }
                    _exercicioState.value =
                        ExercicioState.Success("${list.size} exercícios do aluno $username sincronizados com sucesso")
                } else {
                    Log.d("AlunoExercicioViewModel", "Nenhum exercício encontrado para o aluno $username")
                    _exercicioState.value =
                        ExercicioState.Success("Nenhum exercício encontrado para o aluno")
                }
            } else {
                _exercicioState.value =
                    ExercicioState.Error("Erro: ${response.code()} - ${response.message()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value =
                ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que exclui um exercício pela academia, username e exercício
    private suspend fun deleteExercicioByAcademiaUsernameExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        academia: String,
        username: String,
        exercicio: String
    ) {
        try {
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.deleteExercicio(academia, username, exercicio)

            if (response.isSuccessful) {
                // Remove também do banco local
                dataBase.onDeleteAlunoExercicio(academia, username, exercicio)
                _exercicioState.value =
                    ExercicioState.Success("Exercício $exercicio do aluno $username excluído com sucesso")
            } else {
                _exercicioState.value =
                    ExercicioState.Error("Erro ao deletar: ${response.code()} - ${response.message()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value = ExercicioState.Error("Falha na requisição: ${t.message}")
        }
    }

    // Define uma função que envia um novo exercício para a API
    private suspend fun postExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        dataClassAlunoExercicio: DataClassAlunoExercicio
    ) {
        try {
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.createExercicio(dataClassAlunoExercicio)

            if (response.isSuccessful) {
                val exercicioSalvo = response.body()
                exercicioSalvo?.let {
                    // Grava no banco local
                    dataBase.onInsertOrUpdateAlunoExercicio(it)
                }
                _exercicioState.value =
                    ExercicioState.Success("Exercício ${dataClassAlunoExercicio.exercicio} criado com sucesso")
            } else {
                _exercicioState.value =
                    ExercicioState.Error("Erro ao incluir novo exercício: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value =
                ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que atualiza completamente um exercício
    private suspend fun putExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        dataClassAlunoExercicio: DataClassAlunoExercicio
    ) {
        try {
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.updateExercicio(
                dataClassAlunoExercicio.academia ?: "",
                dataClassAlunoExercicio.username ?: "",
                dataClassAlunoExercicio.exercicio ?: "",
                dataClassAlunoExercicio
            )

            if (response.isSuccessful) {
                val exercicioSalvo = response.body()
                exercicioSalvo?.let {
                    // Atualiza no banco local
                    dataBase.onInsertOrUpdateAlunoExercicio(it)
                }
                _exercicioState.value =
                    ExercicioState.Success("Exercício ${dataClassAlunoExercicio.exercicio} alterado com sucesso")
            } else {
                _exercicioState.value =
                    ExercicioState.Error("Erro ao alterar dados do exercício: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value =
                ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que atualiza parcialmente um exercício
    private suspend fun patchExercicio(
        context: Context,
        dataBase: DatabaseSqlLite,
        dataClassAlunoExercicio: DataClassAlunoExercicio
    ) {
        try {
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.patchExercicio(
                dataClassAlunoExercicio.academia ?: "",
                dataClassAlunoExercicio.username ?: "",
                dataClassAlunoExercicio.exercicio ?: "",
                dataClassAlunoExercicio
            )

            if (response.isSuccessful) {
                val exercicioAtualizado = response.body()
                exercicioAtualizado?.let {
                    // Atualiza no banco local
                    dataBase.onInsertOrUpdateAlunoExercicio(it)
                }
                _exercicioState.value =
                    ExercicioState.Success("Exercício ${dataClassAlunoExercicio.exercicio} atualizado parcialmente")
            } else {
                _exercicioState.value =
                    ExercicioState.Error("Erro ao atualizar parcialmente exercício: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value =
                ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que atualiza apenas o status de um exercício
    private suspend fun patchExercicioStatus(
        context: Context,
        dataBase: DatabaseSqlLite,
        dataClassAlunoExercicio: DataClassAlunoExercicio,
        status: String
    ) {
        try {
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.updateExercicioStatus(
                dataClassAlunoExercicio.academia ?: "",
                dataClassAlunoExercicio.username ?: "",
                dataClassAlunoExercicio.exercicio ?: "",
                status
            )

            if (response.isSuccessful) {
                // Atualiza o status localmente
//                dataClassAlunoExercicio.status = status
                dataBase.onInsertOrUpdateAlunoExercicio(dataClassAlunoExercicio)
                _exercicioState.value =
                    ExercicioState.Success("Status do exercício ${dataClassAlunoExercicio.exercicio} atualizado para $status")
            } else {
                _exercicioState.value =
                    ExercicioState.Error("Erro ao atualizar status: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value =
                ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que atualiza apenas o campo enabled de um exercício
    private suspend fun patchExercicioEnabled(
        context: Context,
        dataBase: DatabaseSqlLite,
        dataClassAlunoExercicio: DataClassAlunoExercicio,
        enabled: String
    ) {
        try {
            val service = RetrofitClient.createService(AlunoExercicioService::class.java)
            val response = service.updateExercicioEnabled(
                dataClassAlunoExercicio.academia ?: "",
                dataClassAlunoExercicio.username ?: "",
                dataClassAlunoExercicio.exercicio ?: "",
                enabled
            )

            if (response.isSuccessful) {
                dataBase.onInsertOrUpdateAlunoExercicio(dataClassAlunoExercicio)
                _exercicioState.value =
                    ExercicioState.Success("Campo enabled do exercício ${dataClassAlunoExercicio.exercicio} atualizado para $enabled")
            } else {
                _exercicioState.value =
                    ExercicioState.Error("Erro ao atualizar enabled: ${response.code()}")
            }
        } catch (t: Throwable) {
            _exercicioState.value =
                ExercicioState.Error("Falha na conexão: ${t.message}")
        }
    }
}