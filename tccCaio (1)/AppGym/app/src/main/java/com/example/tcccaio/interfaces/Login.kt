package com.example.tcccaio.Interfaces

import android.content.Context
import android.database.Cursor
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.tcccaio.Componente.CaixaDeTexto
import com.example.tcccaio.R
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassAluno
import com.example.tcccaio.dialogs.CPFUtils.validarEFormatarCPF
import com.example.tcccaio.dialogs.ShowMessageBox
import com.example.tcccaio.retrofit.AlunoExercicioViewModel
import com.example.tcccaio.retrofit.AlunoViewModel
import com.example.tcccaio.ui.theme.MarketFocusColor
import com.example.tcccaio.ui.theme.MarketPrimaryColor
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Login(
    thisContext: Context, navController: NavController
) {
    // ViewModels para operações com alunos e exercícios
    val alunoViewModel: AlunoViewModel = viewModel()
    val exercicioViewModel: AlunoExercicioViewModel = viewModel()

    // Variáveis de estado
    var username: String by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisibility by remember { mutableStateOf(false) }
    var tipo by remember { mutableStateOf(1) }

    // Variáveis de controle de estado
    var isEditing by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var showMessage by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isUserName by remember { mutableStateOf(false) }

    // Observa os estados dos ViewModels
    val alunoState by alunoViewModel.alunoState.collectAsState()
    val exercicioState by exercicioViewModel.exercicioState.collectAsState()

    val coroutineScope = rememberCoroutineScope()

    // Verifica se existe algum registro na tabela ao inicializar
    LaunchedEffect(Unit) {
        val usuario = obterPrimeiroUsuario(thisContext)
        if (usuario.isNotEmpty()) {
            username = usuario
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ícone de About no canto superior direito
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = {
                    navController.navigate("About")
                },
                modifier = Modifier.padding(end = 8.dp, top = 8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_info_24),
                    contentDescription = "Sobre o aplicativo",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tipo de usuário
        Text(
            text = "Selecione seu tipo Usuário:",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Chamando a Opção
        TipoUsuario(
            onTipoSelecionado = { novoTipo ->
                tipo = novoTipo
            },
            enabled = true
        )

        Spacer(modifier = Modifier.width(16.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Título
                Text(
                    text = "Login",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 30.sp, fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Campo de usuário
                CaixaDeTexto(
                    value = username,
                    onValueChange = {
                        username = it
                        if (showMessage) {
                            showMessage = false
                        }
                    },
                    label = "Usuário (CPF-MF)*",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    focusedBorderColor = MarketFocusColor,
                    unfocusedBorderColor = MarketPrimaryColor.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Campo de senha
                CaixaDeTexto(
                    value = password,
                    onValueChange = {
                        password = it
                        if (showMessage) {
                            showMessage = false
                        }
                    },
                    label = "Senha*",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    visualTransformation = if (passwordVisibility) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisibility = !passwordVisibility }) {
                            Icon(
                                painter = if (passwordVisibility) painterResource(id = R.drawable.baseline_visibility_24)
                                else painterResource(id = R.drawable.baseline_visibility_off_24),
                                contentDescription = "Alternar Visibilidade da Senha"
                            )
                        }
                    },
                    focusedBorderColor = MarketFocusColor,
                    unfocusedBorderColor = MarketPrimaryColor.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Botões
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = {
                            // Limpa os campos ao cancelar
                            password = ""
                            username = ""
                            passwordVisibility = false
                            showMessage = false
                        },
                        enabled = !isLoading
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            // Validação básica dos campos
                            if (username.isEmpty() || password.isEmpty()) {
                                message = "Preencha todos os campos!"
                                isError = true
                                showMessage = true
                                return@Button
                            }

                            isLoading = true

                            // Executa a autenticação
                            coroutineScope.launch {
                                var authSuccess = false

                                try {
                                    // Valida e formata o CPF
                                    val cpfValidado = validarEFormatarCPF(username)

                                    Log.d("DEBUG DEBUG =======> ", cpfValidado.toString())

                                    if (cpfValidado != null) {
                                        val autenticado = true
                                        /*                                        // Executa autenticação com timeout
                                        val autenticado = withTimeoutOrNull(100L) { //  10000L
                                            autenticarUsuario(
                                                thisContext, cpfValidado, password
                                            )
                                        }
                                         */

                                        if (autenticado == true) {
                                            authSuccess = true

                                            // Baixa todos os alunos da API usando o ViewModel
                                            alunoViewModel.receivingRecords(
                                                thisContext,
                                                AlunoViewModel.AlunoOperation.GetAll,
                                                DataClassAluno() // Enviar objeto vazio já que não é usado para GetAll
                                            )

                                            // Se for aluno, baixa também seus exercícios
                                            if (tipo == 2) {
                                                exercicioViewModel.receivingRecords(
                                                    thisContext,
                                                    AlunoExercicioViewModel.ExercicioOperation.GetByAluno(
                                                        academia = "0000000019",
                                                        username = cpfValidado
                                                    )
                                                )
                                            }

                                            // Observa os estados dos ViewModels
                                            launch {
                                                alunoViewModel.alunoState.collect { estadoAluno ->
                                                    when (estadoAluno) {
                                                        is AlunoViewModel.AlunoState.Success -> {
                                                            message = estadoAluno.message
                                                            isError = false
                                                            showMessage = true

                                                            // Se for professor, navega diretamente
                                                            if (tipo == 1) {
                                                                navController.navigate("ShowAluno?academia=0000000019&username=${cpfValidado}")
                                                                isLoading = false
                                                            }
                                                            // Se for aluno, aguarda os exercícios
                                                        }

                                                        is AlunoViewModel.AlunoState.Error -> {
                                                            message = "Atenção alunos: ${estadoAluno.message}"
                                                            isError = true
                                                            showMessage = true

                                                            // Mesmo com erro, tenta navegar
                                                            if (tipo == 1) {
                                                                navController.navigate("ShowAluno?academia=0000000019&username=${cpfValidado}")
                                                            } else if (tipo == 2) {
                                                                navController.navigate("ShowTreinoAluno?academia=0000000019&username=${cpfValidado}")
                                                            }
                                                            isLoading = false
                                                        }

                                                        else -> {
                                                            // Estados de loading ou idle
                                                        }
                                                    }
                                                }
                                            }

                                            // Observa o estado dos exercícios (só para alunos)
                                            if (tipo == 2) {
                                                launch {
                                                    exercicioViewModel.exercicioState.collect { estadoExercicio ->
                                                        when (estadoExercicio) {
                                                            is AlunoExercicioViewModel.ExercicioState.Success -> {
                                                                Log.d("Login", "Exercícios baixados: ${estadoExercicio.message}")

                                                                // Navega para treino do aluno
                                                                navController.navigate("ShowTreinoAluno?academia=0000000019&username=${cpfValidado}")
                                                                isLoading = false
                                                            }

                                                            is AlunoExercicioViewModel.ExercicioState.Error -> {
                                                                Log.e("Login", "Erro ao baixar exercícios: ${estadoExercicio.message}")

                                                                // Mesmo com erro, permite navegação
                                                                navController.navigate("ShowTreinoAluno?academia=0000000019&username=${cpfValidado}")
                                                                isLoading = false
                                                            }

                                                            else -> {
                                                                // Estados de loading ou idle
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                        } else {
                                            message = "Usuário ou senha inválidos!"
                                            isError = true
                                            showMessage = true
                                            isLoading = false
                                        }
                                    } else {
                                        message = "CPF-MF inválido!"
                                        isError = true
                                        showMessage = true
                                        isLoading = false
                                    }
                                } catch (e: TimeoutCancellationException) {
                                    message = "Tempo limite excedido. Tente novamente."
                                    isError = true
                                    showMessage = true
                                    isLoading = false
                                } catch (e: Exception) {
                                    message = "Erro inesperado: ${e.message}"
                                    isError = true
                                    showMessage = true
                                    isLoading = false
                                    Log.e("Login", "Erro no login: ${e.message}", e)
                                }
                            }
                        },
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Entrar")
                        }
                    }
                }
            }
        }
    }

    // Preenche automaticamente para testes
    if (tipo == 1) {
        username = "52998224725"
        password = "BOLA"
    } else {
        username = "24873519004"
        password = "BOLA"
    }

    // Efeito para mostrar mensagens
    if (showMessage) {
        ShowMessageBox(
            title = if (isError) "Atenção" else "Informação",
            message = message,
            buttons = listOf("OK"),
            onResult = {
                showMessage = false
                // Só navega se for uma mensagem de sucesso (não erro)
                if (!isError) {
                    if (tipo == 1) {
                        navController.navigate("ShowAluno?academia=0000000019&username=52998224725")
                    } else if (tipo == 2) {
                        navController.navigate("ShowTreinoAluno?academia=0000000019&username=24873519004")
                    }
                }
            }
        )
    }
}

/**
 * Função para verificar se existe algum registro na tabela
 */
private fun verificarSeExisteRegistro(context: Context, username: String): Boolean {
    var dataBase: DatabaseSqlLite? = null
    var cursor: Cursor? = null

    return try {
        dataBase = DatabaseSqlLite(context, null)
        cursor = dataBase.readRecordsPerfil(username)
        cursor?.count ?: 0 > 0
    } catch (e: Exception) {
        false
    } finally {
        cursor?.close()
        dataBase?.close()
    }
}

/**
 * Função para obter o usuário do primeiro registro
 */
private fun obterPrimeiroUsuario(context: Context): String {
    return try {
        val dataBase = DatabaseSqlLite(context, null)
        val cursor: Cursor? = dataBase.readRecordsPerfil("")
        cursor?.use { c ->
            if (c.moveToFirst()) {
                c.getString(c.getColumnIndexOrThrow("username"))
            } else {
                ""
            }
        } ?: ""
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}

/**
 * Função para autenticar o usuário comparando com os dados do banco
 */
private fun autenticarUsuario(context: Context, username: String, password: String): Boolean {
    return try {
        val dataBase = DatabaseSqlLite(context, null)
        val cursor: Cursor? = dataBase.readRecordsPerfil(username)
        cursor?.use { c ->
            if (c.moveToFirst()) {
                val dbUsername = c.getString(c.getColumnIndexOrThrow("username"))
                val dbPassword = c.getString(c.getColumnIndexOrThrow("password"))
                username.trim().equals(dbUsername.trim(), ignoreCase = true) &&
                        password.trim() == dbPassword.trim()
            } else {
                false
            }
        } ?: false
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

@Composable
fun TipoUsuario(
    onTipoSelecionado: (Int) -> Unit,
    enabled: Boolean
) {
    var tipoSelecionado by remember { mutableStateOf(1) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = Modifier.alpha(if (enabled) 1f else 0.5f)
    ) {
        // Professor
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(
                enabled = enabled,
                onClick = {
                    tipoSelecionado = 1
                    onTipoSelecionado(1)
                }
            )
        ) {
            RadioButton(
                selected = tipoSelecionado == 1,
                onClick = {
                    tipoSelecionado = 1
                    onTipoSelecionado(1)
                },
                enabled = enabled
            )
            Text("Professor")
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Aluno
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(
                enabled = enabled,
                onClick = {
                    tipoSelecionado = 2
                    onTipoSelecionado(2)
                }
            )
        ) {
            RadioButton(
                selected = tipoSelecionado == 2,
                onClick = {
                    tipoSelecionado = 2
                    onTipoSelecionado(2)
                },
                enabled = enabled
            )
            Text("Aluno")
        }
    }
}