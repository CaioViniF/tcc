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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassAlunoExercicio
import com.example.tcccaio.dialogs.getDigitoSemanaToDescricao
import com.example.tcccaio.ui.theme.ColorScaffoldBottomAppBar
import com.example.tcccaio.ui.theme.ColorScaffoldContent
import com.example.tcccaio.ui.theme.ColorScaffoldSelect
import com.example.tcccaio.ui.theme.ColorScaffoldTopAppBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private object TreinoAlunoConstants {
    const val DOUBLE_CLICK_DELAY = 300L
    const val NEW_ITEM_ID = ""
    val PROGRESS_INDICATOR_SIZE = 64.dp
    val PROGRESS_STROKE_WIDTH = 8.dp
    val CARD_ELEVATION = 4.dp
    val CARD_CORNER_RADIUS = 12.dp
}

object TreinoAlunoRoutes {
    const val FORM_ALUNO = "FormAluno"
    const val FORM_EXERCICIO = "FormExercicio"
}

sealed class TreinoAlunoUiState {
    object Loading : TreinoAlunoUiState()
    data class Success(val alunos: List<DataClassAlunoExercicio>) : TreinoAlunoUiState()
    data class Error(val message: String) : TreinoAlunoUiState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowTreinoAluno(
    thisContext: Context,
    navController: NavController,
    academia: String = "",
    username: String = ""
) {
    var uiState by remember { mutableStateOf<TreinoAlunoUiState>(TreinoAlunoUiState.Loading) }
    var alunoSelecionado by remember { mutableStateOf<Int?>(null) }

    fun carregarDados() {
        CoroutineScope(Dispatchers.IO).launch {
            loadInitialData(thisContext, academia, username) { newState ->
                uiState = newState
            }
        }
    }

    LaunchedEffect(academia, username) {
        loadInitialData(thisContext, academia, username) { newState ->
            uiState = newState
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ColorScaffoldTopAppBar
                ),
                title = {
                    TopAppBarContent(
                        navController = navController,
                        academia = academia,
                        username = username
                    )
                }
            )
        },
        bottomBar = {
            AlunoBottomBar(uiState = uiState)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .clickable {
                    alunoSelecionado = null
                }
        ) {
            AlunoContent(
                thisContext = thisContext,
                uiState = uiState,
                navController = navController,
                alunoSelecionado = alunoSelecionado,
                onSelecionarAluno = { index -> alunoSelecionado = index },
                onRetry = { carregarDados() },
                onAlunoDeleted = { carregarDados() }
            )
        }
    }
}

@Composable
private fun TopAppBarContent(
    navController: NavController,
    academia: String,
    username: String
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
            text = "App - Lista de Exercícios para o Aluno",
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
                .clickable {
                    navController.navigate(
                        "${TreinoAlunoRoutes.FORM_ALUNO}" +
                                "?academia=$academia" +
                                "&username=$username" +
                                "&isPermission=0"
                    )
                }
        )
    }
}

