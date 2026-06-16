package com.heliobrandao.rolebasedapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// --- TELA DE LOGIN --- [cite: 12]
@Composable
fun LoginScreen(db: AppDatabase, onLoginSuccess: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // A mágica acontece aqui na Column:
    Column(
        modifier = Modifier
            .fillMaxSize() // 1. Faz a coluna ocupar a tela toda
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, // 2. Centraliza na horizontal
        verticalArrangement = Arrangement.Center            // 3. Centraliza na vertical
    ) {
        Text("Login", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nome de usuário", fontSize = 18.sp) },
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 20.sp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            coroutineScope.launch {
                val user = db.userDao().getUserByUsername(username)
                if (user != null) {
                    onLoginSuccess(user.role)
                } else {
                    Toast.makeText(context, "Usuário não encontrado", Toast.LENGTH_SHORT).show()
                }
            }
        }) {
            Text("Entrar", fontSize = 20.sp)
        }
    }
}

// --- TELA DASHBOARD (Com Controle de Acesso) --- [cite: 51]
@Composable
fun DashboardScreen(userRole: String, onNavigateToRegister: () -> Unit) {
    val context = LocalContext.current

    Column(modifier = Modifier
        .fillMaxSize() // 1. Faz a coluna ocupar a tela toda
        .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, // 2. Centraliza na horizontal
        verticalArrangement = Arrangement.Center            // 3. Centraliza na vertical
    ) {
        Text("Dashboard", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Seu papel: $userRole", fontSize = 20.sp)
        Spacer(modifier = Modifier.height(24.dp))

        // Verifica o role do usuário para liberar acesso [cite: 56]
        Button(onClick = {
            if (AccessPolicy.canManageUsers(userRole)) {
                onNavigateToRegister()
            } else {
                // Mensagem informativa quando não tem permissão [cite: 48, 49]
                Toast.makeText(context, "Acesso Negado: Apenas Administradores.", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("Gestão de Usuários (Admin)", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            if (AccessPolicy.canManageData(userRole)) {
                Toast.makeText(context, "Acesso Liberado aos Dados!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Acesso Negado: Fale com um Gerente.", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("Gestão de Dados (Admin/Gerente)", fontSize = 16.sp)
        }
    }
}

// --- TELA DE CADASTRO (Apenas Admin) --- [cite: 24, 54, 55]
@Composable
fun RegisterScreen(db: AppDatabase, onUserRegistered: () -> Unit) {
    var newUsername by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(AccessPolicy.ROLE_USER) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(modifier = Modifier
        .fillMaxSize() // 1. Faz a coluna ocupar a tela toda
        .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, // 2. Centraliza na horizontal
        verticalArrangement = Arrangement.Center            // 3. Centraliza na vertical
    ) {
        Text("Cadastro de Novo Usuário", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = newUsername,
            onValueChange = { newUsername = it },
            label = { Text("Nome do novo usuário", fontSize = 18.sp) },
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 20.sp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Simulação simples de seleção de Role
        Text("Papel selecionado: $selectedRole")
        Spacer(modifier = Modifier.height(24.dp))
        Row {
            Button(onClick = { selectedRole = AccessPolicy.ROLE_ADMIN }) { Text("Admin") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { selectedRole = AccessPolicy.ROLE_MANAGER }) { Text("Gerente") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { selectedRole = AccessPolicy.ROLE_USER }) { Text("Usuário") }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            coroutineScope.launch {
                // Garante que o usuário tenha um role atribuído [cite: 25]
                val newUser = User(username = newUsername, passwordHash = "123", role = selectedRole)
                db.userDao().insert(newUser)
                Toast.makeText(context, "Usuário salvo com sucesso!", Toast.LENGTH_SHORT).show()
                onUserRegistered()
            }
        }) {
            Text("Salvar Usuário", fontSize = 18.sp)
        }
    }
}