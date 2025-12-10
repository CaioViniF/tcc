package com.example.tcccaio.interfaces

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.tcccaio.Componente.BoxCaixaDeTexto
import com.example.tcccaio.Componente.CaixaDeTexto
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassAlunoExercicio
import com.example.tcccaio.dialogs.ShowMessageBox
import com.example.tcccaio.dialogs.getDiasDaSemanaLista
import com.example.tcccaio.ui.theme.ColorScaffoldBottomAppBar
import com.example.tcccaio.ui.theme.ColorScaffoldTopAppBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun MultiSelectDiasSemanaDialog(
    diasSelecionados: List<String>,
    onDiasChange: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val diasDaSemana = getDiasDaSemanaLista()
    var selecoesTemporarias by remember { mutableStateOf(diasSelecionados.toMutableList()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Selecionar Dias da Semana",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "Selecione os dias em que o exercício será realizado:",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                diasDaSemana.forEachIndexed { index, dia ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selecoesTemporarias = if (selecoesTemporarias.contains(dia)) {
                                    selecoesTemporarias.filter { it != dia }.toMutableList()
                                } else {
                                    (selecoesTemporarias + dia).toMutableList()
                                }
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selecoesTemporarias.contains(dia),
                            onCheckedChange = { isChecked ->
                                selecoesTemporarias = if (isChecked) {
                                    (selecoesTemporarias + dia).toMutableList()
                                } else {
                                    selecoesTemporarias.filter { it != dia }.toMutableList()
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${index + 1}. $dia",
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (selecoesTemporarias.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Selecionados: ${selecoesTemporarias.joinToString(", ")}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = { onDiasChange(selecoesTemporarias) },
                    enabled = selecoesTemporarias.isNotEmpty()
                ) {
                    Text("Confirmar")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormAlunoExercicio(
    thisContext: Context,
    navController: NavHostController,
    academia: String = "",
    username: String = "",
    exercicio: String = ""
) {
    var isLoading by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(exercicio.trim() != "") }
    var showDiasSemanaDialog by remember { mutableStateOf(false) }
    var showMessage by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }
    var isExit by remember { mutableStateOf(exercicio.trim() == "") }
    var message by remember { mutableStateOf("") }

    var codigoExercicio by remember { mutableStateOf(exercicio) }
    var descricao by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var serie by remember { mutableStateOf("") }
    var repeticao by remember { mutableStateOf("") }
    var duracao by remember { mutableStateOf(0.0) }

    var diasSemana by remember { mutableStateOf("") }
    var diasSemanaSelecionados by remember { mutableStateOf<List<String>>(emptyList()) }

    var obs: String? by remember { mutableStateOf("") }
    var cDthrInclusao by remember {
        mutableStateOf(
            LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        )
    }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val isFormValid = codigoExercicio.isNotBlank() && descricao.isNotBlank()

    if (showMessage) {
        ShowMessageBox(
            title = if (isError) "Atenção" else "Informação",
            message = message,
            buttons = listOf("OK"),
            onResult = {
                showMessage = false
                if (!isError) {
                    navController.popBackStack()
                }
            }
        )
    }

    if (showDiasSemanaDialog) {
        MultiSelectDiasSemanaDialog(
            diasSelecionados = diasSemanaSelecionados,
            onDiasChange = { novosDias ->
                diasSemanaSelecionados = novosDias
                diasSemana = converterDiasParaCodigo(novosDias)
                showDiasSemanaDialog = false
            },
            onDismiss = {
                showDiasSemanaDialog = false
            }
        )
    }

    if (isEditing && isExit == false) {
        LaunchedEffect(codigoExercicio) {
            var dataBase: DatabaseSqlLite? = null
            var cursor: android.database.Cursor? = null
            var cursorAlunoExercicio = cursor
            try {
                dataBase = DatabaseSqlLite(thisContext.applicationContext, null)
                cursor = dataBase.readRecordsExercicio(academia, codigoExercicio)
                cursorAlunoExercicio =
                    dataBase.readRecordsAlunoExercicio(academia, username, codigoExercicio)

                if (cursor != null && cursor.count == 1) {
                    cursor.moveToFirst()
                    codigoExercicio = cursor.getString(cursor.getColumnIndexOrThrow("codigo"))
                    descricao = cursor.getString(cursor.getColumnIndexOrThrow("descricao"))
                    tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"))

                    if (cursorAlunoExercicio != null && cursorAlunoExercicio.count == 1) {
                        cursorAlunoExercicio.moveToFirst()

                        serie =
                            cursorAlunoExercicio.getString(
                                cursorAlunoExercicio.getColumnIndexOrThrow("serie")
                            )
                        repeticao =
                            cursorAlunoExercicio.getString(
                                cursorAlunoExercicio.getColumnIndexOrThrow("repeticao")
                            )
                        duracao =
                            cursorAlunoExercicio.getDouble(
                                cursorAlunoExercicio.getColumnIndexOrThrow("duracao")
                            )
                        val diasSemanaFromDB =
                            cursorAlunoExercicio.getString(
                                cursorAlunoExercicio.getColumnIndexOrThrow("diastreino")
                            )
                        if (!diasSemanaFromDB.isNullOrBlank()) {
                            diasSemana = diasSemanaFromDB
                            diasSemanaSelecionados = converterCodigoParaDias(diasSemanaFromDB)
                        }
                    } else {
                        serie = cursor.getString(cursor.getColumnIndexOrThrow("serie"))
                        repeticao = cursor.getString(cursor.getColumnIndexOrThrow("repeticao"))
                        duracao = cursor.getDouble(cursor.getColumnIndexOrThrow("duracao"))
                        val diasSemanaFromDB = "0123456"
                        if (!diasSemanaFromDB.isNullOrBlank()) {
                            diasSemana = diasSemanaFromDB
                            diasSemanaSelecionados = converterCodigoParaDias(diasSemanaFromDB)
                        }
                    }
                }

            } catch (ex: Exception) {
                showMessage = true
                isError = true
                message = "Erro ao carregar dados do exercício: ${ex.message}"
            } finally {
                cursor?.close()
                dataBase?.close()
            }
        }
    }

    fun onExitCodigo(codigo: String) {
        if (isExit && codigo.trim() != "") {
            isExit = false
        }
        isEditing = true
    }

    fun openDiasSemanaDialog() {
        showDiasSemanaDialog = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorScaffoldTopAppBar),
                title = {
                    TopAppBarContent(
                        isEditing = isEditing,
                        navController = navController
                    )
                }
            )
        },
        bottomBar = {
            BottomBarContent(
                isFormValid = isFormValid,
                isLoading = isLoading,
                isEditing = isEditing,
                onSaveClick = {
                    focusManager.clearFocus()
                    isLoading = true

                    coroutineScope.launch {
                        try {
                            if (codigoExercicio.isBlank() || descricao.isBlank()) {
                                showMessage = true
                                isError = true
                                message =
                                    "Preencha todos os campos obrigatórios: Código, Descrição !!!"
                                isLoading = false
                                return@launch
                            }

                            val dataBase = DatabaseSqlLite(thisContext.applicationContext, null)

                            val dataClassAlunoExercicio = DataClassAlunoExercicio(
                                academia = academia,
                                username = username,
                                exercicio = codigoExercicio.trim(),
                                serie = serie.trim(),
                                repeticao = repeticao.trim(),
                                duracao = duracao.toString().replace(',', '.').toDoubleOrNull()
                                    ?.toString() ?: "0.0",
                                diastreino = diasSemana,
                                enabled = "1",
                                status = "1",
                                dthrinclusao = if (codigoExercicio.trim() == "") {
                                    LocalDateTime.now()
                                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                                } else {
                                    cDthrInclusao
                                },
                                dthralteracao = LocalDateTime.now()
                                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                            )

                            val resultado = withContext(Dispatchers.IO) {
                                dataBase.onInsertOrUpdateAlunoExercicio(dataClassAlunoExercicio)
                            }

                            when {
                                resultado > 0 -> {
                                    message = if (isEditing)
                                        "Exercício atualizado com sucesso! (ID: $resultado)"
                                    else
                                        "Exercício cadastrado com sucesso! (ID: $resultado)"
                                    showMessage = true
                                    isError = false
                                    navController.popBackStack()
                                }

                                resultado == -1L -> {
                                    showMessage = true
                                    isError = true
                                    message = "Erro ao salvar os dados no banco de dados."
                                }

                                else -> {
                                    showMessage = true
                                    isError = true
                                    message = "Erro inesperado ao salvar"
                                }
                            }

                        } catch (dbException: Exception) {
                            showMessage = true
                            isError = true
                            message =
                                "Erro no banco de dados: ${dbException.message ?: "Verifique os dados"}"
                        } catch (ioException: Exception) {
                            showMessage = true
                            isError = true
                            message =
                                "Erro de comunicação: ${ioException.message ?: "Tente novamente"}"
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .verticalScroll(scrollState)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 5.dp, end = 5.dp, bottom = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(
                            text = "Identificação do Exercício",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 5.dp, end = 10.dp, bottom = 5.dp)
                        )

                        CaixaDeTexto(
                            value = codigoExercicio,
                            onValueChange = {},
                            label = "Código *",
                            placeholder = "",
                            enabled = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 5.dp, end = 10.dp, bottom = 5.dp)
                        )

                        CaixaDeTexto(
                            value = descricao,
                            onValueChange = {},
                            label = "Nome do Exercício / Descrição*",
                            placeholder = "",
                            enabled = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 5.dp, end = 10.dp, bottom = 5.dp)
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 5.dp, end = 5.dp, bottom = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(5.dp)
                    ) {
                        CaixaDeTexto(
                            value = if (diasSemanaSelecionados.isNotEmpty()) {
                                "${diasSemanaSelecionados.joinToString(", ")}"
                            } else {
                                "Selecione os dias da semana"
                            },
                            onValueChange = {},
                            label = "Dias da Semana *",
                            placeholder = "Clique para selecionar",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    openDiasSemanaDialog()
                                },
                            enabled = true,
                            readOnly = true
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 5.dp, end = 5.dp, bottom = 5.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(
                            text = "Ficha técnicas do Exercício",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 5.dp, end = 5.dp, bottom = 5.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = tipo,
                                    onValueChange = {},
                                    label = "Tipo",
                                    placeholder = "",
                                    enabled = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 5.dp, bottom = 10.dp)
                                )
                            }

                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = serie,
                                    onValueChange = {},
                                    label = "Série",
                                    placeholder = "",
                                    enabled = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 5.dp, bottom = 10.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = repeticao,
                                    onValueChange = { repeticao = it },
                                    label = "Repetição",
                                    placeholder = "",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 5.dp, bottom = 5.dp)
                                )
                            }

                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = duracao.toString(),
                                    onValueChange = { newValue ->
                                        val filteredValue = newValue.filter { char ->
                                            char.isDigit() || char == '.' || char == ','
                                        }
                                        val normalizedValue = filteredValue.replace(',', '.')
                                        val dotCount = normalizedValue.count { it == '.' }
                                        if (dotCount <= 1) {
                                            duracao = try {
                                                if (normalizedValue.isNotEmpty()) {
                                                    normalizedValue.toDouble()
                                                } else {
                                                    0.00
                                                }
                                            } catch (e: NumberFormatException) {
                                                0.00
                                            }
                                        }
                                    },
                                    label = "Duração em Minutos",
                                    placeholder = "",
                                    keyboardType = KeyboardType.Number,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 5.dp, end = 10.dp, bottom = 10.dp)
                                )
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 5.dp, end = 5.dp, bottom = 5.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(5.dp)
                    ) {
                        Text(
                            text = "Observação (ões)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 5.dp, end = 5.dp, bottom = 5.dp)
                        )
                        BoxCaixaDeTexto(
                            value = obs,
                            onValueChange = { obs = it },
                            placeholder = "",
                            maxLines = 10,
                            modifier = Modifier
                                .heightIn(min = 150.dp)
                                .padding(10.dp),
                        )
                    }
                }

                if (!isFormValid) {
                    Text(
                        text = "* Campos obrigatórios",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

    }
}