@Composable
private fun AlunoBottomBar(uiState: TreinoAlunoUiState) {
    val itemCount = when (uiState) {
        is TreinoAlunoUiState.Success -> uiState.alunos.size
        else -> 0
    }
    val text = when (uiState) {
        is TreinoAlunoUiState.Loading -> "Carregando..."
        is TreinoAlunoUiState.Error -> "Erro ao carregar"
        is TreinoAlunoUiState.Success -> "$itemCount aluno${if (itemCount != 1) "s" else ""}"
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
private fun AlunoContent(
    thisContext: Context,
    uiState: TreinoAlunoUiState,
    navController: NavController,
    alunoSelecionado: Int?,
    onSelecionarAluno: (Int?) -> Unit,
    onRetry: () -> Unit,
    onAlunoDeleted: () -> Unit
) {
    when (uiState) {
        is TreinoAlunoUiState.Loading -> LoadingIndicator()
        is TreinoAlunoUiState.Success -> {
            if (uiState.alunos.isEmpty()) {
                EmptyState()
            } else {
                AlunoList(
                    thisContext = thisContext,
                    alunos = uiState.alunos,
                    navController = navController,
                    alunoSelecionado = alunoSelecionado,
                    onSelecionarAluno = onSelecionarAluno,
                    onAlunoDeleted = onAlunoDeleted
                )
            }
        }
        is TreinoAlunoUiState.Error -> {
            ErrorState(
                message = uiState.message,
                onRetry = onRetry
            )
        }
    }
}

private suspend fun loadInitialData(
    context: Context,
    academia: String,
    username: String,
    onStateUpdate: (TreinoAlunoUiState) -> Unit
) {
    try {
        onStateUpdate(TreinoAlunoUiState.Loading)
        val alunos = withContext(Dispatchers.IO) {
            loadAlunoFromDatabase(context, academia, username)
        }
        onStateUpdate(TreinoAlunoUiState.Success(alunos))
    } catch (ex: Exception) {
        onStateUpdate(TreinoAlunoUiState.Error("Falha ao carregar dados: ${ex.message}"))
    }
}

private fun loadAlunoFromDatabase(
    context: Context,
    academia: String,
    username: String
): List<DataClassAlunoExercicio> {
    val dataBase = DatabaseSqlLite(context, null)
    val cursor = dataBase.readRecordsAlunoExercicio(academia, username, "")
    val listDataClassAlunoExercicio = mutableListOf<DataClassAlunoExercicio>()

    try {
        if (cursor != null && cursor.moveToFirst()) {
            while (!cursor.isAfterLast) {
                try {
                    val codigoExercicio = cursor.getString(
                        cursor.getColumnIndexOrThrow("exercicio")
                    ) ?: ""
                    var descricao = ""
                    dataBase.readRecordsExercicio(academia, codigoExercicio)
                        ?.use { exercicioCursor ->
                            if (exercicioCursor.moveToFirst()) {
                                descricao = exercicioCursor.getString(
                                    exercicioCursor.getColumnIndexOrThrow("descricao")
                                ) ?: ""
                            }
                        }
                    listDataClassAlunoExercicio.add(
                        DataClassAlunoExercicio(
                            academia = cursor.getString(cursor.getColumnIndexOrThrow("academia"))
                                ?: "",
                            username = cursor.getString(cursor.getColumnIndexOrThrow("username"))
                                ?: "",
                            exercicio = codigoExercicio,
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
                                        ?: "",
                                    false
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
                modifier = Modifier.size(TreinoAlunoConstants.PROGRESS_INDICATOR_SIZE),
                strokeWidth = TreinoAlunoConstants.PROGRESS_STROKE_WIDTH,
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
                text = "Nenhum aluno encontrado",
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
    alunos: List<DataClassAlunoExercicio>,
    navController: NavController,
    alunoSelecionado: Int?,
    onSelecionarAluno: (Int?) -> Unit,
    onAlunoDeleted: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(
            items = alunos,
            key = { index, _ -> index }
        ) { index, aluno ->
            AlunoItem(
                thisContext = thisContext,
                dataClassAlunoExercicio = aluno,
                navController = navController,
                isSelected = index == alunoSelecionado,
                onSelect = { onSelecionarAluno(index) },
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
    dataClassAlunoExercicio: DataClassAlunoExercicio,
    navController: NavController,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDeleteSuccess: (() -> Unit)? = null
) {
    var lastClickTime by remember { mutableStateOf(0L) }

    fun handleSingleClick() {
        onSelect()
    }

    fun handleDoubleClick() {
        val username = dataClassAlunoExercicio.username ?: return
        val academia = dataClassAlunoExercicio.academia ?: return

        try {
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.set("selectedAlunoUsername", username)

            if (username.isNotEmpty() && academia.isNotEmpty()) {
                navController.navigate(
                    "${TreinoAlunoRoutes.FORM_EXERCICIO}" +
                            "?academia=$academia" +
                            "&codigo=${dataClassAlunoExercicio.exercicio}" +
                            "&isPermission=0"
                )
            }
        } catch (e: Exception) {
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(225.dp)
            .padding(5.dp)
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) ColorScaffoldSelect else Color.Transparent,
                shape = RoundedCornerShape(TreinoAlunoConstants.CARD_CORNER_RADIUS)
            )
            .combinedClickable(
                onClick = {
                    val currentTime = System.currentTimeMillis()
                    if (currentTime - lastClickTime < TreinoAlunoConstants.DOUBLE_CLICK_DELAY) {
                        handleDoubleClick()
                    } else {
                        handleSingleClick()
                    }
                    lastClickTime = currentTime
                }
            ),
        shape = RoundedCornerShape(TreinoAlunoConstants.CARD_CORNER_RADIUS),
        elevation = CardDefaults.cardElevation(
            defaultElevation = TreinoAlunoConstants.CARD_ELEVATION
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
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
                    .height(20.dp),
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
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Column(modifier = Modifier.weight(0.7f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = " " + dataClassAlunoExercicio.exercicio ?: "",
                            maxLines = 1,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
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
        Spacer(modifier = Modifier.height(4.dp))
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
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Observações",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = dataClassAlunoExercicio.obs ?: "Nenhuma observação",
                    fontSize = 14.sp,
                    maxLines = 2
                )
            }
        }
    }
}

