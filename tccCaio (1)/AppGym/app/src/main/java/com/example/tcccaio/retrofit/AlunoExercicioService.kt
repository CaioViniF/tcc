package com.example.tcccaio.retrofit

import com.example.tcccaio.dataClass.DataClassAlunoExercicio
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Interface AlunoExercicioService para comunicação com API REST usando Retrofit
// Define todos os endpoints HTTP disponíveis para operações CRUD de exercícios de alunos

interface AlunoExercicioService {

    // ==============================================
    // MÉTODO GET - CONSULTAS
    // ==============================================

    /**
     * Busca todos os exercícios cadastrados no sistema
     * Endpoint: GET /api/alunoexercicios/listarTodos
     *
     * @return Response<List<DataClassAlunoExercicio>> - Resposta contendo lista de exercícios ou erro
     * @throws HttpException se ocorrer erro na requisição (4xx, 5xx)
     */
    @GET("api/alunoexercicios/listarTodos")
    suspend fun getAllExercicios(): Response<List<DataClassAlunoExercicio>>

    /**
     * Busca um exercício específico pela combinação de academia, username e exercício
     * Endpoint: GET /api/alunoexercicios/{academia}/{username}/{exercicio}
     *
     * @param academia Identificador único da academia (parte da chave primária composta)
     * @param username Identificador único do aluno dentro da academia (parte da chave primária composta)
     * @param exercicio Nome do exercício (parte da chave primária composta)
     * @return Response<DataClassAlunoExercicio> - Resposta contendo o exercício encontrado ou erro 404 se não existir
     */
    @GET("/api/alunoexercicios/{academia}/{username}/{exercicio}")
    suspend fun getExercicioById(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Path("exercicio") exercicio: String
    ): Response<DataClassAlunoExercicio>

    /**
     * Busca exercícios de um aluno específico
     * Endpoint: GET /api/alunoexercicios/aluno/{academia}/{username}
     *
     * @param academia Identificador da academia
     * @param username Username do aluno
     * @return Response<List<DataClassAlunoExercicio>> - Lista de exercícios do aluno especificado
     */
    @GET("/api/alunoexercicios/aluno/{academia}/{username}")
    suspend fun getExerciciosByAluno(
        @Path("academia") academia: String,
        @Path("username") username: String
    ): Response<List<DataClassAlunoExercicio>>

    /**
     * Busca exercícios filtrando por descrição (busca parcial, case-insensitive)
     * Endpoint: GET /api/alunoexercicios/buscar/{descricao}
     *
     * @param descricao Termo de busca para filtrar exercícios pela descrição
     * @return Response<List<DataClassAlunoExercicio>> - Lista de exercícios que correspondem ao filtro
     */
    @GET("/api/alunoexercicios/buscar/{descricao}")
    suspend fun getExerciciosByDescricao(@Path("descricao") descricao: String): Response<List<DataClassAlunoExercicio>>

    /**
     * Busca todos os exercícios de uma academia específica
     * Endpoint: GET /api/alunoexercicios/academia/{academia}
     *
     * @param academia Código da academia para filtrar exercícios
     * @return Response<List<DataClassAlunoExercicio>> - Lista de exercícios da academia especificada
     */
    @GET("/api/alunoexercicios/academia/{academia}")
    suspend fun getExerciciosByAcademia(@Path("academia") academia: String): Response<List<DataClassAlunoExercicio>>

    /**
     * Busca todos os exercícios que são orientados por um professor específico
     * Endpoint: GET /api/alunoexercicios/professor/{professor}
     *
     * @param professor Nome do professor para filtrar exercícios
     * @return Response<List<DataClassAlunoExercicio>> - Lista de exercícios do professor especificado
     */
    @GET("/api/alunoexercicios/professor/{professor}")
    suspend fun getExerciciosByProfessor(@Path("professor") professor: String): Response<List<DataClassAlunoExercicio>>

    /**
     * Busca apenas exercícios com status ativo (status = "1" e enabled = "1")
     * Endpoint: GET /api/alunoexercicios/ativos
     *
     * @return Response<List<DataClassAlunoExercicio>> - Lista de exercícios ativos no sistema
     */
    @GET("/api/alunoexercicios/ativos")
    suspend fun getExerciciosAtivos(): Response<List<DataClassAlunoExercicio>>

    /**
     * Busca exercícios por tipo de série
     * Endpoint: GET /api/alunoexercicios/serie/{serie}
     *
     * @param serie Tipo de série para filtrar exercícios
     * @return Response<List<DataClassAlunoExercicio>> - Lista de exercícios com o tipo de série especificado
     */
    @GET("/api/alunoexercicios/serie/{serie}")
    suspend fun getExerciciosBySerie(@Path("serie") serie: String): Response<List<DataClassAlunoExercicio>>

    /**
     * Busca exercícios por dias de treino
     * Endpoint: GET /api/alunoexercicios/diatreino/{diatreino}
     *
     * @param diatreino Dias de treino para filtrar exercícios (ex: "123" para segunda, terça, quarta)
     * @return Response<List<DataClassAlunoExercicio>> - Lista de exercícios com os dias de treino especificados
     */
    @GET("/api/alunoexercicios/diatreino/{diatreino}")
    suspend fun getExerciciosByDiaTreino(@Path("diatreino") diatreino: String): Response<List<DataClassAlunoExercicio>>

