package com.example.tcccaio.Interfaces

import android.content.Context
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.tcccaio.Interfaces.ExercicioConstants.NEW_ITEM_ID
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassExercicio
import com.example.tcccaio.dataClass.SelecaoExercicioViewModel
import com.example.tcccaio.dialogs.ShowMessageBox
import com.example.tcccaio.ui.theme.ColorScaffoldBottomAppBar
import com.example.tcccaio.ui.theme.ColorScaffoldContent
import com.example.tcccaio.ui.theme.ColorScaffoldSelect
import com.example.tcccaio.ui.theme.ColorScaffoldTopAppBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private object ExercicioConstants {
    const val DOUBLE_CLICK_DELAY = 300L
    const val NEW_ITEM_ID = ""
    val PROGRESS_INDICATOR_SIZE = 64.dp
    val PROGRESS_STROKE_WIDTH = 8.dp
    val CARD_ELEVATION = 4.dp
    val CARD_CORNER_RADIUS = 12.dp
}

object ExercicioRoutes {
    const val FORM_EXERCICIO = "FormExercicio"
    const val FORM_ALUNOEXERCICIO = "FormAlunoExercicio"
}

sealed class ExercicioUiState {
    object Loading : ExercicioUiState()
    data class Success(val exercicio: List<DataClassExercicio>) : ExercicioUiState()
    data class Error(val message: String) : ExercicioUiState()
}

class FocusManager {
    var focusedItemCodigo: String? by mutableStateOf(null)

    fun setFocusedItem(codigo: String?) {
        focusedItemCodigo = codigo
    }

    fun clearFocus() {
        focusedItemCodigo = null
    }
}

fun onDeleteExercicio(academia: String?, codigo: String?): Boolean {
    return try {
        true
    } catch (e: Exception) {
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowExercicio(
    thisContext: Context,
    navController: NavController,
    selecaoViewModel: SelecaoExercicioViewModel,
    academia: String = "",
    username: String = ""
) {
    var uiState by remember { mutableStateOf<ExercicioUiState>(ExercicioUiState.Loading) }
    val focusManager = remember { FocusManager() }
    var exercicioSelecionado by remember { mutableStateOf<String?>(null) }

    fun carregarDados() {
        CoroutineScope(Dispatchers.IO).launch {
            loadInitialData(thisContext) { newState ->
                uiState = newState
            }
        }
    }

    fun selecionarExercicio(codigo: String?) {
        exercicioSelecionado = codigo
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
                        navController = navController as NavHostController
                    )
                }
            )
        },
        bottomBar = {
            ExercicioBottomBar(uiState = uiState)
        },
        floatingActionButton = {
            AddFAB(
                onAddClick = {
                    navController.navigate(
                        "${ExercicioRoutes.FORM_EXERCICIO}" +
                                "?academia=$academia" +
                                "&codigo=$NEW_ITEM_ID" +
                                "&isPermission=1"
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
                    selecionarExercicio(null)
                }
        ) {
            ExercicioContent(
                thisContext = thisContext,
                uiState = uiState,
                navController = navController,
                username = username,
                academia = academia,
                selecaoViewModel = selecaoViewModel,
                focusManager = focusManager,
                exercicioSelecionado = exercicioSelecionado,
                onSelecionarExercicio = { codigo -> selecionarExercicio(codigo) },
                onRetry = { carregarDados() },
                onExercicioDeleted = { carregarDados() }
            )
        }
    }
}

@Composable
private fun TopAppBarContent(
    navController: NavHostController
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
            text = "App - Lista de Exercícios",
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
private fun ExercicioBottomBar(uiState: ExercicioUiState) {
    val itemCount = when (uiState) {
        is ExercicioUiState.Success -> uiState.exercicio.size
        else -> 0
    }
    val text = when (uiState) {
        is ExercicioUiState.Loading -> "Carregando..."
        is ExercicioUiState.Error -> "Erro ao carregar"
        is ExercicioUiState.Success -> "$itemCount exercicio${if (itemCount != 1) "s" else ""}"
    }

    BottomAppBar(
        modifier = Modifier.height(56.dp),
        containerColor = ColorScaffoldBottomAppBar,
        contentColor = ColorScaffoldContent,
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            textAlign = TextAlign.Center,
            color = Color.White,
            fontSize = 14.sp
        )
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
                contentDescription = "Adicionar novo exercício"
            )
        }
    }
}

