package com.example.tcccaio.interfaces

import android.content.Context
import android.database.Cursor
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.focus.onFocusChanged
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
import com.example.tcccaio.dataClass.DataClassAluno
import com.example.tcccaio.dialogs.MultiSelectDiasSemanaDialog
import com.example.tcccaio.dialogs.ShowMessageBox
import com.example.tcccaio.dialogs.converterCodigoParaDias
import com.example.tcccaio.dialogs.converterDiasParaCodigo
import com.example.tcccaio.ui.theme.ColorScaffoldBottomAppBar
import com.example.tcccaio.ui.theme.ColorScaffoldTopAppBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormAluno(
    thisContext: Context,
    navController: NavHostController,
    academia: String = "",
    username: String = "",
    isPermission: String = "0"
) {
    var isLoading by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf((username ?: "").trim() != "") }
    var showMessage by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }
    var isExit by remember { mutableStateOf((username ?: "").trim() == "") }
    var message by remember { mutableStateOf("") }
    var showDiasSemanaDialog by remember { mutableStateOf(false) }
    var isStatus by remember { mutableStateOf(false) }

    var usernameAluno by remember { mutableStateOf(username ?: "") }
    var nome by remember { mutableStateOf("") }
    var idade by remember { mutableStateOf(0) }
    var altura by remember { mutableStateOf(0.0) }
    var peso by remember { mutableStateOf(0.0) }
    var imc by remember { mutableStateOf(0.0) }
    var diasSemana by remember { mutableStateOf("") }
    var diasSemanaSelecionados by remember { mutableStateOf<List<String>>(emptyList()) }
    var proposito by remember { mutableStateOf("") }
    var obs: String? by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("1") }
    var enabled by remember { mutableStateOf("1") }
    var cDthrInclusao by remember {
        mutableStateOf(
            LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        )
    }

    imc = if (altura > 0) {
        BigDecimal(peso / (altura * altura))
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    } else {
        0.0
    }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val isFormValid = usernameAluno.isNotBlank() && nome.isNotBlank()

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

    LaunchedEffect(key1 = usernameAluno) {
        if (isEditing && usernameAluno.isNotBlank()) {
            var dataBase: DatabaseSqlLite? = null
            var cursor: Cursor? = null

            try {
                dataBase = DatabaseSqlLite(thisContext.applicationContext, null)
                cursor = withContext(Dispatchers.IO) {
                    dataBase.readRecordsAluno(academia, usernameAluno)
                }

                if (cursor != null && cursor.count > 0 && cursor.moveToFirst()) {
                    try {
                        usernameAluno = cursor.getString(cursor.getColumnIndexOrThrow("username"))
                        nome = cursor.getString(cursor.getColumnIndexOrThrow("nome"))
                        val idadeIndex = cursor.getColumnIndex("idade")
                        idade = if (idadeIndex != -1 && !cursor.isNull(idadeIndex))
                            cursor.getInt(idadeIndex) else 0
                        val alturaIndex = cursor.getColumnIndex("altura")
                        altura = if (alturaIndex != -1 && !cursor.isNull(alturaIndex))
                            cursor.getDouble(alturaIndex) else 0.0
                        val pesoIndex = cursor.getColumnIndex("peso")
                        peso = if (pesoIndex != -1 && !cursor.isNull(pesoIndex))
                            cursor.getDouble(pesoIndex) else 0.0
                        val diasSemanaFromDB = cursor.getString(cursor.getColumnIndex("diastreino"))
                        proposito = cursor.getString(cursor.getColumnIndex("proposito"))
                        obs = cursor.getString(cursor.getColumnIndex("obs"))
                        status = cursor.getString(cursor.getColumnIndex("status"))
                        try {
                            isStatus =
                                cursor.getString(cursor.getColumnIndexOrThrow("status")) == "1"
                        } catch (e: IllegalArgumentException) {
                            isStatus = false
                        }
                        enabled = cursor.getString(cursor.getColumnIndex("enabled"))
                        val dthrIndex = cursor.getColumnIndex("dthrinclusao")
                        if (dthrIndex != -1 && !cursor.isNull(dthrIndex)) {
                            cDthrInclusao = cursor.getString(dthrIndex)
                        }
                        if (!diasSemanaFromDB.isNullOrBlank()) {
                            diasSemana = diasSemanaFromDB
                            diasSemanaSelecionados = converterCodigoParaDias(diasSemanaFromDB)
                        }
                    } catch (e: IllegalArgumentException) {
                        showMessage = true
                        isError = true
                        message = "Erro na estrutura de dados"
                    }
                } else {
                    showMessage = true
                    isError = true
                    message = "Aluno não encontrado"
                }
            } catch (ex: Exception) {
                showMessage = true
                isError = true
                message = "Erro: ${ex.message}"
            } finally {
                cursor?.close()
                dataBase?.close()
            }
        }
    }

    fun onExitAluno(codigo: String) {
        if (isExit && codigo.trim() != "") {
            isExit = false
        }
        isEditing = true
    }

    if (showDiasSemanaDialog) {
        MultiSelectDiasSemanaDialog(
            diasSelecionados = diasSemanaSelecionados,
            onDiasChange = { novosDias: List<String> ->
                diasSemanaSelecionados = novosDias
                diasSemana = converterDiasParaCodigo(novosDias)
                showDiasSemanaDialog = false
            },
            onDismiss = {
                showDiasSemanaDialog = false
            }
        )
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
                isPermission = if (isPermission == "0") false else true,
                onSaveClick = {
                    focusManager.clearFocus()
                    if (isPermission == "1") {
                        if (usernameAluno.isBlank() || nome.isBlank()) {
                            showMessage = true
                            isError = true
                            message = "Preencha todos os campos obrigatórios: CPF-(MF) e Nome !!!"
                            return@BottomBarContent
                        }
                        isLoading = true
                        coroutineScope.launch {
                            try {
                                if (isPermission == "1") {
                                    val context = thisContext.applicationContext
                                        ?: throw IllegalStateException("Contexto nulo")
                                    val dataBase = DatabaseSqlLite(context, null)
                                    val dataClassAluno = DataClassAluno(
                                        academia = academia,
                                        username = usernameAluno.trim(),
                                        nome = nome.trim(),
                                        idade = idade,
                                        altura = altura,
                                        peso = peso,
                                        imc = imc,
                                        diastreino = converterDiasParaCodigo(diasSemanaSelecionados),
                                        proposito = proposito.trim(),
                                        obs = obs,
                                        status = if (isStatus) "1" else "0",
                                        enabled = enabled.ifBlank { "1" },
                                        dthrinclusao = if (username.isNullOrBlank()) {
                                            LocalDateTime.now()
                                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                                        } else {
                                            cDthrInclusao
                                        },
                                        dthralteracao = LocalDateTime.now()
                                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                                    )

                                    val resultado = withContext(Dispatchers.IO) {
                                        dataBase.onInsertOrUpdateAluno(dataClassAluno)
                                    }

                                    when {
                                        resultado > 0 -> {
                                            message = if (isEditing)
                                                "Aluno atualizado com sucesso!"
                                            else
                                                "Aluno cadastrado com sucesso!"
                                            showMessage = true
                                            isError = false
                                            navController.popBackStack()
                                        }
                                        resultado == 0L -> {
                                            showMessage = true
                                            isError = true
                                            message = "Nenhum registro foi afetado."
                                        }
                                        else -> {
                                            showMessage = true
                                            isError = true
                                            message = "Erro ao salvar os dados no banco de dados."
                                        }
                                    }
                                } else {
                                    navController.popBackStack()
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
                                    "Erro: ${ioException.localizedMessage ?: "Erro desconhecido"}"
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                }
            )
        }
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
                            text = "Identificação do Aluno",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 5.dp, end = 10.dp, bottom = 5.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = usernameAluno,
                                    onValueChange = { usernameAluno = it },
                                    label = "CPF-(MF)*",
                                    placeholder = "",
                                    enabled = isExit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(5.dp)
                                        .onFocusChanged { focusState ->
                                            if (!focusState.hasFocus) {
                                                onExitAluno(usernameAluno)
                                            }
                                        }
                                )
                            }
                            Column(Modifier.weight(0.7f)) {
                                CaixaDeTexto(
                                    value = "",
                                    onValueChange = { },
                                    statusCheckboxMode = isStatus,
                                    onStatusChange = { isStatus = it },
                                    label = "Status*",
                                    enabled = if (isPermission == "1") true else false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(107.dp)
                                        .padding(
                                            top = 10.dp,
                                            bottom = 5.dp
                                        )
                                )
                            }
                        }
                        CaixaDeTexto(
                            value = nome,
                            onValueChange = { nome = it },
                            label = "Nome do aluno*",
                            placeholder = "",
                            enabled = if (isPermission == "1") true else false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(5.dp)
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
                            text = "Dados Físicos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 5.dp, end = 5.dp, bottom = 5.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = if (idade > 0) idade.toString() else "",
                                    onValueChange = { texto ->
                                        idade = texto.toIntOrNull() ?: 0
                                    },
                                    label = "Idade",
                                    placeholder = "",
                                    enabled = if (isPermission == "1") true else false,
                                    keyboardType = KeyboardType.Number,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 5.dp, vertical = 5.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = if (altura > 0) String.format("%.2f", altura)
                                        .replace(',', '.') else "",
                                    onValueChange = { newValue ->
                                        val filteredValue = newValue.filter { char ->
                                            char.isDigit() || char == '.' || char == ','
                                        }
                                        val normalizedValue = filteredValue.replace(',', '.')
                                        val dotCount = normalizedValue.count { it == '.' }
                                        if (dotCount <= 1) {
                                            altura = try {
                                                if (normalizedValue.isNotEmpty()) {
                                                    normalizedValue.toDouble()
                                                } else {
                                                    0.0
                                                }
                                            } catch (e: NumberFormatException) {
                                                0.0
                                            }
                                        }
                                    },
                                    label = "Altura (mt)",
                                    placeholder = "",
                                    enabled = if (isPermission == "1") true else false,
                                    keyboardType = KeyboardType.Number,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 0.dp, vertical = 5.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = if (peso > 0) String.format("%.2f", peso)
                                        .replace(',', '.') else "",
                                    onValueChange = { newValue ->
                                        val filteredValue = newValue.filter { char ->
                                            char.isDigit() || char == '.' || char == ','
                                        }
                                        val normalizedValue = filteredValue.replace(',', '.')
                                        val dotCount = normalizedValue.count { it == '.' }
                                        if (dotCount <= 1) {
                                            peso = try {
                                                if (normalizedValue.isNotEmpty()) {
                                                    normalizedValue.toDouble()
                                                } else {
                                                    0.0
                                                }
                                            } catch (e: NumberFormatException) {
                                                0.0
                                            }
                                        }
                                    },
                                    label = "Peso (kg)",
                                    placeholder = "",
                                    enabled = if (isPermission == "1") true else false,
                                    keyboardType = KeyboardType.Number,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 5.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(Modifier.weight(0.8f)) {
                                CaixaDeTexto(
                                    value = imc.toString(),
                                    onValueChange = { },
                                    label = "IMC",
                                    placeholder = "",
                                    enabled = false,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 0.dp, vertical = 5.dp)
                                )
                            }
                            Column(Modifier.weight(1.2f)) {
                                CaixaDeTexto(
                                    value = proposito,
                                    onValueChange = { proposito = it },
                                    label = "Objetivo/Propósito",
                                    placeholder = "",
                                    enabled = if (isPermission == "1") true else false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(5.dp)
                                )
                            }
                        }
                        CaixaDeTexto(
                            value = if (diasSemanaSelecionados.isNotEmpty()) {
                                "${diasSemanaSelecionados.joinToString(", ")}"
                            } else {
                                "Selecione os dias da semana"
                            },
                            onValueChange = { },
                            label = "Dias da Semana *",
                            placeholder = "Clique para selecionar",
                            enabled = if (isPermission == "1") true else false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    openDiasSemanaDialog()
                                },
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
                            text = "Observações",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(5.dp)
                        )
                        BoxCaixaDeTexto(
                            value = obs,
                            onValueChange = { obs = it },
                            placeholder = "",
                            enabled = if (isPermission == "1") true else false,
                            maxLines = 10,
                            modifier = Modifier
                                .heightIn(min = 150.dp)
                                .padding(10.dp)
                        )
                    }
                }
            }
            if (!isFormValid) {
                Text(
                    text = "* Campos obrigatórios",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 60.dp),
                    textAlign = TextAlign.Center
                )
            }
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            strokeWidth = 4.dp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Salvando dados...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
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
                .size(32.dp)
                .clickable {
                    navController.popBackStack()
                }
                .padding(4.dp)
        )
        Text(
            text = if (isEditing) "Editar Aluno" else "Cadastrar Aluno",
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "Menu",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .size(32.dp)
                .clickable { }
                .padding(4.dp)
        )
    }
}

@Composable
private fun BottomBarContent(
    isFormValid: Boolean,
    isLoading: Boolean,
    isEditing: Boolean,
    isPermission: Boolean,
    onSaveClick: () -> Unit
) {
    BottomAppBar(
        containerColor = ColorScaffoldBottomAppBar,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
                    .height(50.dp),
                shape = MaterialTheme.shapes.large
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    if (isPermission) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Salvar",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isEditing) "Atualizar Aluno" else "Salvar Aluno",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Retornar",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Retornar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
