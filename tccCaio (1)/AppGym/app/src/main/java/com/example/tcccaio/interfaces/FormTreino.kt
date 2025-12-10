package com.example.tcccaio.interfaces

import android.content.Context
import android.database.Cursor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.tcccaio.Componente.CaixaDeTexto
import com.example.tcccaio.Interfaces.ExercicioRoutes
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassAlunoExercicio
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

private object ReceitaItensConstants {
    const val DOUBLE_CLICK_DELAY = 300L
    const val NEW_ITEM_ID = -1
    val PROGRESS_INDICATOR_SIZE = 64.dp
    val PROGRESS_STROKE_WIDTH = 8.dp
    val CARD_ELEVATION = 4.dp
    val CARD_CORNER_RADIUS = 12.dp
}

object AlunoExercicioRoutes {
    const val SHOW_EXERCICIO = "ShowExercicio"
}

sealed class MedicamentoUiState {
    object Loading : MedicamentoUiState()
    data class Success(val medicamentos: List<DataClassAlunoExercicio>) : MedicamentoUiState()
    data class Error(val message: String) : MedicamentoUiState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormTreino(
    thisContext: Context,
    navController: NavController,
    academia: String = "",
    username: String = ""
) {
    val dataBase = DatabaseSqlLite(thisContext, null)
    dataBase.onInsertFakeExercicio()

    var nome by remember { mutableStateOf("") }
    var obs by remember { mutableStateOf("") }
    var diastreino by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(false) }
    var uiState by remember { mutableStateOf<MedicamentoUiState>(MedicamentoUiState.Loading) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(username.isNotBlank()) }

    var showMessage by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    var triggerReload by remember { mutableStateOf(false) }
    var exercicioSelecionado by remember { mutableStateOf<String?>(null) }

    val backStackEntry = navController.currentBackStackEntryAsState()

    LaunchedEffect(username, academia) {
        if (username.isNotBlank() && academia.isNotBlank()) {
            try {
                val dataBase = DatabaseSqlLite(thisContext.applicationContext, null)
                val cursor = dataBase.readRecordsAluno(academia, username)

                if (cursor != null && cursor.moveToFirst()) {
                    val nomeIndex = cursor.getColumnIndex("nome")
                    val diastreinoIndex = cursor.getColumnIndex("diastreino")
                    val obsIndex = cursor.getColumnIndex("obs")

                    val nomeTemp =
                        if (nomeIndex >= 0) cursor.getString(nomeIndex) ?: "N/A" else "N/A"
                    val diastreinoTemp = if (diastreinoIndex >= 0) cursor.getString(diastreinoIndex)
                        ?: "N/A" else "N/A"
                    val obsTemp = if (obsIndex >= 0) cursor.getString(obsIndex) ?: "" else ""

                    nome = nomeTemp
                    diastreino = if (diastreinoTemp != "N/A") {
                        try {
                            getDigitoSemanaToDescricao(diastreinoTemp, false)
                        } catch (e: Exception) {
                            diastreinoTemp
                        }
                    } else {
                        "N/A"
                    }
                    obs = obsTemp
                } else {
                    nome = "Usuário não encontrado"
                    diastreino = "N/A"
                    obs = ""
                }
                cursor?.close()
                dataBase.close()
            } catch (ex: Exception) {
                nome = "Erro ao carregar"
                diastreino = "Erro"
                obs = "Erro: ${ex.message}"
                showMessage = true
                isError = true
                message = "Erro ao carregar dados do aluno: ${ex.message}"
            }
        } else {
            nome = "Novo Aluno"
            diastreino = "Selecione os dias"
            obs = ""
        }
    }

    fun recarregarDados() {
        triggerReload = true
    }

    fun selecionarExercicio(exercicioId: String?) {
        exercicioSelecionado = exercicioId
    }

    LaunchedEffect(Unit) {
        loadInitialData(thisContext, academia = academia, username = username) { newState ->
            uiState = newState
        }
    }

