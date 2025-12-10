package com.example.tcccaio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tcccaio.Interfaces.About
import com.example.tcccaio.Interfaces.Login
import com.example.tcccaio.Interfaces.ShowAluno
import com.example.tcccaio.Interfaces.ShowExercicio
import com.example.tcccaio.Interfaces.ShowTreinoAluno
import com.example.tcccaio.dataClass.SelecaoExercicioViewModel
import com.example.tcccaio.interfaces.FormAluno
import com.example.tcccaio.interfaces.FormAlunoExercicio
import com.example.tcccaio.interfaces.FormExercicio
import com.example.tcccaio.interfaces.FormPerfil
import com.example.tcccaio.interfaces.FormTreino
import com.example.tcccaio.ui.theme.TccCaioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TccCaioTheme {
                val navController = rememberNavController()
                TccCaioApp(navController)
            }
        }
    }

    @Composable
    fun TccCaioApp(navController: NavHostController = rememberNavController()) {
        val navController = rememberNavController()
        NavHost(
            navController = navController, startDestination = "Login"
        ) {
            // Login
            composable(route = "Login") {
                Login(this@MainActivity, navController)
            }
            // Perfil
            composable(
                route = "FormPerfil?username={username}",
                arguments = listOf(
                    navArgument("username") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    }
                )
            ) { backStackEntry ->
                val username = backStackEntry.arguments?.getString("username") ?: ""
                FormPerfil(
                    this@MainActivity,
                    navController = navController,
                    username = username
                )
            }
            // About
            composable(route = "About") {
                About(this@MainActivity, navController)
            }

            // Exercicio
            composable(
                route = "ShowExercicio?academia={academia}&username={username}",
                arguments = listOf(
                    navArgument("academia") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("username") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    }

                )
            ) { backStackEntry ->
                val academia = backStackEntry.arguments?.getString("academia") ?: ""
                val username = backStackEntry.arguments?.getString("username") ?: ""
                val selecaoViewModel: SelecaoExercicioViewModel =
                    viewModel(key = "selecao_Exercicio_shared")
                ShowExercicio(
                    this@MainActivity,
                    navController = navController,
                    selecaoViewModel = selecaoViewModel,
                    academia = academia,
                    username = username
                )
            }

            composable(
                route = "FormExercicio?academia={academia}&codigo={codigo}&isPermission={isPermission}",
                arguments = listOf(
                    navArgument("academia") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("codigo") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("isPermission") {
                        type = NavType.StringType
                        defaultValue = "0"
                        nullable = false
                    }

                )
            ) { backStackEntry ->
                val academia = backStackEntry.arguments?.getString("academia") ?: ""
                val codigo = backStackEntry.arguments?.getString("codigo") ?: ""
                val isPermission = backStackEntry.arguments?.getString("isPermission") ?: "0"
                FormExercicio(
                    this@MainActivity,
                    navController = navController,
                    academia = academia,
                    codigo = codigo,
                    isPermission = isPermission
                )
            }

            // Aluno
            composable(
                route = "ShowAluno?academia={academia}&username={username}",
                arguments = listOf(
                    navArgument("academia") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("username") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    }


                )
            ) { backStackEntry ->
                val academia = backStackEntry.arguments?.getString("academia") ?: ""
                val username = backStackEntry.arguments?.getString("username") ?: ""
                ShowAluno(
                    this@MainActivity,
                    navController = navController,
                    academia = academia,
                    username = username
                )
            }


            composable(
                route = "FormAluno?academia={academia}&username={username}&isPermission={isPermission}",
                arguments = listOf(
                    navArgument("academia") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("username") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("isPermission") {
                        type = NavType.StringType
                        defaultValue = "0"
                        nullable = false
                    }

                )
            ) { backStackEntry ->
                val academia = backStackEntry.arguments?.getString("academia") ?: ""
                val username = backStackEntry.arguments?.getString("username") ?: ""
                val isPermission = backStackEntry.arguments?.getString("isPermission") ?: "0"
                FormAluno(
                    this@MainActivity,
                    navController = navController,
                    academia = academia,
                    username = username,
                    isPermission = isPermission
                )
            }
            // Aluno-Exercicio
            composable(
                route = "FormAlunoExercicio?academia={academia}&username={username}&exercicio={exercicio}",
                arguments = listOf(
                    navArgument("academia") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("username") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("exercicio") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    }
                )
            ) { backStackEntry ->
                val academia = backStackEntry.arguments?.getString("academia") ?: ""
                val username = backStackEntry.arguments?.getString("username") ?: ""
                val exercicio = backStackEntry.arguments?.getString("exercicio") ?: ""
                FormAlunoExercicio(
                    this@MainActivity,
                    navController = navController,
                    academia = academia,
                    username = username,
                    exercicio = exercicio
                )
            }
            // Treino
            composable(
                route = "FormTreino?academia={academia}&username={username}",
                arguments = listOf(
                    navArgument("academia") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("username") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    }

                )
            ) { backStackEntry ->
                val academia = backStackEntry.arguments?.getString("academia") ?: ""
                val username = backStackEntry.arguments?.getString("username") ?: ""
                FormTreino(
                    this@MainActivity,
                    navController = navController,
                    academia = academia,
                    username = username
                )
            }
            // Treino
            composable(
                route = "ShowTreinoAluno?academia={academia}&username={username}",
                arguments = listOf(
                    navArgument("academia") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    },
                    navArgument("username") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = false
                    }

                )
            ) { backStackEntry ->
                val academia = backStackEntry.arguments?.getString("academia") ?: ""
                val username = backStackEntry.arguments?.getString("username") ?: ""
                ShowTreinoAluno(
                    this@MainActivity,
                    navController = navController,
                    academia = academia,
                    username = username
                )
            }

        }
    }
}
