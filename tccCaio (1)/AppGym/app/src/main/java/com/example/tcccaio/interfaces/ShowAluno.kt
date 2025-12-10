package com.example.tcccaio.Interfaces

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassAluno
import com.example.tcccaio.dialogs.ShowMessageBox
import com.example.tcccaio.dialogs.getDigitoSemanaToDescricao
import com.example.tcccaio.ui.theme.ColorScaffoldBottomAppBar
import com.example.tcccaio.ui.theme.ColorScaffoldContent
import com.example.tcccaio.ui.theme.ColorScaffoldSelect
import com.example.tcccaio.ui.theme.ColorScaffoldTopAppBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private object AlunoConstants {
    const val DOUBLE_CLICK_DELAY = 300L
    const val NEW_ITEM_ID = ""
    val PROGRESS_INDICATOR_SIZE = 64.dp
    val PROGRESS_STROKE_WIDTH = 8.dp
    val CARD_ELEVATION = 4.dp
    val CARD_CORNER_RADIUS = 12.dp
}

object AlunoRoutes {
    const val FORM_ALUNO_EXERCICIO = "FormAlunoExercicio"
    const val FORM_ALUNO = "FormAluno"
    const val FORM_TREINO = "FormTreino"
}

sealed class AlunoUiState {
    object Loading : AlunoUiState()
    data class Success(val alunos: List<DataClassAluno>) : AlunoUiState()
    data class Error(val message: String) : AlunoUiState()
}

class LocalFocusManager {
    var focusedItemUsername: String? by mutableStateOf(null)

    fun setFocusedItem(username: String?) {
        focusedItemUsername = username
    }

    fun clearFocus() {
        focusedItemUsername = null
    }

    fun isFocused(username: String?): Boolean {
        return focusedItemUsername == username
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowAluno(
    thisContext: Context,
    navController: NavController,
    academia: String = "",
    username: String = "",
) {
    var uiState by remember { mutableStateOf<AlunoUiState>(AlunoUiState.Loading) }
    val focusManager = remember { LocalFocusManager() }
    var alunoSelecionado by remember { mutableStateOf<String?>(null) }

    fun carregarDados() {
        CoroutineScope(Dispatchers.IO).launch {
            loadInitialData(thisContext) { newState ->
                uiState = newState
            }
        }
    }

    fun selecionarAluno(username: String?) {
        alunoSelecionado = username
    }

    LaunchedEffect(Unit) {
        loadInitialData(thisContext) { newState ->
            uiState = newState
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorScaffoldTopAppBar),
                title = {
                    TopAppBarContent(
                        navController = navController
                    )
                }
            )
        },
        bottomBar = {
            AlunoBottomBar(uiState = uiState)
        },
        floatingActionButton = {
            AddFAB(
                onAddClick = {
                    navController.navigate(
                        "${AlunoRoutes.FORM_ALUNO}" +
                                "?academia=${academia}" +
                                "&username=${AlunoConstants.NEW_ITEM_ID}" +
                                "isPermission=1"
                    )
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .clickable {
                    focusManager.clearFocus()
                    selecionarAluno(null)
                }
        ) {
            AlunoContent(
                thisContext = thisContext,
                uiState = uiState,
                navController = navController,
                focusManager = focusManager,
                alunoSelecionado = alunoSelecionado,
                onSelecionarAluno = { username -> selecionarAluno(username) },
                onRetry = { carregarDados() },
                onAlunoDeleted = { carregarDados() }
            )
        }
    }
}

@Composable
private fun TopAppBarContent(
    navController: NavController
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Voltar",
            tint = Color.White,
            modifier = Modifier
                .size(24.dp)
                .clickable {
                    navController.popBackStack()
                }
        )
        Text(
            text = "App - Lista de Alunos",
            fontSize = 18.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )

        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "Menu",
            tint = Color.White,
            modifier = Modifier
                .size(24.dp)
                .clickable { }
        )
    }
}

