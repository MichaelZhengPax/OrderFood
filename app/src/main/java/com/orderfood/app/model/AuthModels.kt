package com.orderfood.app.model

data class User(
    val id: Long,
    val username: String,
    val displayName: String
)

sealed interface AuthResult {
    data class Success(val user: User) : AuthResult
    data object DuplicateUser : AuthResult
    data object UserNotFound : AuthResult
    data object InvalidPassword : AuthResult
}