@Composable
private fun ExercicioContent(
    thisContext: Context,
    uiState: ExercicioUiState,
    navController: NavController,
    username: String?,
    academia: String?,
    selecaoViewModel: SelecaoExercicioViewModel,
    focusManager: FocusManager,
    exercicioSelecionado: String?,
    onSelecionarExercicio: (String?) -> Unit,
    onRetry: () -> Unit,
    onExercicioDeleted: () -> Unit
) {
    when (uiState) {
        is ExercicioUiState.Loading -> LoadingIndicator()
        is ExercicioUiState.Success -> {
            if (uiState.exercicio.isEmpty()) {
                EmptyState()
            } else {
                ExercicioList(
                    thisContext = thisContext,
                    dataClassExercicio = uiState.exercicio,
                    navController = navController,
                    username = username,
                    academia = academia,
                    selecaoViewModel = selecaoViewModel,
                    focusManager = focusManager,
                    exercicioSelecionado = exercicioSelecionado,
                    onSelecionarExercicio = onSelecionarExercicio,
                    onExercicioDeleted = onExercicioDeleted
                )
            }
        }

        is ExercicioUiState.Error -> {
            ErrorState(
                message = uiState.message,
                onRetry = onRetry
            )
        }
    }
}

private suspend fun loadInitialData(
    context: Context,
    onStateUpdate: (ExercicioUiState) -> Unit
) {
    try {
        onStateUpdate(ExercicioUiState.Loading)

        val exercicios = withContext(Dispatchers.IO) {
            loadExercicioFromDatabase(context)
        }
        onStateUpdate(ExercicioUiState.Success(exercicios))
    } catch (ex: Exception) {
        onStateUpdate(ExercicioUiState.Error("Falha ao carregar dados: ${ex.message}"))
    }
}