@Composable
private fun AlunoBottomBar(uiState: AlunoUiState) {
    val itemCount = when (uiState) {
        is AlunoUiState.Success -> uiState.alunos.size
        else -> 0
    }
    val text = when (uiState) {
        is AlunoUiState.Loading -> "Carregando..."
        is AlunoUiState.Error -> "Erro ao carregar"
        is AlunoUiState.Success -> "$itemCount aluno${if (itemCount != 1) "s" else ""}"
    }

    BottomAppBar(
        modifier = Modifier.height(if (uiState is AlunoUiState.Success && itemCount > 0) 72.dp else 56.dp),
        containerColor = ColorScaffoldBottomAppBar,
        contentColor = ColorScaffoldContent,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                textAlign = TextAlign.Center,
                color = Color.White,
                fontSize = 14.sp
            )

            if (uiState is AlunoUiState.Success && itemCount > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Duplo click no Aluno para incluir Treino",
                    textAlign = TextAlign.Center,
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
private fun AddFAB(
    onAddClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, bottom = 16.dp, end = 16.dp)
    ) {
        FloatingActionButton(
            onClick = onAddClick,
            containerColor = Color.Blue,
            contentColor = Color.White,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Adicionar novo aluno"
            )
        }
    }
}

@Composable
private fun AlunoContent(
    thisContext: Context,
    uiState: AlunoUiState,
    navController: NavController,
    focusManager: LocalFocusManager,
    alunoSelecionado: String?,
    onSelecionarAluno: (String?) -> Unit,
    onRetry: () -> Unit,
    onAlunoDeleted: () -> Unit
) {
    when (uiState) {
        is AlunoUiState.Loading -> LoadingIndicator()
        is AlunoUiState.Success -> {
            if (uiState.alunos.isEmpty()) {
                EmptyState()
            } else {
                AlunoList(
                    thisContext = thisContext,
                    dataClassAluno = uiState.alunos,
                    navController = navController,
                    focusManager = focusManager,
                    alunoSelecionado = alunoSelecionado,
                    onSelecionarAluno = onSelecionarAluno,
                    onAlunoDeleted = onAlunoDeleted
                )
            }
        }

        is AlunoUiState.Error -> {
            ErrorState(
                message = uiState.message,
                onRetry = onRetry
            )
        }
    }
}

private suspend fun loadInitialData(
    context: Context,
    onStateUpdate: (AlunoUiState) -> Unit
) {
    try {
        onStateUpdate(AlunoUiState.Loading)

        val alunos = withContext(Dispatchers.IO) {
            loadAlunoFromDatabase(context)
        }
        onStateUpdate(AlunoUiState.Success(alunos))
    } catch (ex: Exception) {
        onStateUpdate(AlunoUiState.Error("Falha ao carregar dados: ${ex.message}"))
    }
}

private fun loadAlunoFromDatabase(context: Context): List<DataClassAluno> {
    val dataBase = DatabaseSqlLite(context, null)
    val cursor = dataBase.readRecordsAluno("", "")
    val listDataClassAluno = mutableListOf<DataClassAluno>()

    try {
        if (cursor != null && cursor.moveToFirst()) {
            val academiaIndex = cursor.getColumnIndexOrThrow("academia")
            val usernameIndex = cursor.getColumnIndexOrThrow("username")
            val nomeIndex = cursor.getColumnIndexOrThrow("nome")
            val idadeIndex = cursor.getColumnIndexOrThrow("idade")
            val alturaIndex = cursor.getColumnIndexOrThrow("altura")
            val pesoIndex = cursor.getColumnIndexOrThrow("peso")
            val propositoIndex = cursor.getColumnIndexOrThrow("proposito")
            val diasTreinoIndex = cursor.getColumnIndexOrThrow("diastreino")
            val obsIndex = cursor.getColumnIndexOrThrow("obs")
            val statusIndex = cursor.getColumnIndexOrThrow("status")
            val enabledIndex = cursor.getColumnIndexOrThrow("enabled")

            while (!cursor.isAfterLast) {
                listDataClassAluno.add(
                    DataClassAluno(
                        academia = cursor.getString(academiaIndex),
                        username = cursor.getString(usernameIndex),
                        nome = cursor.getString(nomeIndex),
                        idade = cursor.getInt(idadeIndex) ?: 0,
                        altura = cursor.getDouble(alturaIndex) ?: 0.0,
                        peso = cursor.getDouble(pesoIndex) ?: 0.0,
                        proposito = cursor.getString(propositoIndex) ?: "",
                        diastreino = getDigitoSemanaToDescricao(
                            cursor.getString(diasTreinoIndex) ?: "", false
                        ),
                        obs = cursor.getString(obsIndex) ?: "",
                        status = cursor.getString(statusIndex) ?: "0",
                        enabled = cursor.getString(enabledIndex) ?: "0",
                    )
                )
                cursor.moveToNext()
            }
        }
    } finally {
        cursor?.close()
        dataBase.close()
    }
    return listDataClassAluno
}