    LaunchedEffect(triggerReload) {
        if (triggerReload) {
            loadInitialData(thisContext, academia = academia, username = username) { newState ->
                uiState = newState
            }
            triggerReload = false
        }
    }

    if (showErrorDialog) {
        ShowMessageBox(
            title = "Informação",
            message = errorMessage,
            buttons = listOf("OK"),
            onResult = { showErrorDialog = false }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp)
                .background(ColorScaffoldTopAppBar)
                .padding(top = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(60.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Voltar",
                        tint = ColorScaffoldContent,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                navController.popBackStack()
                            }
                    )
                    Text(
                        text = "App - Edição de Treino",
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
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(285.dp)
                .background(Color.White)
                .padding(10.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1.2f)) {
                        CaixaDeTexto(
                            value = username,
                            onValueChange = {},
                            label = "Usuário ( CPF-MF )*",
                            placeholder = "",
                            enabled = false,
                            inputFontSize = 14.sp,
                            labelFontSize = 12.sp,
                            modifier = Modifier
                                .height(90.dp)
                                .fillMaxWidth()
                                .padding(start = 2.dp, end = 2.dp, bottom = 2.dp)
                        )
                    }
                    Column(Modifier.weight(2f)) {
                        CaixaDeTexto(
                            value = nome,
                            onValueChange = { },
                            label = "Nome *",
                            placeholder = if (nome.isEmpty()) "Carregando..." else "",
                            enabled = false,
                            inputFontSize = 14.sp,
                            labelFontSize = 12.sp,
                            modifier = Modifier
                                .height(90.dp)
                                .fillMaxWidth()
                                .padding(bottom = 2.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        CaixaDeTexto(
                            value = diastreino,
                            onValueChange = {},
                            label = "Dias da Semana",
                            placeholder = if (diastreino.isEmpty()) "Carregando..." else "",
                            enabled = false,
                            inputFontSize = 14.sp,
                            labelFontSize = 12.sp,
                            modifier = Modifier
                                .height(90.dp)
                                .fillMaxWidth()
                                .padding(start = 2.dp, end = 2.dp, bottom = 2.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        CaixaDeTexto(
                            value = obs,
                            onValueChange = {},
                            label = "Observação ( ções )",
                            placeholder = if (obs.isEmpty()) "Nenhuma observação" else "",
                            enabled = false,
                            inputFontSize = 14.sp,
                            labelFontSize = 12.sp,
                            modifier = Modifier
                                .height(90.dp)
                                .fillMaxWidth()
                                .padding(start = 2.dp, end = 2.dp, bottom = 2.dp)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            Scaffold(
                topBar = {
                    TopAppBarContents()
                },
                bottomBar = {
                    BottomBarContents(
                        isLoading = isLoading,
                        isEditing = isEditing,
                        onSaveClick = {
                            navController.popBackStack()
                        }
                    )
                },
                floatingActionButton = {
                    AddFAB(
                        onAddClick = {
                            if (academia.isNotBlank() && username.isNotBlank()) {
                                navController.navigate("${AlunoExercicioRoutes.SHOW_EXERCICIO}?academia=${academia}&username=${username}")
                            }
                        }
                    )
                },
                content = { paddingValues ->
                    Box(
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxSize()
                    ) {
                        AlunoExercicioContent(
                            thisContext = thisContext,
                            uiState = uiState,
                            navController = navController,
                            exercicioSelecionado = exercicioSelecionado,
                            onSelecionarExercicio = { exercicioId -> selecionarExercicio(exercicioId) },
                            onRetry = { recarregarDados() },
                            onMedicamentoDeleted = { recarregarDados() }
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun TopAppBarContents() {
    Box(
        modifier = Modifier
            .height(40.dp)
            .fillMaxWidth()
            .background(ColorScaffoldTopAppBar),
        contentAlignment = Alignment.TopStart
    ) {
        Text(
            text = "Exercícios",
            modifier = Modifier.padding(start = 16.dp, top = 8.dp),
            color = ColorScaffoldContent
        )
    }
}

@Composable
private fun BottomBarContents(
    isLoading: Boolean,
    isEditing: Boolean,
    onSaveClick: () -> Unit
) {
    BottomAppBar(
        modifier = Modifier.height(80.dp),
        contentColor = ColorScaffoldContent,
        containerColor = ColorScaffoldBottomAppBar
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
                enabled = !isLoading,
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
                        imageVector = Icons.Default.Close,
                        contentDescription = "Retornar",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(" Retornar ")
                }
            }
        }
    }
}

@Composable
private fun AlunoExercicioContent(
    thisContext: Context,
    uiState: MedicamentoUiState,
    navController: NavController,
    exercicioSelecionado: String?,
    onSelecionarExercicio: (String?) -> Unit,
    onRetry: () -> Unit,
    onMedicamentoDeleted: () -> Unit
) {
    when (uiState) {
        is MedicamentoUiState.Loading -> LoadingIndicator()
        is MedicamentoUiState.Success -> {
            if (uiState.medicamentos.isEmpty()) {
                EmptyState()
            } else {
                AlunoExercicioList(
                    thisContext = thisContext,
                    dataClassAlunoExercicio = uiState.medicamentos,
                    navController = navController,
                    exercicioSelecionado = exercicioSelecionado,
                    onSelecionarExercicio = onSelecionarExercicio,
                    onMedicamentoDeleted = onMedicamentoDeleted
                )
            }
        }

        is MedicamentoUiState.Error -> {
            ErrorState(
                message = uiState.message,
                onRetry = onRetry
            )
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
                contentDescription = "Adicionar novo exercício"
            )
        }
    }
}

private suspend fun loadInitialData(
    context: Context,
    academia: String,
    username: String,
    onStateUpdate: (MedicamentoUiState) -> Unit
) {
    try {
        onStateUpdate(MedicamentoUiState.Loading)

        val medicamentos = withContext(Dispatchers.IO) {
            loadAlunoExercicioFromDatabase(context, academia, username)
        }

        onStateUpdate(MedicamentoUiState.Success(medicamentos))
    } catch (ex: Exception) {
        onStateUpdate(MedicamentoUiState.Error("Falha ao carregar dados: ${ex.message}"))
    }
}

private fun loadAlunoExercicioFromDatabase(
    context: Context,
    academia: String,
    username: String
): List<DataClassAlunoExercicio> {
    val dataBase = DatabaseSqlLite(context, null)
    val cursor = dataBase.readRecordsAlunoExercicio(academia, username, "")
    var cursorExercicio: Cursor? = null
    var codigoExercicio = ""
    val listDataClassAlunoExercicio = mutableListOf<DataClassAlunoExercicio>()

    try {
        if (cursor != null && cursor.moveToFirst()) {
            while (!cursor.isAfterLast) {
                try {
                    codigoExercicio = cursor.getString(cursor.getColumnIndexOrThrow("exercicio"))
                    cursorExercicio = dataBase.readRecordsExercicio(academia, codigoExercicio)
                    var descricao = ""

                    cursorExercicio?.use { exercicioCursor ->
                        if (exercicioCursor.moveToFirst()) {
                            descricao =
                                exercicioCursor.getString(exercicioCursor.getColumnIndexOrThrow("descricao"))
                                    ?: ""
                        }
                    }

                    listDataClassAlunoExercicio.add(
                        DataClassAlunoExercicio(
                            academia = cursor.getString(cursor.getColumnIndexOrThrow("academia"))
                                ?: "",
                            username = cursor.getString(cursor.getColumnIndexOrThrow("username"))
                                ?: "",
                            exercicio = cursor.getString(cursor.getColumnIndexOrThrow("exercicio"))
                                ?: "",
                            descricao = descricao,
                            professor = cursor.getString(cursor.getColumnIndexOrThrow("professor"))
                                ?: "",
                            serie = cursor.getString(cursor.getColumnIndexOrThrow("serie")) ?: "",
                            repeticao = cursor.getString(cursor.getColumnIndexOrThrow("repeticao"))
                                ?: "",
                            duracao = cursor.getString(cursor.getColumnIndexOrThrow("duracao"))
                                ?: "",
                            diastreino = try {
                                getDigitoSemanaToDescricao(
                                    cursor.getString(cursor.getColumnIndexOrThrow("diastreino"))
                                        ?: "", false
                                )
                            } catch (e: Exception) {
                                cursor.getString(cursor.getColumnIndexOrThrow("diastreino")) ?: ""
                            },
                            obs = cursor.getString(cursor.getColumnIndexOrThrow("obs")) ?: "",
                            status = cursor.getString(cursor.getColumnIndexOrThrow("status")) ?: "",
                            enabled = cursor.getString(cursor.getColumnIndexOrThrow("enabled"))
                                ?: "",
                        )
                    )
                } catch (e: Exception) {
                }
                cursor.moveToNext()
            }
        }
    } catch (e: Exception) {
    } finally {
        cursor?.close()
        cursorExercicio?.close()
        dataBase.close()
    }

    return listDataClassAlunoExercicio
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
                modifier = Modifier.size(ReceitaItensConstants.PROGRESS_INDICATOR_SIZE),
                strokeWidth = ReceitaItensConstants.PROGRESS_STROKE_WIDTH,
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
private fun AlunoExercicioList(
    thisContext: Context,
    dataClassAlunoExercicio: List<DataClassAlunoExercicio>,
    navController: NavController,
    exercicioSelecionado: String?,
    onSelecionarExercicio: (String?) -> Unit,
    onMedicamentoDeleted: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(
            items = dataClassAlunoExercicio,
            key = { exercicio ->
                exercicio.exercicio ?: ""
            }
        ) { exercicio ->
            AlunoExercicioItem(
                thisContext = thisContext,
                navController = navController,
                dataClassAlunoExercicio = exercicio,
                isSelected = exercicio.exercicio == exercicioSelecionado,
                onSelect = { onSelecionarExercicio(exercicio.exercicio) },
                onDoubleClick = {
                    if (exercicio.academia?.isNotEmpty() == true &&
                        exercicio.username?.isNotEmpty() == true &&
                        exercicio.exercicio?.isNotEmpty() == true
                    ) {
                        navController.navigate(
                            "${ExercicioRoutes.FORM_ALUNOEXERCICIO}" +
                                    "?academia=${exercicio.academia}" +
                                    "&username=${exercicio.username}" +
                                    "&exercicio=${exercicio.exercicio}"
                        )
                    }
                },
                onDeleteSuccess = {
                    onMedicamentoDeleted()
                }
            )
        }
    }
}

@Composable
private fun AlunoExercicioItem(
    thisContext: Context,
    navController: NavController,
    dataClassAlunoExercicio: DataClassAlunoExercicio,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDoubleClick: () -> Unit,
    onDeleteSuccess: (() -> Unit)? = null
) {
    var lastClickTime by remember { mutableStateOf(0L) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val database = remember { DatabaseSqlLite(thisContext.applicationContext, null) }

    fun executeDelete() {
        isLoading = true

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val resultado = database.onDeleteAlunoExercicio(
                    dataClassAlunoExercicio.academia.toString(),
                    dataClassAlunoExercicio.username.toString(),
                    dataClassAlunoExercicio.exercicio.toString()
                )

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

    if (showDeleteDialog) {
        ShowMessageBox(
            title = "Excluir Exercício",
            message = "Tem certeza que deseja excluir o exercício?\n\n" +
                    "• Exercício: ${dataClassAlunoExercicio.exercicio ?: "Sem descrição"}\n" +
                    "• Série: ${dataClassAlunoExercicio.serie ?: "Não informado"}\n" +
                    "• Repetição: ${dataClassAlunoExercicio.repeticao ?: "Não informado"}\n\n" +
                    "${if (isLoading) "⏳ Excluindo...\n\n" else ""}" +
                    "⚠️ Esta ação não pode ser desfeita.",
            buttons = if (isLoading) listOf("Aguarde...") else listOf("Cancelar", "Excluir"),
            onResult = { buttonIndex ->
                if (!isLoading) {
                    when (buttonIndex) {
                        1 -> executeDelete()
                    }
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
            message = "❌ Não foi possível excluir o exercício \"${dataClassAlunoExercicio.exercicio ?: "Sem descrição"}\".\n\n" +
                    "📋 Possíveis causas:\n" +
                    "• Problema de conexão com o banco de dados\n" +
                    "• Dados inconsistentes\n\n" +
                    "🔄 Tente novamente ou contate o suporte.",
            buttons = listOf("OK"),
            onResult = { showErrorDialog = false },
            onDismiss = { showErrorDialog = false },
            showDialog = true
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(10.dp)
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) ColorScaffoldSelect else Color.Transparent,
                shape = RoundedCornerShape(ReceitaItensConstants.CARD_CORNER_RADIUS)
            )
            .clickable(enabled = !isLoading) {
                val currentTime = System.currentTimeMillis()

                if (currentTime - lastClickTime < ReceitaItensConstants.DOUBLE_CLICK_DELAY) {
                    onDoubleClick()
                } else {
                    onSelect()
                }

                lastClickTime = currentTime
            },
        shape = RoundedCornerShape(ReceitaItensConstants.CARD_CORNER_RADIUS),
        elevation = CardDefaults.cardElevation(defaultElevation = ReceitaItensConstants.CARD_ELEVATION),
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
                .padding(10.dp),
            verticalArrangement = Arrangement.Top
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
                        Text(
                            text = dataClassAlunoExercicio.descricao ?: "Sem Descrição",
                            maxLines = 1,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLoading) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Column(modifier = Modifier.weight(0.8f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = dataClassAlunoExercicio.exercicio ?: "",
                            maxLines = 1,
                            fontSize = 18.sp,
                            color = if (isLoading) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                IconButton(
                    onClick = {
                        if (dataClassAlunoExercicio.academia?.isNotEmpty() == true &&
                            dataClassAlunoExercicio.username?.isNotEmpty() == true &&
                            dataClassAlunoExercicio.exercicio?.isNotEmpty() == true
                        ) {
                            navController.navigate(
                                "${ExercicioRoutes.FORM_ALUNOEXERCICIO}" +
                                        "?academia=${dataClassAlunoExercicio.academia}" +
                                        "&username=${dataClassAlunoExercicio.username}" +
                                        "&exercicio=${dataClassAlunoExercicio.exercicio}"
                            )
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

                Spacer(modifier = Modifier.width(20.dp))

                IconButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.size(40.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Excluir exercício",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(15.dp))
            AlunoExercicioDetails(dataClassAlunoExercicio = dataClassAlunoExercicio)
        }
    }
}

@Composable
private fun AlunoExercicioDetails(dataClassAlunoExercicio: DataClassAlunoExercicio) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Série",
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassAlunoExercicio.serie ?: "Não informada",
                fontSize = 14.sp,
                maxLines = 1
            )
        }

        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Repetição",
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassAlunoExercicio.repeticao ?: "Não informada",
                fontSize = 14.sp,
                maxLines = 1
            )
        }

        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(
                text = "Duração",
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassAlunoExercicio.duracao ?: "Não informada",
                fontSize = 14.sp,
                maxLines = 1
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Dias de Treino",
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassAlunoExercicio.diastreino ?: "Não informada",
                fontSize = 14.sp,
                maxLines = 1
            )
        }
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Observações",
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = dataClassAlunoExercicio.obs ?: "",
                fontSize = 14.sp,
                maxLines = 2
            )
        }
    }
}