private fun loadExercicioFromDatabase(context: Context): List<DataClassExercicio> {
    val dataBase = DatabaseSqlLite(context, null)
    val cursor = dataBase.readRecordsExercicio("", "")
    val listDataClassExercicio = mutableListOf<DataClassExercicio>()

    try {
        if (cursor != null && cursor.moveToFirst()) {
            val academiaIndex = cursor.getColumnIndexOrThrow("academia")
            val codigoIndex = cursor.getColumnIndexOrThrow("codigo")
            val descricaoIndex = cursor.getColumnIndexOrThrow("descricao")
            val tipoIndex = cursor.getColumnIndexOrThrow("tipo")
            val serieIndex = cursor.getColumnIndexOrThrow("serie")
            val repeticaoIndex = cursor.getColumnIndexOrThrow("repeticao")
            val duracaoIndex = cursor.getColumnIndexOrThrow("duracao")
            val statusIndex = cursor.getColumnIndexOrThrow("status")
            val enabledIndex = cursor.getColumnIndexOrThrow("enabled")
            val obsIndex = cursor.getColumnIndexOrThrow("obs")

            while (!cursor.isAfterLast) {
                listDataClassExercicio.add(
                    DataClassExercicio(
                        academia = cursor.getString(academiaIndex) ?: "",
                        codigo = cursor.getString(codigoIndex) ?: "",
                        descricao = cursor.getString(descricaoIndex) ?: "",
                        tipo = cursor.getString(tipoIndex) ?: "",
                        serie = cursor.getString(serieIndex) ?: "",
                        repeticao = cursor.getString(repeticaoIndex) ?: "",
                        duracao = cursor.getString(duracaoIndex) ?: "",
                        obs = cursor.getString(obsIndex) ?: "",
                        status = cursor.getString(statusIndex) ?: "",
                        enabled = cursor.getString(enabledIndex) ?: "",
                    )
                )
                cursor.moveToNext()
            }
        }
    } finally {
        cursor?.close()
        dataBase?.close()
    }
    return listDataClassExercicio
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
                modifier = Modifier.size(ExercicioConstants.PROGRESS_INDICATOR_SIZE),
                strokeWidth = ExercicioConstants.PROGRESS_STROKE_WIDTH,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Carregando exercícios...",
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
                text = "Nenhum exercício cadastrado",
                fontSize = 18.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Clique no botão + para adicionar um novo exercício",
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
private fun ExercicioList(
    thisContext: Context,
    dataClassExercicio: List<DataClassExercicio>,
    navController: NavController,
    selecaoViewModel: SelecaoExercicioViewModel,
    username: String?,
    academia: String?,
    focusManager: FocusManager,
    exercicioSelecionado: String?,
    onSelecionarExercicio: (String?) -> Unit,
    onExercicioDeleted: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(
            items = dataClassExercicio,
            key = { index, _ -> index }
        ) { index, exercicio ->
            ExercicioItem(
                thisContext = thisContext,
                dataClassExercicio = exercicio,
                username = username,
                academia = academia,
                navController = navController,
                focusManager = focusManager,
                isSelected = exercicio.codigo == exercicioSelecionado,
                onSelect = { onSelecionarExercicio(exercicio.codigo) },
                onDeleteSuccess = {
                    onExercicioDeleted()
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExercicioItem(
    thisContext: Context,
    dataClassExercicio: DataClassExercicio,
    username: String?,
    academia: String?,
    navController: NavController,
    focusManager: FocusManager,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDeleteSuccess: (() -> Unit)? = null
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val database = DatabaseSqlLite(thisContext.applicationContext, null)
    val isFocused = remember(dataClassExercicio.codigo, focusManager.focusedItemCodigo) {
        dataClassExercicio.codigo == focusManager.focusedItemCodigo
    }

    fun executeDelete() {
        isLoading = true
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val academia = dataClassExercicio.academia?.toString()
                val codigo = dataClassExercicio.codigo?.toString()
                val resultado = database.onDeleteExercicio(academia, codigo)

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
        try {
            val exercicioCodigo = dataClassExercicio.codigo ?: return
            val user = username ?: return
            val acad = academia ?: return

            if (exercicioCodigo.isEmpty() || acad.isEmpty() || user.isEmpty()) {
                return
            }

            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.set("selectedExercicioCodigo", exercicioCodigo)

            val route = "${ExercicioRoutes.FORM_ALUNOEXERCICIO}" +
                    "?academia=${acad}" +
                    "&username=${user}" +
                    "&exercicio=${exercicioCodigo}"
            navController.navigate(route)
        } catch (e: Exception) {
        }
    }

    if (showDeleteDialog) {
        ShowMessageBox(
            title = "Excluir Exercício",
            message = "Tem certeza que deseja excluir o exercício?\n\n" +
                    "• Descrição: ${dataClassExercicio.descricao ?: "Sem descrição"}\n" +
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
            message = "❌ Não foi possível excluir o exercício \"${dataClassExercicio.descricao ?: "Sem descrição"}\".",
            buttons = listOf("OK"),
            onResult = { showErrorDialog = false },
            showDialog = true
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = if (isFocused) ColorScaffoldSelect else Color.Transparent,
                shape = RoundedCornerShape(ExercicioConstants.CARD_CORNER_RADIUS)
            )
            .combinedClickable(
                enabled = !isLoading,
                onClick = {
                    focusManager.setFocusedItem(dataClassExercicio.codigo)
                    onSelect()
                },
                onDoubleClick = {
                    handleDoubleClick()
                }
            ),
        shape = RoundedCornerShape(ExercicioConstants.CARD_CORNER_RADIUS),
        elevation = CardDefaults.cardElevation(defaultElevation = ExercicioConstants.CARD_ELEVATION),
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
                Column(modifier = Modifier.weight(2f)) {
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
                            text = dataClassExercicio.descricao ?: "Sem descrição",
                            maxLines = 1,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLoading) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Código  ${dataClassExercicio.codigo ?: "Não informado"}",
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
                                "${ExercicioRoutes.FORM_EXERCICIO}" +
                                        "?academia=${dataClassExercicio.academia}" +
                                        "&codigo=${dataClassExercicio.codigo}" +
                                        "&isPermission=1"
                            )
                        },
                        modifier = Modifier.size(30.dp),
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar o exercício",
                            tint = Color.Blue,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    IconButton(
                        onClick = {
                            showDeleteDialog = true
                        },
                        modifier = Modifier.size(30.dp),
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Excluir exercício",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
            ExercicioDetails(dataClassExercicio = dataClassExercicio)
        }
    }
}

@Composable
private fun ExercicioDetails(dataClassExercicio: DataClassExercicio) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Tipo",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.tipo ?: "",
                fontSize = 16.sp,
                maxLines = 1
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = "Série",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.serie ?: "",
                fontSize = 16.sp,
                maxLines = 1
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = "Repetição",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.repeticao ?: "",
                fontSize = 16.sp,
                maxLines = 1
            )
        }

        Column(Modifier.weight(1f)) {
            Text(
                text = "Duração em Min.",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.duracao ?: "",
                fontSize = 16.sp,
                maxLines = 1
            )
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Observação (ões)",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.obs ?: "Não informado",
                fontSize = 14.sp,
                maxLines = 1
            )
        }
    }
}
/*
import android.content.Context
import android.util.Log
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.tcccaio.Interfaces.ExercicioConstants.NEW_ITEM_ID
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassExercicio
import com.example.tcccaio.dataClass.SelecaoExercicioViewModel
import com.example.tcccaio.dialogs.ShowMessageBox
import com.example.tcccaio.ui.theme.ColorScaffoldBottomAppBar
import com.example.tcccaio.ui.theme.ColorScaffoldContent
import com.example.tcccaio.ui.theme.ColorScaffoldSelect
import com.example.tcccaio.ui.theme.ColorScaffoldTopAppBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Constantes para melhor manutenibilidade
private object ExercicioConstants {
    const val DOUBLE_CLICK_DELAY = 300L
    const val NEW_ITEM_ID = ""
    val PROGRESS_INDICATOR_SIZE = 64.dp
    val PROGRESS_STROKE_WIDTH = 8.dp
    val CARD_ELEVATION = 4.dp
    val CARD_CORNER_RADIUS = 12.dp
}

object ExercicioRoutes {
    const val FORM_EXERCICIO = "FormExercicio"
    const val FORM_ALUNOEXERCICIO = "FormAlunoExercicio"
}

// Estado da UI para melhor gestão
sealed class ExercicioUiState {
    object Loading : ExercicioUiState()
    data class Success(val exercicio: List<DataClassExercicio>) : ExercicioUiState()
    data class Error(val message: String) : ExercicioUiState()
}

// Estado para gerenciar o foco global
class FocusManager {
    var focusedItemCodigo: String? by mutableStateOf(null)

    fun setFocusedItem(codigo: String?) {
        focusedItemCodigo = codigo
    }

    fun clearFocus() {
        focusedItemCodigo = null
    }
}

fun onDeleteExercicio(academia: String?, codigo: String?): Boolean {
    // Implementação da função de exclusão
    // Retorna true se a exclusão foi bem-sucedida, false caso contrário
    return try {
        // Lógica de exclusão aqui
        true
    } catch (e: Exception) {
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowExercicio(
    thisContext: Context,
    navController: NavController,
    selecaoViewModel: SelecaoExercicioViewModel,
    academia: String = "",
    username: String = ""
) {
    var uiState by remember { mutableStateOf<ExercicioUiState>(ExercicioUiState.Loading) }

    // Gerenciador de foco global
    val focusManager = remember { FocusManager() }

    // NOVO: Estado simples para seleção visual
    var exercicioSelecionado by remember { mutableStateOf<String?>(null) }

    // Função para recarregar dados
    fun carregarDados() {
        // Recarrega os dados diretamente
        CoroutineScope(Dispatchers.IO).launch {
            loadInitialData(thisContext) { newState ->
                uiState = newState
            }
        }
    }

    // NOVO: Função simples para seleção
    fun selecionarExercicio(codigo: String?) {
        exercicioSelecionado = codigo
    }

    // Carregar dados iniciais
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
                        navController = navController as NavHostController
                    )
                }
            )
        },
        bottomBar = {
            ExercicioBottomBar(uiState = uiState)
        },
        floatingActionButton = {
            AddFAB(
                onAddClick = {
                    navController.navigate("${ExercicioRoutes.FORM_EXERCICIO}" +
                            "?academia=$academia"+
                            "&codigo=$NEW_ITEM_ID" +
                            "&isPermission=1")

                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .clickable {
                    // Remove o foco quando clicar em áreas vazias
                    focusManager.clearFocus()
                    // NOVO: Também remove a seleção visual
                    selecionarExercicio(null)
                }
        ) {
            ExercicioContent(
                thisContext = thisContext,
                uiState = uiState,
                navController = navController,
                username = username,
                academia = academia,
                selecaoViewModel = selecaoViewModel,
                focusManager = focusManager,
                exercicioSelecionado = exercicioSelecionado, // NOVO
                onSelecionarExercicio = { codigo -> selecionarExercicio(codigo) }, // NOVO
                onRetry = { carregarDados() },
                onExercicioDeleted = { carregarDados() }
            )
        }
    }
}

@Composable
private fun TopAppBarContent(
    navController: NavHostController
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Ícone da esquerda - voltar (Azul)
        Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Voltar",
            tint = Color.White,
            modifier = Modifier
                .size(24.dp)
                .clickable {
                    // Retorna ao formulário anterior
                    navController.popBackStack()
                }
        )
        Text(
            text = "App - Lista de Exercícios",
            fontSize = 18.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )

        // Ícone da direita - três pontos (menu)
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "Menu",
            tint = Color.White,
            modifier = Modifier
                .size(24.dp)
                .clickable {
                    // Menu options podem ser adicionadas aqui
                }
        )
    }
}

@Composable
private fun ExercicioBottomBar(uiState: ExercicioUiState) {
    val itemCount = when (uiState) {
        is ExercicioUiState.Success -> uiState.exercicio.size
        else -> 0
    }
    val text = when (uiState) {
        is ExercicioUiState.Loading -> "Carregando..."
        is ExercicioUiState.Error -> "Erro ao carregar"
        is ExercicioUiState.Success -> "$itemCount exercicio${if (itemCount != 1) "s" else ""}"
    }

    BottomAppBar(
        modifier = Modifier.height(56.dp),
        containerColor = ColorScaffoldBottomAppBar,
        contentColor = ColorScaffoldContent,
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            textAlign = TextAlign.Center,
            color = Color.White,
            fontSize = 14.sp
        )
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
        // Botão de adicionar
        FloatingActionButton(
            onClick = onAddClick,
            containerColor = Color.Blue,
            contentColor = Color.White,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Adicionar novo exercício"
            )
        }
    }
}

@Composable
private fun ExercicioContent(
    thisContext: Context,
    uiState: ExercicioUiState,
    navController: NavController,
    username: String?,
    academia: String?,
    selecaoViewModel: SelecaoExercicioViewModel,
    focusManager: FocusManager,
    exercicioSelecionado: String?, // NOVO
    onSelecionarExercicio: (String?) -> Unit, // NOVO
    onRetry: () -> Unit,
    onExercicioDeleted: () -> Unit
) {
    when (uiState) {
        is ExercicioUiState.Loading -> LoadingIndicator()
        is ExercicioUiState.Success -> {
            if (uiState.exercicio.isEmpty()) {
                EmptyState()
            } else {
                ExercicioList(
                    thisContext = thisContext,
                    dataClassExercicio = uiState.exercicio,
                    navController = navController,
                    username = username,
                    academia = academia,
                    selecaoViewModel = selecaoViewModel,
                    focusManager = focusManager,
                    exercicioSelecionado = exercicioSelecionado, // NOVO
                    onSelecionarExercicio = onSelecionarExercicio, // NOVO
                    onExercicioDeleted = onExercicioDeleted
                )
            }
        }

        is ExercicioUiState.Error -> {
            ErrorState(
                message = uiState.message,
                onRetry = onRetry
            )
        }
    }
}

// Função suspensa para carregar dados
private suspend fun loadInitialData(
    context: Context,
    onStateUpdate: (ExercicioUiState) -> Unit
) {
    try {
        onStateUpdate(ExercicioUiState.Loading)

        val exercicios = withContext(Dispatchers.IO) {
            loadExercicioFromDatabase(context)
        }
        onStateUpdate(ExercicioUiState.Success(exercicios))
    } catch (ex: Exception) {
        onStateUpdate(ExercicioUiState.Error("Falha ao carregar dados: ${ex.message}"))
    }
}

private fun loadExercicioFromDatabase(context: Context): List<DataClassExercicio> {
    val dataBase = DatabaseSqlLite(context, null)
    val cursor = dataBase.readRecordsExercicio("", "")
    val listDataClassExercicio = mutableListOf<DataClassExercicio>()

    try {
        if (cursor != null && cursor.moveToFirst()) {
            // Retorna o indice de chave
            val academiaIndex = cursor.getColumnIndexOrThrow("academia")
            val codigoIndex = cursor.getColumnIndexOrThrow("codigo")
            val descricaoIndex = cursor.getColumnIndexOrThrow("descricao")
            val tipoIndex = cursor.getColumnIndexOrThrow("tipo")
            val serieIndex = cursor.getColumnIndexOrThrow("serie")
            val repeticaoIndex = cursor.getColumnIndexOrThrow("repeticao")
            val duracaoIndex = cursor.getColumnIndexOrThrow("duracao")
            val statusIndex = cursor.getColumnIndexOrThrow("status")
            val enabledIndex = cursor.getColumnIndexOrThrow("enabled")
            val obsIndex = cursor.getColumnIndexOrThrow("obs")

            while (!cursor.isAfterLast) {
                // Atualiza DataClassExercicio
                listDataClassExercicio.add(
                    DataClassExercicio(
                        academia = cursor.getString(academiaIndex)?:"",
                        codigo = cursor.getString(codigoIndex)?:"",
                        descricao = cursor.getString(descricaoIndex)?:"",
                        tipo = cursor.getString(tipoIndex)?:"",
                        serie = cursor.getString(serieIndex)?:"",
                        repeticao = cursor.getString(repeticaoIndex)?:"",
                        duracao = cursor.getString(duracaoIndex)?:"",
                        obs = cursor.getString(obsIndex)?:"",
                        status = cursor.getString(statusIndex)?:"",
                        enabled = cursor.getString(enabledIndex)?:"",
                    )
                )
                cursor.moveToNext()
            }
        }
    } finally {
        try {
            cursor?.close()
        } catch (e: Exception) { /* Ignora */
        }
        try {
            dataBase?.close()
        } catch (e: Exception) { /* Ignora */
        }
    }
    return listDataClassExercicio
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
                modifier = Modifier.size(ExercicioConstants.PROGRESS_INDICATOR_SIZE),
                strokeWidth = ExercicioConstants.PROGRESS_STROKE_WIDTH,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Carregando exercícios...",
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
                text = "Nenhum exercício cadastrado",
                fontSize = 18.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Clique no botão + para adicionar um novo exercício",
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
private fun ExercicioList(
    thisContext: Context,
    dataClassExercicio: List<DataClassExercicio>,
    navController: NavController,
    selecaoViewModel: SelecaoExercicioViewModel,
    username: String?,
    academia: String?,
    focusManager: FocusManager,
    exercicioSelecionado: String?, // NOVO
    onSelecionarExercicio: (String?) -> Unit, // NOVO
    onExercicioDeleted: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(
            items = dataClassExercicio,
            key = { index, _ -> index }
        ) { index, exercicio ->
            ExercicioItem(
                thisContext = thisContext,
                dataClassExercicio = exercicio,
                username = username,
                academia = academia,
                navController = navController,
                focusManager = focusManager,
                isSelected = exercicio.codigo == exercicioSelecionado,
                onSelect = { onSelecionarExercicio(exercicio.codigo) },
                onDeleteSuccess = {
                    onExercicioDeleted()
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExercicioItem(
    thisContext: Context,
    dataClassExercicio: DataClassExercicio,
    username: String?,
    academia: String?,
    navController: NavController,
    focusManager: FocusManager,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDeleteSuccess: (() -> Unit)? = null
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val database = remember { DatabaseSqlLite(thisContext.applicationContext, null) }

    // Verifica se este item está atualmente focado
    val isFocused = remember(dataClassExercicio.codigo, focusManager.focusedItemCodigo) {
        dataClassExercicio.codigo == focusManager.focusedItemCodigo
    }

    // Função para executar a exclusão
    fun executeDelete() {
        isLoading = true
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val academia = dataClassExercicio.academia?.toString()
                val codigo = dataClassExercicio.codigo?.toString()
                val resultado = database.onDeleteExercicio(academia, codigo)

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
                Log.e("DEBUG DELETE", "Erro durante exclusão: ${e.message}")
                withContext(Dispatchers.Main) {
                    isLoading = false
                    showDeleteDialog = false
                    showErrorDialog = true
                }
            }
        }
    }

    fun handleDoubleClick() {
        try {
            Log.d("DEBUG_NAV", "=== INICIANDO DOUBLE CLICK ===")
            Log.d("DEBUG_NAV", "Username: $username")
            Log.d("DEBUG_NAV", "Academia: $academia")
            Log.d("DEBUG_NAV", "Código exercício: ${dataClassExercicio.codigo}")
            Log.d("DEBUG_NAV", "Descrição: ${dataClassExercicio.descricao}")

            val exercicioCodigo = dataClassExercicio.codigo ?: run {
                Log.e("EXERCICIO-ITEM", "❌ Código do exercício é nulo")
                return
            }

            val user = username ?: run {
                Log.e("EXERCICIO-ITEM", "❌ Username é nulo")
                return
            }

            val acad = academia ?: run {
                Log.e("EXERCICIO-ITEM", "❌ Academia é nula")
                return
            }

            if (exercicioCodigo.isEmpty() || acad.isEmpty() || user.isEmpty()) {
                Log.e("EXERCICIO-ITEM", "❌ Parâmetros vazios")
                return
            }

            Log.d("EXERCICIO-ITEM", "✅ Duplo clique - Enviando ID do Exercício: $exercicioCodigo")

            // Enviar para o próximo destino
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.set("selectedExercicioCodigo", exercicioCodigo)

            // Navegar para o formulário - CORRIGIDO
            try {
                val route = "${ExercicioRoutes.FORM_ALUNOEXERCICIO}" +
                        "?academia=${acad}" +
                        "&username=${user}" +
                        "&exercicio=${exercicioCodigo}"

                Log.d("EXERCICIO-ITEM", "📤 Navegando para: $route")
                navController.navigate(route)

                Log.d(
                    "EXERCICIO-ITEM",
                    "✅ Navegação iniciada para FormAlunoExercicio"
                )
            } catch (e: Exception) {
                Log.e("EXERCICIO-ITEM", "❌ Erro na navegação: ${e.message}", e)
                // Não fecha o app, apenas loga o erro
            }

        } catch (e: Exception) {
            Log.e("EXERCICIO-ITEM", "❌ Erro geral no duplo clique: ${e.message}", e)
        }
    }

    // Dialog de confirmação de exclusão
    if (showDeleteDialog) {
        ShowMessageBox(
            title = "Excluir Exercício",
            message = "Tem certeza que deseja excluir o exercício?\n\n" +
                    "• Descrição: ${dataClassExercicio.descricao ?: "Sem descrição"}\n" +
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

    // Dialog de erro
    if (showErrorDialog) {
        ShowMessageBox(
            title = "Erro na Exclusão",
            message = "❌ Não foi possível excluir o exercício \"${dataClassExercicio.descricao ?: "Sem descrição"}\".",
            buttons = listOf("OK"),
            onResult = { showErrorDialog = false },
            showDialog = true
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = if (isFocused) ColorScaffoldSelect else Color.Transparent,
                shape = RoundedCornerShape(ExercicioConstants.CARD_CORNER_RADIUS)
            )
            .combinedClickable(
                enabled = !isLoading,
                onClick = {
                    Log.d("DEBUG_CLICK", "Clique simples OK")
                    focusManager.setFocusedItem(dataClassExercicio.codigo)
                    onSelect()
                },
                onDoubleClick = {
                    Log.d("DEBUG_CLICK", "Duplo clique DETECTADO")
                    try {
                        handleDoubleClick()
                    } catch (e: Exception) {
                        Log.e("DEBUG_CLICK", "ERRO no duplo clique: ${e.message}")
                        e.printStackTrace()
                    }
                }
            ),
        shape = RoundedCornerShape(ExercicioConstants.CARD_CORNER_RADIUS),
        elevation = CardDefaults.cardElevation(defaultElevation = ExercicioConstants.CARD_ELEVATION),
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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(25.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(2f)) {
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
                            text = dataClassExercicio.descricao ?: "Sem descrição",
                            maxLines = 1,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLoading) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Código  ${dataClassExercicio.codigo ?: "Não informado"}",
                        maxLines = 1,
                        fontSize = 12.sp,
                        color = if (isLoading) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    // Editar
                    IconButton(
                        onClick = {
                            try {
                                navController.navigate("${ExercicioRoutes.FORM_EXERCICIO}" +
                                        "?academia=${dataClassExercicio.academia}" +
                                        "&codigo=${dataClassExercicio.codigo}" +
                                        "&isPermission=1}")
                            } catch (e: Exception) {
                                Log.e("NAVIGATION", "Erro ao navegar para edição: ${e.message}")
                            }
                        },
                        modifier = Modifier.size(30.dp),
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar o exercício",
                            tint = Color.Blue,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    // Espaço entre os ícones
                    Spacer(modifier = Modifier.width(20.dp))

                    // Icone de Exclusão
                    IconButton(
                        onClick = {
                            showDeleteDialog = true
                        },
                        modifier = Modifier.size(30.dp),
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Excluir exercício",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
            // Detalhes
            ExercicioDetails(dataClassExercicio = dataClassExercicio)
        }
    }
}

@Composable
private fun ExercicioDetails(dataClassExercicio: DataClassExercicio) {
    // Primeira linha
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Tipo
        Column(Modifier.weight(1f)) {
            Text(
                text = "Tipo",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.tipo ?: "",
                fontSize = 16.sp,
                maxLines = 1
            )
        }
        // Série
        Column(Modifier.weight(1f)) {
            Text(
                text = "Série",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.serie ?: "",
                fontSize = 16.sp,
                maxLines = 1
            )
        }
        // Repetição
        Column(Modifier.weight(1f)) {
            Text(
                text = "Repetição",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.repeticao ?: "",
                fontSize = 16.sp,
                maxLines = 1
            )
        }

        // Duração
        Column(Modifier.weight(1f)) {
            Text(
                text = "Duração em Min.",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.duracao ?: "",
                fontSize = 16.sp,
                maxLines = 1
            )
        }
    }
    // Observação
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
//        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Observação (ões)",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassExercicio.obs ?: "Não informado",
                fontSize = 14.sp,
                maxLines = 1
            )
        }
    }
}

 */