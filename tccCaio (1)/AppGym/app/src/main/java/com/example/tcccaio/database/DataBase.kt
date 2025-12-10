package com.example.tcccaio.dataBase

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.example.tcccaio.dataClass.DataClassAluno
import com.example.tcccaio.dataClass.DataClassAlunoExercicio
import com.example.tcccaio.dataClass.DataClassExercicio
import com.example.tcccaio.dataClass.DataClassPerfil
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

class DatabaseSqlLite(context: Context?, factory: SQLiteDatabase.CursorFactory?) :
    SQLiteOpenHelper(context, DATABASE_NAME, factory, DATABASE_VERSION) {

    // Configurações estáticas da base de dados
    companion object {
        private const val DATABASE_NAME = "DB_FOCUSFIT.DB"
        private const val DATABASE_VERSION = 1

        // Constante para controle de logs (alterar para false em produção)
        private const val ENABLE_LOGS = false
    }

    // Criação inicial da estrutura do banco de dados
    override fun onCreate(db: SQLiteDatabase) {
        onCreatePerfil(db)
        onCreateAluno(db)
        onCreateAlunoExercicio(db)
        onCreateExercicio(db)
    }

    // Atualização da estrutura do banco (exclui e recria todas as tabelas)
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onUpgradePerfil(db)
        onUpgradeAluno(db)
        onUpgradeAlunoExercicio(db)
        onUpgradeExercicio(db)
    }

    /**
     * CRIAÇÃO DAS TABELAS
     */

    private fun onCreatePerfil(db: SQLiteDatabase) {
        val query = """
            CREATE TABLE perfil (
                username TEXT NOT NULL,
                password TEXT NOT NULL,
                tipo CHAR(1),
                academia TEXT,
                dthrstatus DATETIME DEFAULT CURRENT_TIMESTAMP,
                dthrinclusao DATETIME DEFAULT CURRENT_TIMESTAMP,
                dthralteracao DATETIME DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (username)
            )
        """.trimIndent()
        db.execSQL(query)
    }

    private fun onCreateAluno(db: SQLiteDatabase) {
        val query = """
            CREATE TABLE IF NOT EXISTS aluno (
                academia TEXT NOT NULL,
                username TEXT NOT NULL,
                professor TEXT NOT NULL,
                nome TEXT,
                idade INTEGER DEFAULT 0,
                altura REAL DEFAULT 0.0,
                peso REAL DEFAULT 0.0,
                imc REAL DEFAULT 0.0,
                proposito TEXT,
                diastreino TEXT,
                obs TEXT,
                status VARCHAR(2) DEFAULT '1',
                enabled VARCHAR(2) DEFAULT '1',
                dthrstatus DATETIME DEFAULT CURRENT_TIMESTAMP,
                dthrinclusao DATETIME DEFAULT CURRENT_TIMESTAMP,
                dthralteracao DATETIME DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (academia, username)
            )
        """.trimIndent()
        db.execSQL(query)
    }

    private fun onCreateAlunoExercicio(db: SQLiteDatabase) {
        val query = """
            CREATE TABLE IF NOT EXISTS alunoexercicio (
                academia TEXT NOT NULL,
                username TEXT NOT NULL,
                exercicio TEXT NOT NULL,
                professor TEXT,
                serie TEXT,
                repeticao TEXT,
                duracao TEXT,
                diastreino TEXT,
                obs TEXT,
                status VARCHAR(2),
                enabled VARCHAR(2),
                dthrstatus DATETIME DEFAULT CURRENT_TIMESTAMP,
                dthrinclusao DATETIME DEFAULT CURRENT_TIMESTAMP,
                dthralteracao DATETIME DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (academia, username, exercicio)
            )
        """.trimIndent()
        db.execSQL(query)
    }

    private fun onCreateExercicio(db: SQLiteDatabase) {
        val query = """
            CREATE TABLE IF NOT EXISTS exercicio (
                academia VARCHAR(10) NOT NULL,
                codigo VARCHAR(20) NOT NULL,
                descricao TEXT,
                tipo TEXT,
                serie TEXT,
                repeticao TEXT,
                duracao TEXT,
                obs TEXT,
                status VARCHAR(2),
                enabled VARCHAR(2),
                dthrstatus DATETIME DEFAULT CURRENT_TIMESTAMP,
                dthrinclusao DATETIME DEFAULT CURRENT_TIMESTAMP,
                dthralteracao DATETIME DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (academia, codigo)
            )
        """.trimIndent()
        db.execSQL(query)
    }

    /**
     * ATUALIZAÇÃO DAS TABELAS (DROP E RECRIAÇÃO)
     */

    private fun onUpgradePerfil(db: SQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS perfil")
        onCreatePerfil(db)
    }

    private fun onUpgradeAluno(db: SQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS aluno")
        onCreateAluno(db)
    }

    private fun onUpgradeAlunoExercicio(db: SQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS alunoexercicio")
        onCreateAlunoExercicio(db)
    }

    private fun onUpgradeExercicio(db: SQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS exercicio")
        onCreateExercicio(db)
    }

    /**
     * OPERAÇÕES DE LEITURA (SELECT)
     */

    fun readRecordsPerfil(username: String): Cursor? {
        return try {
            val db = this.readableDatabase
            val where = if (username.isNotBlank()) " WHERE username = ?" else ""
            val args = if (username.isNotBlank()) arrayOf(username.trim()) else null
            db.rawQuery("SELECT * FROM perfil$where", args)
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao ler perfil", e)
            null
        }
    }

    fun existPerfilUsername(username: String): Boolean {
        var cursor: Cursor? = null
        return try {
            cursor = readRecordsPerfil(username)
            cursor?.count ?: 0 > 0
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao verificar perfil", e)
            false
        } finally {
            cursor?.close()
        }
    }

    fun readRecordsAluno(academia: String, username: String): Cursor? {
        return try {
            val db = this.readableDatabase
            val selectionBuilder = StringBuilder()
            val selectionArgs = mutableListOf<String>()

            if (academia.isNotBlank()) {
                selectionBuilder.append("academia = ?")
                selectionArgs.add(academia.trim())
            }

            if (username.isNotBlank()) {
                if (selectionBuilder.isNotEmpty()) selectionBuilder.append(" AND ")
                selectionBuilder.append("username = ?")
                selectionArgs.add(username.trim())
            }

            val selection = if (selectionBuilder.isNotEmpty()) selectionBuilder.toString() else null
            val args = if (selectionArgs.isNotEmpty()) selectionArgs.toTypedArray() else null

            db.query("aluno", null, selection, args, null, null, null)
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao ler aluno", e)
            null
        }
    }

    fun readRecordsAlunoExercicio(academia: String, username: String, exercicio: String): Cursor? {
        return try {
            val db = this.readableDatabase
            val selection = StringBuilder()
            val selectionArgs = mutableListOf<String>()

            if (academia.isNotBlank()) {
                selection.append("academia = ?")
                selectionArgs.add(academia.trim())
            }

            if (username.isNotBlank()) {
                if (selection.isNotEmpty()) selection.append(" AND ")
                selection.append("username = ?")
                selectionArgs.add(username.trim())
            }

            val args = if (selectionArgs.isNotEmpty()) selectionArgs.toTypedArray() else null

            db.query("alunoexercicio", null,
                if (selection.isNotEmpty()) selection.toString() else null,
                args, null, null, null)
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao ler aluno-exercicio", e)
            null
        }
    }

    fun readRecordsExercicio(academia: String, codigo: String): Cursor? {
        return try {
            val db = this.readableDatabase
            val safeAcademia = academia.trim()
            val safeCodigo = codigo.trim()

            val selection = buildString {
                if (safeAcademia.isNotEmpty()) {
                    append("academia = ?")
                }
                if (safeAcademia.isNotEmpty() && safeCodigo.isNotEmpty()) {
                    append(" AND ")
                }
                if (safeCodigo.isNotEmpty()) {
                    append("codigo = ?")
                }
            }

            val selectionArgs = mutableListOf<String>().apply {
                if (safeAcademia.isNotEmpty()) add(safeAcademia)
                if (safeCodigo.isNotEmpty()) add(safeCodigo)
            }.toTypedArray()

            db.query("exercicio", null,
                if (selection.isEmpty()) null else selection,
                if (selectionArgs.isEmpty()) null else selectionArgs,
                null, null, "descricao ASC")
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao ler exercício", e)
            null
        }
    }

    /**
     * OPERAÇÕES DE INSERÇÃO/ATUALIZAÇÃO (UPSERT)
     */

    fun onInsertOrUpdatePerfil(dataClassPerfil: DataClassPerfil): Long {
        return try {
            val database = this.writableDatabase
            var operationResult: Long = -1

            database.use { db ->
                db.beginTransaction()
                try {
                    val values = ContentValues().apply {
                        put("password", dataClassPerfil.password)
                        put("tipo", dataClassPerfil.tipo)
                        put("academia", dataClassPerfil.academia)
                        put("dthrstatus", dataClassPerfil.dthrstatus)
                        put("dthrinclusao", dataClassPerfil.dthrinclusao)
                        put("dthralteracao", dataClassPerfil.dthralteracao)
                    }

                    val username = dataClassPerfil.username?.toString() ?: return@use -1

                    val query = "SELECT username FROM perfil WHERE username = ?"
                    val cursor = db.rawQuery(query, arrayOf(username))

                    cursor.use {
                        if (it.count == 0) {
                            values.put("username", username)
                            operationResult = db.insert("perfil", null, values)
                        } else {
                            val rowsAffected = db.update("perfil", values, "username = ?", arrayOf(username))
                            operationResult = if (rowsAffected > 0) 1 else -1
                        }
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            }
            operationResult
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao salvar perfil", e)
            -1
        }
    }

    fun onInsertOrUpdateAluno(dataClassAluno: DataClassAluno): Long {
        return try {
            val database = this.writableDatabase
            var operationResult: Long = -1

            database.use { db ->
                db.beginTransaction()
                try {
                    val academia = dataClassAluno.academia?.toString()?.trim()
                    val username = dataClassAluno.username?.toString()?.trim()

                    if (academia.isNullOrEmpty() || username.isNullOrEmpty()) {
                        if (ENABLE_LOGS) Log.w("Database", "Campos chave não informados")
                        return@use -1
                    }

                    val values = ContentValues().apply {
                        put("academia", dataClassAluno.academia ?: "")
                        put("username", dataClassAluno.username ?: "")
                        put("professor", dataClassAluno.professor ?: "")
                        put("nome", dataClassAluno.nome ?: "")
                        put("proposito", dataClassAluno.proposito ?: "")
                        put("diastreino", dataClassAluno.diastreino ?: "")
                        put("status", dataClassAluno.status ?: "")
                        put("enabled", dataClassAluno.enabled ?: "")
                        put("idade", dataClassAluno.idade ?: 0)
                        put("altura", dataClassAluno.altura ?: 0.00)
                        put("peso", dataClassAluno.peso ?: 0.00)
                        put("imc", dataClassAluno.imc ?: 0.00)
                        put("dthrstatus", dataClassAluno.dthrstatus ?: "")
                        put("dthrinclusao", dataClassAluno.dthrinclusao ?: "")
                        put("dthralteracao", dataClassAluno.dthralteracao ?: "")
                    }

                    val exists = db.rawQuery(
                        "SELECT 1 FROM aluno WHERE academia = ? AND username = ?",
                        arrayOf(academia, username)
                    ).use { it.count > 0 }

                    operationResult = if (exists) {
                        val rowsAffected = db.update(
                            "aluno", values,
                            "academia = ? AND username = ?",
                            arrayOf(academia, username)
                        )
                        if (rowsAffected > 0) 1 else -1
                    } else {
                        db.insert("aluno", null, values)
                    }

                    db.setTransactionSuccessful()
                } catch (e: Exception) {
                    if (ENABLE_LOGS) Log.e("Database", "Erro na transação do aluno", e)
                    operationResult = -1
                } finally {
                    db.endTransaction()
                }
            }
            operationResult
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao salvar aluno", e)
            -1
        }
    }

    fun onInsertOrUpdateAlunoExercicio(dataClassAlunoExercicio: DataClassAlunoExercicio): Long {
        return try {
            val database = this.writableDatabase
            var operationResult: Long = -1

            database.use { db ->
                db.beginTransaction()
                try {
                    val academia = dataClassAlunoExercicio.academia?.toString()?.trim()
                    val username = dataClassAlunoExercicio.username?.toString()?.trim()
                    val exercicio = dataClassAlunoExercicio.exercicio?.toString()?.trim()

                    if (academia.isNullOrEmpty() || username.isNullOrEmpty() || exercicio.isNullOrEmpty()) {
                        if (ENABLE_LOGS) Log.w("Database", "Campos chave não informados")
                        return@use -1
                    }

                    val values = ContentValues().apply {
                        put("academia", dataClassAlunoExercicio.academia ?: "")
                        put("username", dataClassAlunoExercicio.username ?: "")
                        put("exercicio", dataClassAlunoExercicio.exercicio ?: "")
                        put("professor", dataClassAlunoExercicio.professor ?: "")
                        put("serie", dataClassAlunoExercicio.serie ?: "")
                        put("repeticao", dataClassAlunoExercicio.repeticao ?: "")
                        put("duracao", dataClassAlunoExercicio.duracao ?: "")
                        put("diastreino", dataClassAlunoExercicio.diastreino ?: "")
                        put("obs", dataClassAlunoExercicio.obs ?: "")
                        put("status", dataClassAlunoExercicio.status ?: "")
                        put("enabled", dataClassAlunoExercicio.enabled ?: "")
                        put("dthrstatus", dataClassAlunoExercicio.dthrstatus ?: "")
                        put("dthrinclusao", dataClassAlunoExercicio.dthrinclusao ?: "")
                        put("dthralteracao", dataClassAlunoExercicio.dthralteracao ?: "")
                    }

                    val exists = db.rawQuery(
                        "SELECT academia, username, exercicio FROM alunoexercicio WHERE academia = ? AND username = ? AND exercicio = ?",
                        arrayOf(academia, username, exercicio)
                    ).use { it.count > 0 }

                    operationResult = if (exists) {
                        val rowsAffected = db.update(
                            "alunoexercicio", values,
                            "academia = ? AND username = ? AND exercicio = ?",
                            arrayOf(academia, username, exercicio)
                        )
                        if (rowsAffected > 0) 1 else -1
                    } else {
                        db.insert("alunoexercicio", null, values)
                    }

                    db.setTransactionSuccessful()
                } catch (e: Exception) {
                    if (ENABLE_LOGS) Log.e("Database", "Erro na transação do aluno-exercicio", e)
                    operationResult = -1
                } finally {
                    db.endTransaction()
                }
            }
            operationResult
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao salvar aluno-exercicio", e)
            -1
        }
    }

    fun onInsertOrUpdateExercicio(dataClassExercicio: DataClassExercicio): Long {
        return try {
            val database = this.writableDatabase
            var operationResult: Long = -1

            database.use { db ->
                db.beginTransaction()
                try {
                    val academia = dataClassExercicio.academia?.toString()?.trim()
                    val codigo = dataClassExercicio.codigo?.toString()?.trim()

                    if (academia.isNullOrEmpty() || codigo.isNullOrEmpty()) {
                        if (ENABLE_LOGS) Log.e("Database", "Campos chave obrigatórios não informados")
                        return@use -1
                    }

                    val values = ContentValues().apply {
                        put("academia", dataClassExercicio.academia ?: "")
                        put("codigo", dataClassExercicio.codigo ?: "")
                        put("descricao", dataClassExercicio.descricao ?: "")
                        put("tipo", dataClassExercicio.tipo ?: "")
                        put("serie", dataClassExercicio.serie ?: "")
                        put("repeticao", dataClassExercicio.repeticao ?: "")
                        put("obs", dataClassExercicio.obs ?: "")
                        put("enabled", dataClassExercicio.enabled ?: "1")
                        put("status", dataClassExercicio.status ?: "1")
                        put("dthrstatus", dataClassExercicio.dthrstatus ?: "")
                        put("dthrinclusao", dataClassExercicio.dthrinclusao ?: "")
                        put("dthralteracao", dataClassExercicio.dthralteracao ?: "")
                    }

                    val exists = db.rawQuery(
                        "SELECT academia, codigo FROM exercicio WHERE academia = ? AND codigo = ?",
                        arrayOf(academia, codigo)
                    ).use { it.count > 0 }

                    operationResult = if (exists) {
                        val rowsAffected = db.update(
                            "exercicio", values,
                            "academia = ? AND codigo = ?",
                            arrayOf(academia, codigo)
                        )
                        if (rowsAffected > 0) 1 else -1
                    } else {
                        db.insert("exercicio", null, values)
                    }

                    db.setTransactionSuccessful()
                } catch (e: Exception) {
                    if (ENABLE_LOGS) Log.e("Database", "Erro na transação do exercício", e)
                    operationResult = -1
                } finally {
                    db.endTransaction()
                }
            }
            operationResult
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro ao salvar exercício", e)
            -1
        }
    }

    /**
     * OPERAÇÕES DE EXCLUSÃO (DELETE)
     */

    fun onDeleteAluno(academia: String, username: String): Boolean {
        return try {
            writableDatabase.use { db ->
                if (academia.isBlank() && username.isBlank()) {
                    if (ENABLE_LOGS) Log.e("Database", "Exclusão bloqueada: Nenhum critério fornecido")
                    return false
                }

                val conditions = mutableListOf<String>()
                val args = mutableListOf<String>()

                if (academia.isNotBlank()) {
                    conditions.add("academia = ?")
                    args.add(academia.trim())
                }

                if (username.isNotBlank()) {
                    conditions.add("username = ?")
                    args.add(username.trim())
                }

                val whereClause = conditions.joinToString(" AND ")
                val selectionArgs = args.toTypedArray()

                val rowsDeleted = db.delete("aluno", whereClause, selectionArgs)
                rowsDeleted > 0
            }
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro na exclusão de aluno", e)
            false
        }
    }

    fun onDeleteAlunoExercicio(academia: String, username: String, exercicio: String): Boolean {
        return try {
            writableDatabase.use { db ->
                if (academia.isBlank() && username.isBlank() && exercicio.isBlank()) {
                    if (ENABLE_LOGS) Log.e("Database", "Exclusão bloqueada: Nenhum critério fornecido")
                    return false
                }

                val conditions = mutableListOf<String>()
                val args = mutableListOf<String>()

                if (academia.isNotBlank()) {
                    conditions.add("academia = ?")
                    args.add(academia.trim())
                }

                if (username.isNotBlank()) {
                    conditions.add("username = ?")
                    args.add(username.trim())
                }

                if (exercicio.isNotBlank()) {
                    conditions.add("exercicio = ?")
                    args.add(exercicio.trim())
                }

                val whereClause = conditions.joinToString(" AND ")
                val selectionArgs = args.toTypedArray()

                val rowsDeleted = db.delete("alunoexercicio", whereClause, selectionArgs)
                rowsDeleted > 0
            }
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro na exclusão de aluno-exercício", e)
            false
        }
    }

    fun onDeleteExercicio(academia: String?, codigo: String?): Boolean {
        return try {
            writableDatabase.use { db ->
                db.delete("exercicio", null, null)
                true
            }
        } catch (e: Exception) {
            if (ENABLE_LOGS) Log.e("Database", "Erro na exclusão de exercício", e)
            false
        }
    }

    /**
     * DADOS DE TESTE (MOCK DATA)
     *
     * Estas funções populam o banco com dados fictícios para fins de desenvolvimento e teste.
     * Remover ou desativar em produção.
     */

    fun onInsertFakeAluno() {
        // Dados fictícios de alunos
        val alunos = listOf(
            DataClassAluno(
                academia = "0000000019",
                username = "248.735.190-04",
                nome = "João Silva Santos",
                professor = "529.982.247-25",
                idade = Random.nextInt(10, 88),
                altura = Random.nextDouble(1.0, 2.5),
                peso = Random.nextDouble(20.0, 120.0),
                proposito = "DIVERSOS",
                diastreino = "0123456",
                status = "1",
                enabled = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassAluno(
                academia = "0000000019",
                username = "431.876.340-29",
                nome = "Maria Oliveira Costa",
                professor = "529.982.247-25",
                idade = Random.nextInt(10, 88),
                altura = Random.nextDouble(1.0, 2.5),
                peso = Random.nextDouble(20.0, 120.0),
                proposito = "DIVERSOS",
                diastreino = "0123456",
                status = "1",
                enabled = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassAluno(
                academia = "0000000019",
                username = "759.213.480-54",
                nome = "Pedro Almeida Souza",
                professor = "529.982.247-25",
                idade = Random.nextInt(10, 88),
                altura = Random.nextDouble(1.0, 2.5),
                peso = Random.nextDouble(20.0, 120.0),
                proposito = "DIVERSOS",
                diastreino = "0123456",
                status = "1",
                enabled = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassAluno(
                academia = "0000000019",
                username = "692.347.120-83",
                nome = "Ana Pereira Lima",
                professor = "529.982.247-25",
                idade = Random.nextInt(10, 88),
                altura = Random.nextDouble(1.0, 2.5),
                peso = Random.nextDouble(20.0, 120.0),
                proposito = "DIVERSOS",
                diastreino = "0123456",
                status = "1",
                enabled = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassAluno(
                academia = "0000000019",
                username = "185.964.730-42",
                nome = "Carlos Rodrigues Martins",
                professor = "529.982.247-25",
                idade = Random.nextInt(10, 88),
                altura = Random.nextDouble(1.0, 2.5),
                peso = Random.nextDouble(20.0, 120.0),
                proposito = "DIVERSOS",
                diastreino = "0123456",
                status = "1",
                enabled = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            )
        )

        alunos.forEach { aluno ->
            onInsertOrUpdateAluno(aluno)
        }

        // Inserir exercícios fictícios para os alunos
        onInsertFakeAlunoExercicio()
    }

    fun onInsertFakeExercicio() {
        // Dados fictícios de exercícios
        val exercicios = listOf(
            DataClassExercicio(
                academia = "0000000019", codigo = "EX001",
                descricao = "Supino Reto com Barra - Banco Plano", tipo = "MUSCULACAO",
                serie = "4", repeticao = "12", duracao = "12",
                obs = "Controle a descida e empurre com força",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassExercicio(
                academia = "0000000019", codigo = "EX002",
                descricao = "Agachamento Livre com Barra", tipo = "MUSCULACAO",
                serie = "4", repeticao = "10", duracao = "10",
                obs = "Mantenha as costas retas e desça até 90°",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassExercicio(
                academia = "0000000019", codigo = "EX003",
                descricao = "Esteira - Corrida Contínua", tipo = "CARDIO",
                serie = "1", repeticao = "20min", duracao = "20",
                obs = "Manter ritmo constante, zona de queima de gordura",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassExercicio(
                academia = "0000000019", codigo = "EX004",
                descricao = "Remada Curvada com Barra", tipo = "MUSCULACAO",
                serie = "4", repeticao = "12", duracao = "12",
                obs = "Tronco paralelo ao chão, puxar barra na direção do umbigo",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassExercicio(
                academia = "0000000019", codigo = "EX005",
                descricao = "Desenvolvimento Militar com Barra", tipo = "MUSCULACAO",
                serie = "3", repeticao = "10", duracao = "10",
                obs = "Sentado, empurre a barra acima da cabeça com controle",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            ),
            DataClassExercicio(
                academia = "0000000019", codigo = "EX006",
                descricao = "Bicicleta Ergométrica - Sprint Intervalado", tipo = "CARDIO",
                serie = "8", repeticao = "30s/30s",
                obs = "30s máximo esforço, 30s recuperação ativa",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(),
                dthrinclusao = getCurrentDateTime(),
                dthralteracao = getCurrentDateTime()
            )
            // Adicionar mais exercícios conforme necessário...
        )

        exercicios.forEach { exercicio ->
            onInsertOrUpdateExercicio(exercicio)
        }
    }

    fun onInsertFakeAlunoExercicio() {
        // Associa exercícios fictícios aos alunos
        val associacoes = listOf(
            // Aluno 1
            DataClassAlunoExercicio(
                academia = "0000000019", username = "248.735.190-04", exercicio = "EX001",
                serie = "4", repeticao = "12", obs = "Controle a descida e empurre com força",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(), dthrinclusao = getCurrentDateTime(), dthralteracao = getCurrentDateTime()
            ),
            DataClassAlunoExercicio(
                academia = "0000000019", username = "248.735.190-04", exercicio = "EX002",
                serie = "4", repeticao = "10", obs = "Mantenha as costas retas e desça até 90°",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(), dthrinclusao = getCurrentDateTime(), dthralteracao = getCurrentDateTime()
            ),
            // Aluno 2
            DataClassAlunoExercicio(
                academia = "0000000019", username = "431.876.340-29", exercicio = "EX001",
                serie = "4", repeticao = "12", obs = "Controle a descida e empurre com força",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(), dthrinclusao = getCurrentDateTime(), dthralteracao = getCurrentDateTime()
            ),
            DataClassAlunoExercicio(
                academia = "0000000019", username = "431.876.340-29", exercicio = "EX002",
                serie = "4", repeticao = "10", obs = "Mantenha as costas retas e desça até 90°",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(), dthrinclusao = getCurrentDateTime(), dthralteracao = getCurrentDateTime()
            ),
            // Aluno 3
            DataClassAlunoExercicio(
                academia = "0000000019", username = "759.213.480-54", exercicio = "EX001",
                serie = "4", repeticao = "12", obs = "Controle a descida e empurre com força",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(), dthrinclusao = getCurrentDateTime(), dthralteracao = getCurrentDateTime()
            ),
            DataClassAlunoExercicio(
                academia = "0000000019", username = "759.213.480-54", exercicio = "EX002",
                serie = "4", repeticao = "10", obs = "Mantenha as costas retas e desça até 90°",
                enabled = "1", status = "1",
                dthrstatus = getCurrentDateTime(), dthrinclusao = getCurrentDateTime(), dthralteracao = getCurrentDateTime()
            )
            // Adicionar mais associações conforme necessário...
        )

        associacoes.forEach { associacao ->
            onInsertOrUpdateAlunoExercicio(associacao)
        }
    }

    /**
     * FUNÇÃO AUXILIAR
     */

    private fun getCurrentDateTime(): String {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
    }
}