package com.cineplus.cineplusproject.repository

import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import com.cineplus.cineplusproject.data.SupabaseClientInstance
import io.github.jan.supabase.gotrue.user.UserSession

object AutenticacionRepository {

    private val client = SupabaseClientInstance.client

    suspend fun iniciarSesion(email: String, password: String): Result<UserSession> {
        return try {
            client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val sesion = obtenerSesionActual()
                ?: throw Exception("No se pudo obtener la sesión del usuario")
            Result.success(sesion)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrar(email: String, password: String): Result<Unit> {
        return try {
            client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cerrarSesion(): Result<Unit> {
        return try {
            client.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun obtenerSesionActual() = client.auth.currentSessionOrNull()

    fun obtenerUsuarioActual() = client.auth.currentUserOrNull()

    fun obtenerIdUsuarioActual():String? = client.auth.currentUserOrNull()?.id
}