@Composable
private fun TopAppBarContent(
    isEditing: Boolean,
    navController: NavHostController
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Voltar",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .size(24.dp)
                .clickable { navController.popBackStack() }
        )

        Text(
            text = if (isEditing) "Editar Exercício por Aluno" else "Cadastrar Exercício por Aluno",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )

        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "Menu",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .size(24.dp)
                .clickable { }
        )
    }
}

@Composable
private fun BottomBarContent(
    isFormValid: Boolean,
    isLoading: Boolean,
    isEditing: Boolean,
    onSaveClick: () -> Unit
) {
    BottomAppBar(
        containerColor = ColorScaffoldBottomAppBar,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onSaveClick,
                enabled = isFormValid && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Salvar",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isEditing) "Atualizar" else "Salvar Cadastro")
                }
            }
        }
    }
}

private fun converterCodigoParaDias(codigo: String): List<String> {
    if (codigo.isBlank()) return emptyList()
    val diasDaSemana = getDiasDaSemanaLista()
    return try {
        if (codigo.all { it.isDigit() }) {
            codigo.map { char ->
                val numero = char.toString().toInt()
                if (numero in 1..7) {
                    diasDaSemana[numero - 1]
                } else {
                    null
                }
            }.filterNotNull()
        } else if (codigo.contains(',')) {
            codigo.split(',').map { numeroStr ->
                val numero = numeroStr.trim().toInt()
                if (numero in 1..7) {
                    diasDaSemana[numero - 1]
                } else {
                    null
                }
            }.filterNotNull()
        } else {
            emptyList()
        }
    } catch (e: Exception) {
        emptyList()
    }
}

private fun converterDiasParaCodigo(dias: List<String>): String {
    if (dias.isEmpty()) return ""
    val diasDaSemana = getDiasDaSemanaLista()
    return dias.map { dia ->
        val index = diasDaSemana.indexOf(dia)
        if (index != -1) (index + 1).toString() else null
    }.filterNotNull().joinToString("")
}
