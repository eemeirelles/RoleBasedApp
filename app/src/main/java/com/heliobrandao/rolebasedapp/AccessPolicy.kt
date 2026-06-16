package com.heliobrandao.rolebasedapp

object AccessPolicy {
    // Definição dos tipos de usuários [cite: 18, 19]
    const val ROLE_ADMIN = "Administrador"
    const val ROLE_MANAGER = "Gerente"
    const val ROLE_USER = "Usuário"

    // Administrador pode acessar todas as funcionalidades [cite: 32]
    fun canManageUsers(role: String): Boolean = role == ROLE_ADMIN

    // Gerente pode acessar funções de gestão, mas não criar usuários [cite: 32]
    fun canManageData(role: String): Boolean = role == ROLE_ADMIN || role == ROLE_MANAGER
}