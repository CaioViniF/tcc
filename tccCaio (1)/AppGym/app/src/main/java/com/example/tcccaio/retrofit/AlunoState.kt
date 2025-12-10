package com.example.tcccaio.retrofit

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassAluno
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AlunoViewModel : ViewModel() {

    // Expõe estado imutável do aluno externamente enquanto mantém versão mutável internamente
    private val _alunoState = MutableStateFlow<AlunoState>(AlunoState.Idle)
    val alunoState: StateFlow<AlunoState> = _alunoState

    // Define estados possíveis do aluno com dados específicos para cada caso
    sealed class AlunoState {
        object Idle : AlunoState()
        object Loading : AlunoState()
        data class Success(val message: String) : AlunoState()
        data class Error(val message: String) : AlunoState()
    }

    // Define operações CRUD possíveis para aluno com parâmetros específicos
    sealed class AlunoOperation {
        object GetAll : AlunoOperation()
        data class GetByAcademiaUsername(val academia: String, val username: String) : AlunoOperation()
        data class DeleteByAcademiaUsername(val academia: String, val username: String) : AlunoOperation()
        object Post : AlunoOperation()
        object Put : AlunoOperation()
        object Patch : AlunoOperation()
    }

    // Função que recebe registros de aluno executando uma operação específica no contexto fornecido
    fun receivingRecords(context: Context, operation: AlunoOperation, dataClassAluno : DataClassAluno) {
        viewModelScope.launch {
            _alunoState.value = AlunoState.Loading
            val dataBase = DatabaseSqlLite(context, null)

            try {
                // Operações....
                when (operation) {
                    is AlunoOperation.GetAll -> getAlunoByAlls(context, dataBase)
                    is AlunoOperation.GetByAcademiaUsername -> getAlunoByAcademiaUsername(
                        context,
                        dataBase,
                        operation.academia,
                        operation.username
                    )
                    is AlunoOperation.DeleteByAcademiaUsername -> deleteAlunoByAcademiaUsername(
                        context,
                        dataBase,
                        operation.academia,
                        operation.username
                    )
                    is AlunoOperation.Post -> postAluno(context, dataBase,dataClassAluno )
                    is AlunoOperation.Put -> putAluno(context, dataBase, dataClassAluno)
                    is AlunoOperation.Patch -> patchAluno(context, dataBase, dataClassAluno)
                }
            } catch (ex: Exception) {
                _alunoState.value =
                    AlunoState.Error("Connection to server was aborted: ${ex.message}")
                Log.e("AlunoViewModel", "Erro na operação: ${ex.message}", ex)
            } finally {
                dataBase.close()
            }
        }
    }

    // Recebe todos os registros da tabela aluno da API
    private suspend fun getAlunoByAlls(context: Context, dataBase: DatabaseSqlLite) {
        try {
            // Cria uma instância de serviço para consumo de API usando Retrofit
            val service = RetrofitClient.createService(AlunoService::class.java)
            val response = service.getAllAlunos()

            if (response.isSuccessful) {
                val list = response.body()
                if (!list.isNullOrEmpty()) {
                    Log.d("AlunoViewModel", "Recebidos ${list.size} alunos da API")

                    list.forEach { aluno ->
                        // Grava os registros no Banco de dados
                        dataBase.onInsertOrUpdateAluno(aluno)
                    }
                    _alunoState.value =
                        AlunoState.Success("${list.size} alunos sincronizados com sucesso")
                } else {
                    Log.d("AlunoViewModel", "Nenhum aluno encontrado na API")
                    _alunoState.value =
                        AlunoState.Success("Nenhum aluno encontrado")
                }
            } else {
                Log.e("AlunoViewModel", "Erro na resposta do servidor: ${response.code()}")
                _alunoState.value =
                    AlunoState.Error("Erro no servidor: ${response.code()}")
            }
        } catch (t: Throwable) {
            Log.e("AlunoViewModel", "Falha na conexão: ${t.message}")
            _alunoState.value =
                AlunoState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que busca um aluno específico pela academia e username (chave composta)
    private suspend fun getAlunoByAcademiaUsername(
        context: Context,
        dataBase: DatabaseSqlLite,
        academia: String,
        username: String
    ) {
        try {
            val service = RetrofitClient.createService(AlunoService::class.java)
            val response = service.getAlunoById(academia, username)

            if (response.isSuccessful) {
                val aluno = response.body()
                aluno?.let {
                    // Grava os dados no banco local
                    dataBase.onInsertOrUpdateAluno(aluno)
                    _alunoState.value =
                        AlunoState.Success("Aluno $username da academia $academia carregado")
                } ?: run {
                    _alunoState.value = AlunoState.Error("Aluno não encontrado")
                }
            } else {
                _alunoState.value =
                    AlunoState.Error("Erro: ${response.code()} - ${response.message()}")
            }
        } catch (t: Throwable) {
            _alunoState.value =
                AlunoState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que exclui um aluno pela academia e username
    private suspend fun deleteAlunoByAcademiaUsername(
        context: Context,
        dataBase: DatabaseSqlLite,
        academia: String,
        username: String
    ) {
        try {
            val service = RetrofitClient.createService(AlunoService::class.java)
            val response = service.deleteAluno(academia, username)

            if (response.isSuccessful) {
                _alunoState.value =
                    AlunoState.Success("Aluno $username excluído com sucesso da academia $academia")
            } else {
                _alunoState.value =
                    AlunoState.Error("Erro ao deletar: ${response.code()} - ${response.message()}")
            }
        } catch (t: Throwable) {
            _alunoState.value = AlunoState.Error("Falha na requisição: ${t.message}")
        }
    }

    // Define uma função que envia um novo aluno para a API
    private suspend fun postAluno(context: Context, dataBase: DatabaseSqlLite, dataClassAluno: DataClassAluno) {
        try {

            val service = RetrofitClient.createService(AlunoService::class.java)
            val response = service.createAluno(dataClassAluno)

            if (response.isSuccessful) {
                val alunoSalvo = response.body()
                _alunoState.value =
                    AlunoState.Success("Aluno ${alunoSalvo?.nome} criado com sucesso")
            } else {
                _alunoState.value =
                    AlunoState.Error("Erro ao incluir novo aluno: ${response.code()}")
            }
        } catch (t: Throwable) {
            _alunoState.value =
                AlunoState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que atualiza completamente um aluno
    private suspend fun putAluno(context: Context, dataBase: DatabaseSqlLite, dataClassAluno: DataClassAluno) {
        try {
            val service = RetrofitClient.createService(AlunoService::class.java)
            val response = service.updateAluno(dataClassAluno.academia, dataClassAluno.username, dataClassAluno)

            if (response.isSuccessful) {
                val alunoSalvo = response.body()
                _alunoState.value =
                    AlunoState.Success("Aluno ${dataClassAluno?.nome} alterado com sucesso")
            } else {
                _alunoState.value =
                    AlunoState.Error("Erro ao alterar dados do aluno: ${response.code()}")
            }
        } catch (t: Throwable) {
            _alunoState.value =
                AlunoState.Error("Falha na conexão: ${t.message}")
        }
    }

    // Define uma função que atualiza parcialmente um aluno
    private suspend fun patchAluno(context: Context, dataBase: DatabaseSqlLite, dataClassAluno: DataClassAluno) {
        try {
            val service = RetrofitClient.createService(AlunoService::class.java)
            val response = service.patchAluno(dataClassAluno.academia, dataClassAluno.username, dataClassAluno)

            if (response.isSuccessful) {
                val alunoAtualizado = response.body()
                _alunoState.value =
                    AlunoState.Success("Aluno ${alunoAtualizado?.nome} atualizado parcialmente")
            } else {
                _alunoState.value =
                    AlunoState.Error("Erro ao atualizar parcialmente aluno: ${response.code()}")
            }
        } catch (t: Throwable) {
            _alunoState.value =
                AlunoState.Error("Falha na conexão: ${t.message}")
        }
    }
}