package com.example.tcccaio.Interfaces

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.tcccaio.R
import com.example.tcccaio.ui.theme.ColorScaffoldTopAppBar
import com.example.tcccaio.ui.theme.MarketPrimaryColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun About(
    thisContext: Context, navController: NavController
) {
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ColorScaffoldTopAppBar
                ),
                title = {
                    TopAppBarContent(
                        navController = navController
                    )
                }
            )
        }

    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ícone do App
            Icon(
                painter = painterResource(id = R.drawable.ic_launcher_foreground), // Altere para seu ícone
                contentDescription = "Logo do App",
                modifier = Modifier
                    .padding(vertical = 32.dp)
                    .height(100.dp),
                tint = MarketPrimaryColor
            )

            // Nome do App
            Text(
                text = "FocusFit",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MarketPrimaryColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Versão
            Text(
                text = "Versão 1.0.0",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Card com informações
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Descrição",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Este aplicativo foi desenvolvido para gerenciamento de academias, " +
                                "permitindo o controle de alunos, treinos e exercícios de forma " +
                                "eficiente e organizada.",
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Funcionalidades Principais:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column {
                        FeatureItem("• Gerenciamento de alunos")
                        FeatureItem("• Controle de treinos personalizados")
                        FeatureItem("• Cadastro de exercícios")
                        FeatureItem("• Acompanhamento de progresso")
                        FeatureItem("• Interface intuitiva")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Desenvolvido por:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Caio Vinicius Ferreira",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = "Análise e Desenvolvimento de Sistema",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Contato:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "caiovini06@gmail.com",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "© ${
                            LocalDate.now()
                                .format(DateTimeFormatter.ofPattern("yyyy", Locale("pt", "BR")))
                        } Todos os direitos reservados",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botões de ação
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Políticas e Termos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MarketPrimaryColor,
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable {
                            // Navegar para termos de uso
                            navController.navigate("terms")
                        }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Política de Privacidade",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MarketPrimaryColor,
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable {
                            // Navegar para política de privacidade
                            navController.navigate("privacy")
                        }
                )
            }
        }
    }
}

@Composable
fun FeatureItem(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}


@Composable
private fun TopAppBarContent(
    navController: NavController,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Ícone da esquerda - voltar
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
            text = "App - About",
            fontSize = 18.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )
    }
}
