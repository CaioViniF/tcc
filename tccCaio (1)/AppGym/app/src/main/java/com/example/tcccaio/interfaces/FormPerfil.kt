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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.tcccaio.Componente.CaixaDeTexto
import com.example.tcccaio.R
import com.example.tcccaio.dataBase.DatabaseSqlLite
import com.example.tcccaio.dataClass.DataClassPerfil
import com.example.tcccaio.dialogs.ShowMessageBox
import com.example.tcccaio.ui.theme.CaptionPrimaryColor
import com.example.tcccaio.ui.theme.MarketBackgroundColor
import com.example.tcccaio.ui.theme.MarketDisabledColor
import com.example.tcccaio.ui.theme.MarketErrorColor
import com.example.tcccaio.ui.theme.MarketFocusColor
import com.example.tcccaio.ui.theme.MarketOnPrimaryColor
import com.example.tcccaio.ui.theme.MarketOnSurfaceColor
import com.example.tcccaio.ui.theme.MarketPrimaryColor
import com.example.tcccaio.ui.theme.MarketSurfaceColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPerfil(
    thisContext: Context,
    navController: NavHostController,
    username: String = ""
) {
    var password by remember { mutableStateOf("BOLA") }
    var academia by remember { mutableStateOf("") }
    var dthsstatus by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(1) }

    var passwordVisibility by remember { mutableStateOf(false) }
    var inclusionDate by remember {
        mutableStateOf(
            LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        )
    }

    val dataBase = DatabaseSqlLite(thisContext, null)
    var isLoading by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(dataBase.existPerfilUsername(username)) }
    var showMessage by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    dataBase.existPerfilUsername(username)

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val isFormValid = username.isNotBlank() && password.isNotBlank()
    val commonContainerColor = MarketPrimaryColor
    val commonContentColor = MarketOnPrimaryColor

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

    LaunchedEffect(username) {
        if (isEditing) {
            try {
                val perfil = withContext(Dispatchers.IO) {
                    loadProfileData(thisContext, username)
                }
                perfil?.let { loadedProfile ->
                    password = loadedProfile.password ?: ""
                    academia = loadedProfile.academia ?: "0000000019"
                    tipo = (loadedProfile.tipo ?: "1").toInt()
                    inclusionDate = loadedProfile.dthrinclusao ?: LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                }
            } catch (e: Exception) {
                showMessage = true
                isError = true
                message = "Erro ao carregar dados do perfil: ${e.message}"
            }
        }
    }

    fun saveProfile() {
        isLoading = true
        focusManager.clearFocus()

        coroutineScope.launch {
            try {
                val dataClassPerfil = DataClassPerfil(
                    username = username,
                    password = password.trim(),
                    academia = academia,
                    tipo = tipo.toString(),
                    dthrstatus = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    dthrinclusao = if (!isEditing) {
                        LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    } else {
                        inclusionDate
                    },
                    dthralteracao = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                )
                val database = DatabaseSqlLite(thisContext, null)
                val result = database.onInsertOrUpdatePerfil(dataClassPerfil)
                when {
                    result > 0 -> {
                        isLoading = false
                        showMessage = true
                        isError = false
                        message =
                            if (isEditing) "Perfil atualizado com sucesso!" else "Perfil cadastrado com sucesso!"
                    }

                    result == -1L -> {
                        isLoading = false
                        showMessage = true
                        isError = true
                        message = "Erro ao salvar os dados no banco de dados."
                    }

                    else -> {
                        isLoading = false
                        showMessage = true
                        isError = true
                        message = "Resultado inesperado na operação."
                    }
                }
            } catch (e: Exception) {
                isLoading = false
                showMessage = true
                isError = true
                message = when (e) {
                    is Exception -> "Erro de banco: ${e.message}"
                    else -> "Erro inesperado: ${e.message ?: "Contate o suporte"}"
                }
            }
        }
    }

    fun onCancelClick() {
        navController.popBackStack()
    }

    fun onSaveClick() {
        saveProfile()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = commonContainerColor,
                    titleContentColor = commonContentColor,
                    navigationIconContentColor = commonContentColor,
                    actionIconContentColor = commonContentColor
                ),
                title = {
                    TopAppBarContent(
                        isEditing = isEditing,
                        navController = navController,
                        contentColor = commonContentColor
                    )
                }
            )
        },
        containerColor = MarketBackgroundColor
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Informações do Perfil",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = CaptionPrimaryColor,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                CaixaDeTexto(
                    value = username,
                    onValueChange = {},
                    label = "Usuário ( CPF-MF )*",
                    placeholder = "",
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    focusedBorderColor = MarketFocusColor,
                    unfocusedBorderColor = MarketPrimaryColor.copy(alpha = 0.5f)
                )

                CaixaDeTexto(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    label = "Senha*",
                    maxLines = 1,
                    enabled = true,
                    visualTransformation = if (passwordVisibility) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val icon: Painter = if (passwordVisibility) {
                            painterResource(id = R.drawable.baseline_visibility_24)
                        } else {
                            painterResource(id = R.drawable.baseline_visibility_off_24)
                        }
                        IconButton(onClick = { passwordVisibility = !passwordVisibility }) {
                            Icon(
                                painter = icon,
                                contentDescription = "Alternar Visibilidade da Senha"
                            )
                        }
                    },
                    focusedBorderColor = MarketFocusColor,
                    unfocusedBorderColor = MarketPrimaryColor.copy(alpha = 0.5f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(16.dp)
                )
                {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Selecione seu tipo Usuário:",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        TipoUsuario(
                            onTipoSelecionado = { novoTipo ->
                                tipo = novoTipo
                            },
                            enabled = !isEditing
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onCancelClick() },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .height(48.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MarketErrorColor
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Cancelar",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Cancelar",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = { onSaveClick() },
                        enabled = isFormValid && !isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MarketPrimaryColor,
                            contentColor = MarketOnPrimaryColor,
                            disabledContainerColor = MarketDisabledColor,
                            disabledContentColor = MarketOnSurfaceColor.copy(alpha = 0.5f)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MarketOnPrimaryColor
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Salvar",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEditing) "Atualizar" else "Salvar",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                LoadingOverlay()
            }
        }
    }
}