@Composable
private fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(AlunoConstants.PROGRESS_INDICATOR_SIZE),
                strokeWidth = AlunoConstants.PROGRESS_STROKE_WIDTH,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Carregando alunos...",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Nenhum aluno cadastrado",
                fontSize = 18.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Clique no botão + para adicionar um novo aluno",
                fontSize = 14.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, start = 32.dp, end = 32.dp)
            )
        }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Erro ao carregar dados",
                fontSize = 18.sp,
                color = Color.Red,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(
                    top = 8.dp,
                    start = 32.dp,
                    end = 32.dp
                )
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue
                )
            ) {
                Text("Tentar Novamente")
            }
        }
    }
}

@Composable
private fun AlunoList(
    thisContext: Context,
    dataClassAluno: List<DataClassAluno>,
    navController: NavController,
    focusManager: LocalFocusManager,
    alunoSelecionado: String?,
    onSelecionarAluno: (String?) -> Unit,
    onAlunoDeleted: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(
            items = dataClassAluno,
            key = { aluno -> aluno.username ?: "" }
        ) { aluno ->
            AlunoItem(
                thisContext = thisContext,
                dataClassAluno = aluno,
                navController = navController,
                focusManager = focusManager,
                isSelected = aluno.username == alunoSelecionado,
                onSelect = { onSelecionarAluno(aluno.username) },
                onDeleteSuccess = {
                    onAlunoDeleted()
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlunoItem(
    thisContext: Context,
    dataClassAluno: DataClassAluno,
    navController: NavController,
    focusManager: LocalFocusManager,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDeleteSuccess: (() -> Unit)? = null
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val database = DatabaseSqlLite(thisContext.applicationContext, null)
    val isFocused = focusManager.isFocused(dataClassAluno.username)

    fun executeDelete() {
        isLoading = true
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val academia = dataClassAluno.academia?.toString()
                val username = dataClassAluno.username?.toString()
                val resultado = onDeleteAluno(academia, username)
                withContext(Dispatchers.Main) {
                    isLoading = false
                    showDeleteDialog = false
                    if (resultado) {
                        onDeleteSuccess?.invoke()
                    } else {
                        showErrorDialog = true
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    isLoading = false
                    showDeleteDialog = false
                    showErrorDialog = true
                }
            }
        }
    }

    fun handleDoubleClick() {
        val username = dataClassAluno.username ?: return

        try {
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.set("selectedAlunoUsername", username)

            if (dataClassAluno.username.isNotEmpty() && dataClassAluno.academia.isNotEmpty()) {
                navController.navigate(
                    "${AlunoRoutes.FORM_TREINO}" +
                            "?academia=${dataClassAluno.academia}" +
                            "&username=${dataClassAluno.username}"
                )
            }
        } catch (e: Exception) {
        }
    }

    if (showDeleteDialog) {
        ShowMessageBox(
            title = "Excluir Aluno",
            message = "Tem certeza que deseja excluir o aluno?\n\n" +
                    "• Nome: ${dataClassAluno.nome ?: "Sem nome"}\n" +
                    "${if (isLoading) "⏳ Excluindo...\n\n" else ""}" +
                    "⚠️ Esta ação não pode ser desfeita.",
            buttons = if (isLoading) listOf("Aguarde...") else listOf("Cancelar", "Excluir"),
            onResult = { buttonIndex ->
                if (!isLoading && buttonIndex == 1) {
                    executeDelete()
                }
            },
            onDismiss = {
                if (!isLoading) showDeleteDialog = false
            },
            showDialog = true
        )
    }

    if (showErrorDialog) {
        ShowMessageBox(
            title = "Erro na Exclusão",
            message = "❌ Não foi possível excluir o aluno \"${dataClassAluno.nome ?: "Sem nome"}\".",
            buttons = listOf("OK"),
            onResult = { showErrorDialog = false },
            showDialog = true
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = if (isFocused) ColorScaffoldSelect else Color.Transparent,
                shape = RoundedCornerShape(AlunoConstants.CARD_CORNER_RADIUS)
            )
            .combinedClickable(
                enabled = !isLoading,
                onClick = {
                    focusManager.setFocusedItem(dataClassAluno.username)
                    onSelect()
                },
                onDoubleClick = {
                    handleDoubleClick()
                }
            ),
        shape = RoundedCornerShape(AlunoConstants.CARD_CORNER_RADIUS),
        elevation = CardDefaults.cardElevation(defaultElevation = AlunoConstants.CARD_ELEVATION),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else if (isLoading) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(25.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(end = 8.dp),
                                strokeWidth = 2.dp
                            )
                        }
                        Text(
                            text = dataClassAluno.nome ?: "Sem nome",
                            maxLines = 1,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLoading) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CPF-MF : ${dataClassAluno.username ?: "Não informado"}",
                        maxLines = 1,
                        fontSize = 12.sp,
                        color = if (isLoading) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            navController.navigate(
                                "${AlunoRoutes.FORM_ALUNO}" +
                                        "?academia=${dataClassAluno.academia}" +
                                        "&username=${dataClassAluno.username}" +
                                        "&isPermission=1"
                            )
                        },
                        modifier = Modifier.size(30.dp),
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar o aluno",
                            tint = Color.Blue,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    IconButton(
                        onClick = {
                            showDeleteDialog = true
                        },
                        modifier = Modifier.size(30.dp),
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Excluir aluno",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
            AlunoDetails(dataClassAluno = dataClassAluno)
        }
    }
}

@Composable
private fun AlunoDetails(dataClassAluno: DataClassAluno) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Idade (Anos)",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium

            )
            Text(
                text = dataClassAluno.idade?.toString() ?: "Não informado",
                fontSize = 16.sp,
                maxLines = 1,
                textAlign = TextAlign.Right
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = "Altura (mt)",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = String.format("%.2f", dataClassAluno.altura ?: 0.0),
                fontSize = 16.sp,
                maxLines = 1,
                textAlign = TextAlign.Right
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = "Peso (kg)",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium

            )
            Text(
                text = String.format("%.1f", dataClassAluno.peso ?: 0.0),
                fontSize = 16.sp,
                maxLines = 1,
                textAlign = TextAlign.Right
            )
        }
        Column(Modifier.weight(0.4f)) {
            Text(
                text = "Status",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            val corStatus = if (dataClassAluno.status ?: "" == "1") Color.Green else Color.Red
            Canvas(modifier = Modifier.size(100.dp)) {
                drawCircle(
                    color = corStatus,
                    radius = size.minDimension / 2
                )
            }
        }

    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Propósito",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassAluno.proposito ?: "Não informado",
                fontSize = 12.sp,
                maxLines = 1
            )
        }
        Column(Modifier.weight(1.4f)) {
            Text(
                text = "Dias de Treino",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassAluno.diastreino ?: "Não informado",
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}

private fun onDeleteAluno(academia: String?, username: String?): Boolean {
    return true
}

