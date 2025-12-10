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
import com.example.tcccaio.dataClass.DataClassExercicio
import com.example.tcccaio.dialogs.ShowMessageBox
import com.example.tcccaio.ui.theme.ColorScaffoldBottomAppBar
import com.example.tcccaio.ui.theme.ColorScaffoldTopAppBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormExercicio(
    thisContext: Context,
    navController: NavHostController,
    academia: String = "",
    codigo: String = "",
    isPermission: String = "0"
) {
    var isLoading by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(codigo.trim() != "") }
    var showMessage by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }
    var isExit by remember { mutableStateOf(codigo.trim() == "") }
    var message by remember { mutableStateOf("") }

    var codigoExercicio by remember { mutableStateOf(codigo) }
    var descricao by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var serie by remember { mutableStateOf("") }
    var repeticao by remember { mutableStateOf("") }
    var duracao by remember { mutableStateOf(0.0) }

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

    if (isEditing && isExit == false) {
        LaunchedEffect(codigoExercicio) {
            var dataBase: DatabaseSqlLite? = null
            var cursor: android.database.Cursor? = null
            try {
                dataBase = DatabaseSqlLite(thisContext.applicationContext, null)
                cursor = dataBase.readRecordsExercicio(academia, codigoExercicio)

                if (cursor != null && cursor.count == 1) {
                    cursor.moveToFirst()
                    codigoExercicio = cursor.getString(cursor.getColumnIndexOrThrow("codigo"))
                    descricao = cursor.getString(cursor.getColumnIndexOrThrow("descricao"))
                    tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"))
                    serie = cursor.getString(cursor.getColumnIndexOrThrow("serie"))
                    repeticao = cursor.getString(cursor.getColumnIndexOrThrow("repeticao"))
                    duracao = cursor.getDouble(cursor.getColumnIndexOrThrow("duracao"))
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
                    isLoading = true

                    coroutineScope.launch {
                        try {
                            if (isPermission == "1") {
                                if (codigoExercicio.isBlank() || descricao.isBlank()) {
                                    showMessage = true
                                    isError = true
                                    message = "Preencha todos os campos obrigatórios: Código, Descrição !!!"
                                    isLoading = false
                                    return@launch
                                }
                                val dataBase = DatabaseSqlLite(thisContext.applicationContext, null)

                                val dataClassExercicio = DataClassExercicio(
                                    academia = academia,
                                    codigo = codigoExercicio.trim(),
                                    descricao = descricao.trim(),
                                    tipo = tipo.trim(),
                                    serie = serie.trim(),
                                    repeticao = repeticao.trim(),
                                    duracao = duracao.toString().replace(',', '.').toDoubleOrNull()
                                        ?.toString() ?: "0.0",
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
                                    dataBase.onInsertOrUpdateExercicio(dataClassExercicio)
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
                                        isError = false
                                        message = "Erro ao salvar os dados no banco de dados."
                                    }

                                    else -> {
                                        showMessage = true
                                        isError = false
                                        message = "Resultado: Error inesperado"
                                    }
                                }
                            } else {
                                navController.popBackStack()
                            }
                        } catch (dbException: Exception) {
                            showMessage = true
                            isError = false
                            message = "Erro no banco de dados: ${dbException.message ?: "Verifique os dados"}"
                        } catch (ioException: Exception) {
                            showMessage = true
                            isError = false
                            message = "Erro de comunicação: ${ioException.message ?: "Tente novamente"}"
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
                            onValueChange = { codigoExercicio = it },
                            label = "Código *",
                            placeholder = "",
                            enabled = isExit == true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 5.dp, end = 10.dp, bottom = 5.dp)
                                .onFocusChanged { focusState ->
                                    if (!focusState.hasFocus) {
                                        onExitCodigo(codigoExercicio)
                                    }
                                }
                        )

                        CaixaDeTexto(
                            value = descricao,
                            onValueChange = { descricao = it },
                            label = "Nome do Exercício / Descrição*",
                            placeholder = "",
                            enabled = if (isPermission == "1") true else false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 5.dp, end = 10.dp, bottom = 5.dp)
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
                                    onValueChange = { tipo = it },
                                    label = "Tipo",
                                    placeholder = "",
                                    enabled = if (isPermission == "1") true else false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 5.dp, bottom = 10.dp)
                                )
                            }

                            Column(Modifier.weight(1f)) {
                                CaixaDeTexto(
                                    value = serie,
                                    onValueChange = { tipo = it },
                                    label = "Série",
                                    placeholder = "",
                                    enabled = if (isPermission == "1") true else false,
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
                                    label = "Repedição",
                                    placeholder = "",
                                    enabled = if (isPermission == "1") true else false,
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
                                    enabled = if (isPermission == "1") true else false,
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
                            text = "Observação ( ões )",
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
                            enabled = if (isPermission == "1") true else false,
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
            text = if (isEditing) "Editar Exercício" else "Cadastrar Exercício",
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
    isPermission: Boolean,
    onSaveClick: () -> Unit
) {
    BottomAppBar(
        containerColor = ColorScaffoldBottomAppBar,
        contentColor = ColorScaffoldBottomAppBar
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
