package com.example.tcccaio.retrofit


import com.example.tcccaio.dataClass.DataClassAluno
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Interface AlunoService para comunicação com API REST usando Retrofit
// Define todos os endpoints HTTP disponíveis para operações CRUD de alunos

interface AlunoService {

    // ==============================================
    // MÉTODO GET - CONSULTAS
    // ==============================================

    /**
     * Busca todos os alunos cadastrados no sistema
     * Endpoint: GET /api/alunos/listarTodos
     *
     * @return Response<List<DataClassAluno>> - Resposta contendo lista de alunos ou erro
     * @throws HttpException se ocorrer erro na requisição (4xx, 5xx)
     */
    @GET("api/alunos/listarTodos")
    suspend fun getAllAlunos(): Response<List<DataClassAluno>>

    /**
     * Busca um aluno específico pela combinação de academia e username
     * Endpoint: GET /api/alunos/{academia}/{username}
     *
     * @param academia Identificador único da academia (parte da chave primária composta)
     * @param username Identificador único do aluno dentro da academia (parte da chave primária composta)
     * @return Response<DataClassAluno> - Resposta contendo o aluno encontrado ou erro 404 se não existir
     */
    @GET("/api/alunos/{academia}/{username}")
    suspend fun getAlunoById(
        @Path("academia") academia: String,
        @Path("username") username: String
    ): Response<DataClassAluno>

    /**
     * Busca alunos filtrando por nome (busca parcial, case-insensitive)
     * Endpoint: GET /api/alunos/buscar/{nome}
     *
     * @param nome Termo de busca para filtrar alunos pelo nome
     * @return Response<List<DataClassAluno>> - Lista de alunos que correspondem ao filtro
     */
    @GET("/api/alunos/buscar/{nome}")
    suspend fun getAlunosByNome(@Path("nome") nome: String): Response<List<DataClassAluno>>

    /**
     * Busca todos os alunos de uma academia específica
     * Endpoint: GET /api/alunos/academia/{academia}
     *
     * @param academia Código da academia para filtrar alunos
     * @return Response<List<DataClassAluno>> - Lista de alunos da academia especificada
     */
    @GET("/api/alunos/academia/{academia}")
    suspend fun getAlunosByAcademia(@Path("academia") academia: String): Response<List<DataClassAluno>>

    /**
     * Busca todos os alunos que são orientados por um professor específico
     * Endpoint: GET /api/alunos/professor/{professor}
     *
     * @param professor Nome do professor para filtrar alunos
     * @return Response<List<DataClassAluno>> - Lista de alunos do professor especificado
     */
    @GET("/api/alunos/professor/{professor}")
    suspend fun getAlunosByProfessor(@Path("professor") professor: String): Response<List<DataClassAluno>>

    /**
     * Busca apenas alunos com status ativo (status = "1" e enabled = "1")
     * Endpoint: GET /api/alunos/ativos
     *
     * @return Response<List<DataClassAluno>> - Lista de alunos ativos no sistema
     */
    @GET("/api/alunos/ativos")
    suspend fun getAlunosAtivos(): Response<List<DataClassAluno>>

    // ==============================================
    // MÉTODO POST - CRIAÇÃO
    // ==============================================

    /**
     * Cria um novo aluno no sistema
     * Endpoint: POST /api/alunos
     *
     * @param aluno Objeto DataClassAluno contendo todos os dados do novo aluno
     * @return Response<DataClassAluno> - Resposta contendo o aluno criado com ID gerado
     * @throws HttpException 400 se validação falhar, 409 se aluno já existir
     */
    @POST("/api/alunos")
    suspend fun createAluno(@Body aluno: DataClassAluno): Response<DataClassAluno>

    // ==============================================
    // MÉTODO PUT - ATUALIZAÇÃO COMPLETA
    // ==============================================

    /**
     * Atualiza completamente um aluno existente (substitui todos os campos)
     * Endpoint: PUT /api/alunos/{academia}/{username}
     *
     * @param academia Academia do aluno a ser atualizado
     * @param username Username do aluno a ser atualizado
     * @param aluno Objeto DataClassAluno com todos os campos atualizados
     * @return Response<DataClassAluno> - Aluno atualizado ou erro 404 se não encontrado
     */
    @PUT("/api/alunos/{academia}/{username}")
    suspend fun updateAluno(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Body aluno: DataClassAluno
    ): Response<DataClassAluno>

    // ==============================================
    // MÉTODO PATCH - ATUALIZAÇÃO PARCIAL
    // ==============================================

    /**
     * Atualiza parcialmente um aluno (apenas campos especificados)
     * Endpoint: PATCH /api/alunos/{academia}/{username}/status/{status}
     *
     * @param academia Academia do aluno a ser atualizado
     * @param username Username do aluno a ser atualizado
     * @param status Novo status a ser aplicado ("1" para ativo, outros para inativo)
     * @return Response<Void> - Resposta vazia indicando sucesso (HTTP 200) ou erro
     */
    @PATCH("/api/alunos/{academia}/{username}/status/{status}")
    suspend fun updateAlunoStatus(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Path("status") status: String
    ): Response<Void>

    /**
     * Atualização parcial genérica de aluno
     * Endpoint: PATCH /api/alunos/{academia}/{username}
     *
     * @param academia Academia do aluno a ser atualizado
     * @param username Username do aluno a ser atualizado
     * @param alunoUpdates Objeto com apenas os campos que devem ser atualizados
     * @return Response<DataClassAluno> - Aluno atualizado parcialmente
     */
    @PATCH("/api/alunos/{academia}/{username}")
    suspend fun patchAluno(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Body alunoUpdates: DataClassAluno
    ): Response<DataClassAluno>

    // ==============================================
    // MÉTODO DELETE - EXCLUSÃO
    // ==============================================

    /**
     * Remove (desativa) um aluno do sistema (soft delete)
     * Endpoint: DELETE /api/alunos/{academia}/{username}
     *
     * @param academia Academia do aluno a ser removido
     * @param username Username do aluno a ser removido
     * @return Response<Void> - Resposta vazia indicando sucesso (HTTP 204) ou erro 404
     */
    @DELETE("/api/alunos/{academia}/{username}")
    suspend fun deleteAluno(
        @Path("academia") academia: String,
        @Path("username") username: String
    ): Response<Void>
}
