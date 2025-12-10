package com.example.tcccaio.retrofit

import com.example.tcccaio.dataClass.DataClassExercicio
import retrofit2.Response
import retrofit2.http.*

// Interface ExercicioService para comunicação com API REST usando Retrofit
// Define todos os endpoints HTTP disponíveis para operações CRUD de exercícios
// Baseado no controller Spring Boot fornecido

interface ExercicioService {

    // ==============================================
    // MÉTODO GET - CONSULTAS
    // ==============================================

    /**
     * Lista todos os exercícios da academia padrão
     * Endpoint: GET /api/exercicios/listarTodos
     */
    @GET("api/exercicios/listarTodos")
    suspend fun listarTodos(): Response<List<DataClassExercicio>>

    /**
     * Lista exercícios ativos da academia padrão
     * Endpoint: GET /api/exercicios/listarAtivos
     */
    @GET("api/exercicios/listarAtivos")
    suspend fun listarAtivos(): Response<List<DataClassExercicio>>

    /**
     * Busca exercício por código na academia padrão
     * Endpoint: GET /api/exercicios/{codigo}
     */
    @GET("api/exercicios/{codigo}")
    suspend fun buscarExercicio(@Path("codigo") codigo: String): Response<DataClassExercicio>

    /**
     * Lista exercícios por academia
     * Endpoint: GET /api/exercicios/academia/{academia}
     */
    @GET("api/exercicios/academia/{academia}")
    suspend fun listarPorAcademia(@Path("academia") academia: String): Response<List<DataClassExercicio>>

    /**
     * Lista exercícios ativos por academia
     * Endpoint: GET /api/exercicios/academia/{academia}/ativos
     */
    @GET("api/exercicios/academia/{academia}/ativos")
    suspend fun listarAtivosPorAcademia(@Path("academia") academia: String): Response<List<DataClassExercicio>>

    /**
     * Busca exercício por academia e código
     * Endpoint: GET /api/exercicios/academia/{academia}/codigo/{codigo}
     */
    @GET("api/exercicios/academia/{academia}/codigo/{codigo}")
    suspend fun buscarExercicioCompleto(
        @Path("academia") academia: String,
        @Path("codigo") codigo: String
    ): Response<DataClassExercicio>

    /**
     * Busca exercícios por tipo na academia padrão
     * Endpoint: GET /api/exercicios/tipo/{tipo}
     */
    @GET("api/exercicios/tipo/{tipo}")
    suspend fun buscarPorTipo(@Path("tipo") tipo: String): Response<List<DataClassExercicio>>

    /**
     * Busca exercícios ativos por tipo na academia padrão
     * Endpoint: GET /api/exercicios/tipo/{tipo}/ativos
     */
    @GET("api/exercicios/tipo/{tipo}/ativos")
    suspend fun buscarAtivosPorTipo(@Path("tipo") tipo: String): Response<List<DataClassExercicio>>

    /**
     * Busca exercícios por dias de treino na academia padrão
     * Endpoint: GET /api/exercicios/dias-treino/{diasTreino}
     */
    @GET("api/exercicios/dias-treino/{diasTreino}")
    suspend fun buscarPorDiasTreino(@Path("diasTreino") diasTreino: String): Response<List<DataClassExercicio>>

    /**
     * Busca exercícios por descrição na academia padrão
     * Endpoint: GET /api/exercicios/buscar
     */
    @GET("api/exercicios/buscar")
    suspend fun buscarPorDescricao(@Query("descricao") descricao: String?): Response<List<DataClassExercicio>>

    /**
     * Lista tipos distintos na academia padrão
     * Endpoint: GET /api/exercicios/tipos
     */
    @GET("api/exercicios/tipos")
    suspend fun listarTiposDistintos(): Response<List<String>>

    /**
     * Lista dias de treino distintos na academia padrão
     * Endpoint: GET /api/exercicios/dias-treino
     */
    @GET("api/exercicios/dias-treino")
    suspend fun listarDiasTreinoDistintos(): Response<List<String>>

    /**
     * Gera próximo código na academia padrão
     * Endpoint: GET /api/exercicios/proximo-codigo
     */
    @GET("api/exercicios/proximo-codigo")
    suspend fun gerarProximoCodigo(@Query("prefixo") prefixo: String = "EX"): Response<String>

    /**
     * Verifica se exercício existe na academia padrão
     * Endpoint: GET /api/exercicios/codigo/{codigo}/existe
     */
    @GET("api/exercicios/codigo/{codigo}/existe")
    suspend fun exercicioExiste(@Path("codigo") codigo: String): Response<Boolean>

    // ==============================================
    // MÉTODO POST - CRIAÇÃO
    // ==============================================

    /**
     * Cria exercício na academia padrão
     * Endpoint: POST /api/exercicios
     */
    @POST("api/exercicios")
    suspend fun criarExercicio(@Body exercicio: DataClassExercicio): Response<DataClassExercicio>

    /**
     * Clona exercício na academia padrão
     * Endpoint: POST /api/exercicios/{codigo}/clonar
     */
    @POST("api/exercicios/{codigo}/clonar")
    suspend fun clonarExercicio(
        @Path("codigo") codigo: String,
        @Query("novoCodigo") novoCodigo: String? = null
    ): Response<DataClassExercicio>

    // ==============================================
    // MÉTODO PUT - ATUALIZAÇÃO COMPLETA
    // ==============================================

    /**
     * Atualiza exercício na academia padrão
     * Endpoint: PUT /api/exercicios/{codigo}
     */
    @PUT("api/exercicios/{codigo}")
    suspend fun atualizarExercicio(
        @Path("codigo") codigo: String,
        @Body exercicio: DataClassExercicio
    ): Response<DataClassExercicio>

    // ==============================================
    // MÉTODO PATCH - ATUALIZAÇÃO PARCIAL
    // ==============================================

    /**
     * Ativa exercício na academia padrão
     * Endpoint: PATCH /api/exercicios/{codigo}/ativar
     */
    @PATCH("api/exercicios/{codigo}/ativar")
    suspend fun ativarExercicio(@Path("codigo") codigo: String): Response<DataClassExercicio>

    /**
     * Inativa exercício na academia padrão
     * Endpoint: PATCH /api/exercicios/{codigo}/inativar
     */
    @PATCH("api/exercicios/{codigo}/inativar")
    suspend fun inativarExercicio(@Path("codigo") codigo: String): Response<DataClassExercicio>

    // ==============================================
    // MÉTODO DELETE - EXCLUSÃO
    // ==============================================

    /**
     * Exclui exercício logicamente (soft delete)
     * Endpoint: DELETE /api/exercicios/{codigo}
     */
    @DELETE("api/exercicios/{codigo}")
    suspend fun excluirExercicioLogico(@Path("codigo") codigo: String): Response<Void>

    /**
     * Exclui exercício fisicamente (hard delete)
     * Endpoint: DELETE /api/exercicios/{codigo}/fisico
     */
    @DELETE("api/exercicios/{codigo}/fisico")
    suspend fun excluirExercicioFisico(@Path("codigo") codigo: String): Response<Void>

    // ==============================================
    // OUTROS ENDPOINTS
    // ==============================================

    /**
     * Exporta exercícios ativos da academia padrão
     * Endpoint: GET /api/exercicios/exportar
     */
    @GET("api/exercicios/exportar")
    suspend fun exportarExerciciosAtivos(): Response<List<DataClassExercicio>>
}