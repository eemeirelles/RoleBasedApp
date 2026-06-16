package com.heliobrandao.rolebasedapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inicializa o banco de dados
        val db = AppDatabase.getDatabase(this)

        // 2. Coroutine para inserir o Admin rodando em segundo plano (IO)
        lifecycleScope.launch(Dispatchers.IO) {
            // Verifica se o admin já existe buscando pelo nome de usuário
            val adminExistente = db.userDao().getUserByUsername("admin")

            // Se não existir (for null), nós o criamos
            if (adminExistente == null) {
                val usuarioAdmin = User(
                    username = "admin",
                    passwordHash = "senha123", // Em um app real, isso seria criptografado
                    role = AccessPolicy.ROLE_ADMIN
                )
                db.userDao().insert(usuarioAdmin)
            }
        }

        // 3. Carrega as telas do Compose
        setContent {
            AppNavigation(db = db)
        }
    }
}

@Composable
fun AppNavigation(db: AppDatabase) {
    val navController = rememberNavController()

    // O NavHost controla qual tela está sendo exibida no momento
    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(db = db, onLoginSuccess = { role ->
                // Passa o role na rota para o Dashboard
                navController.navigate("dashboard/$role")
            })
        }

        // Rota que recebe o parâmetro 'role'
        composable("dashboard/{role}") { backStackEntry ->
            val userRole = backStackEntry.arguments?.getString("role") ?: "Usuário"

            DashboardScreen(
                userRole = userRole,
                onNavigateToRegister = { navController.navigate("register") }
            )
        }

        composable("register") {
            RegisterScreen(db = db, onUserRegistered = {
                // Volta para o Dashboard após salvar
                navController.popBackStack()
            })
        }
    }
}