    // ==============================================
    // MÉTODO POST - CRIAÇÃO
    // ==============================================

    /**
     * Cria um novo exercício no sistema
     * Endpoint: POST /api/alunoexercicios
     *
     * @param exercicio Objeto DataClassAlunoExercicio contendo todos os dados do novo exercício
     * @return Response<DataClassAlunoExercicio> - Resposta contendo o exercício criado
     * @throws HttpException 400 se validação falhar, 409 se exercício já existir
     */
    @POST("/api/alunoexercicios")
    suspend fun createExercicio(@Body exercicio: DataClassAlunoExercicio): Response<DataClassAlunoExercicio>

    // ==============================================
    // MÉTODO PUT - ATUALIZAÇÃO COMPLETA
    // ==============================================

    /**
     * Atualiza completamente um exercício existente (substitui todos os campos)
     * Endpoint: PUT /api/alunoexercicios/{academia}/{username}/{exercicio}
     *
     * @param academia Academia do exercício a ser atualizado
     * @param username Username do aluno do exercício a ser atualizado
     * @param exercicio Nome do exercício a ser atualizado
     * @param exercicioObj Objeto DataClassAlunoExercicio com todos os campos atualizados
     * @return Response<DataClassAlunoExercicio> - Exercício atualizado ou erro 404 se não encontrado
     */
    @PUT("/api/alunoexercicios/{academia}/{username}/{exercicio}")
    suspend fun updateExercicio(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Path("exercicio") exercicio: String,
        @Body exercicioObj: DataClassAlunoExercicio
    ): Response<DataClassAlunoExercicio>

    // ==============================================
    // MÉTODO PATCH - ATUALIZAÇÃO PARCIAL
    // ==============================================

    /**
     * Atualiza parcialmente um exercício (apenas campos especificados)
     * Endpoint: PATCH /api/alunoexercicios/{academia}/{username}/{exercicio}/status/{status}
     *
     * @param academia Academia do exercício a ser atualizado
     * @param username Username do aluno do exercício a ser atualizado
     * @param exercicio Nome do exercício a ser atualizado
     * @param status Novo status a ser aplicado ("1" para ativo, outros para inativo)
     * @return Response<Void> - Resposta vazia indicando sucesso (HTTP 200) ou erro
     */
    @PATCH("/api/alunoexercicios/{academia}/{username}/{exercicio}/status/{status}")
    suspend fun updateExercicioStatus(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Path("exercicio") exercicio: String,
        @Path("status") status: String
    ): Response<Void>

    /**
     * Atualiza parcialmente um exercício (apenas campos especificados)
     * Endpoint: PATCH /api/alunoexercicios/{academia}/{username}/{exercicio}/enabled/{enabled}
     *
     * @param academia Academia do exercício a ser atualizado
     * @param username Username do aluno do exercício a ser atualizado
     * @param exercicio Nome do exercício a ser atualizado
     * @param enabled Novo valor enabled a ser aplicado ("1" para habilitado, "0" para desabilitado)
     * @return Response<Void> - Resposta vazia indicando sucesso (HTTP 200) ou erro
     */
    @PATCH("/api/alunoexercicios/{academia}/{username}/{exercicio}/enabled/{enabled}")
    suspend fun updateExercicioEnabled(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Path("exercicio") exercicio: String,
        @Path("enabled") enabled: String
    ): Response<Void>

    /**
     * Atualização parcial genérica de exercício
     * Endpoint: PATCH /api/alunoexercicios/{academia}/{username}/{exercicio}
     *
     * @param academia Academia do exercício a ser atualizado
     * @param username Username do aluno do exercício a ser atualizado
     * @param exercicio Nome do exercício a ser atualizado
     * @param exercicioUpdates Objeto com apenas os campos que devem ser atualizados
     * @return Response<DataClassAlunoExercicio> - Exercício atualizado parcialmente
     */
    @PATCH("/api/alunoexercicios/{academia}/{username}/{exercicio}")
    suspend fun patchExercicio(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Path("exercicio") exercicio: String,
        @Body exercicioUpdates: DataClassAlunoExercicio
    ): Response<DataClassAlunoExercicio>

    // ==============================================
    // MÉTODO DELETE - EXCLUSÃO
    // ==============================================

    /**
     * Remove (desativa) um exercício do sistema
     * Endpoint: DELETE /api/alunoexercicios/{academia}/{username}/{exercicio}
     *
     * @param academia Academia do exercício a ser removido
     * @param username Username do aluno do exercício a ser removido
     * @param exercicio Nome do exercício a ser removido
     * @return Response<Void> - Resposta vazia indicando sucesso (HTTP 204) ou erro 404
     */
    @DELETE("/api/alunoexercicios/{academia}/{username}/{exercicio}")
    suspend fun deleteExercicio(
        @Path("academia") academia: String,
        @Path("username") username: String,
        @Path("exercicio") exercicio: String
    ): Response<Void>
}