@Composable
private fun LoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = MarketSurfaceColor
            ),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    color = MarketPrimaryColor,
                    strokeWidth = 3.dp
                )
                Text(
                    text = "Salvando...",
                    color = MarketOnSurfaceColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun TopAppBarContent(
    isEditing: Boolean,
    navController: NavHostController,
    contentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Voltar",
            tint = contentColor,
            modifier = Modifier
                .size(24.dp)
                .clickable { navController.popBackStack() }
        )

        Text(
            text = if (isEditing) "Editar Perfil" else "Cadastrar Perfil",
            fontSize = 18.sp,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )

        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "Menu",
            tint = contentColor,
            modifier = Modifier
                .size(24.dp)
                .clickable { }
        )
    }
}

private suspend fun loadProfileData(context: Context, codigo: String): DataClassPerfil? {
    var database: DatabaseSqlLite? = null
    var cursor: android.database.Cursor? = null

    return try {
        database = DatabaseSqlLite(context.applicationContext, null)
        cursor = database.readRecordsPerfil(codigo)

        if (cursor != null && cursor.count == 1) {
            cursor.moveToFirst()
            DataClassPerfil(
                password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                dthrstatus = cursor.getString(cursor.getColumnIndexOrThrow("dthrstatus")),
                dthrinclusao = cursor.getString(cursor.getColumnIndexOrThrow("dthrinclusao"))
            )
        } else {
            null
        }
    } catch (ex: Exception) {
        null
    } finally {
        cursor?.close()
        database?.close()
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
