package com.cineplus.cineplusproject.repository

import com.cineplus.cineplusproject.data.SupabaseClientInstance
import com.cineplus.cineplusproject.models.Cliente
import io.github.jan.supabase.postgrest.from
import java.text.SimpleDateFormat
import java.util.Locale

object ClienteRepository {

    private val cliente = SupabaseClientInstance.client
    //private val formatoFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    suspend fun  obtenerClienteXid(authId: String): Result<Cliente> {
        return try {
            val respuesta = cliente.from("Cliente")
                .select {
                    filter {
                        eq("auth_id", authId)
                    }
                }
                .decodeSingleOrNull<Cliente>()

            if (respuesta == null) {
                return Result.failure(Exception("No se encontró cliente con el auth_id proporcionado"))
            }

            Result.success(respuesta)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun obtenerNombreCineFavorito(idCine: Int?): Result<String> {
        if (idCine == null) {
            return Result.success("No especificado")
        }

        return try {
            val respuesta = cliente.from("Cine")
                .select{
                    filter {
                        eq("id", idCine)
                    }
                }
                .decodeSingleOrNull<Map<String, Any?>>()

            val nombre = respuesta?.get("nombre") as? String ?: "No especificado"
            Result.success(nombre)
        } catch (e: Exception) {
            Result.success("No especificado")
        }
    }
}