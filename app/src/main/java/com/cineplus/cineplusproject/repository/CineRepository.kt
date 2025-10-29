package com.cineplus.cineplusproject.repository

import com.cineplus.cineplusproject.data.SupabaseClientInstance
import com.cineplus.cineplusproject.models.Cine
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CineRepository {

    private val client = SupabaseClientInstance.client

    suspend fun obtenerTodosLosCines(): Result<List<Cine>> {
        return withContext(Dispatchers.IO) {
            try {
                val cines = client.from("Cine")
                    .select()
                    .decodeList<Cine>()

                Result.success(cines)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(e)
            }
        }
    }

    suspend fun obtenerCinePorId(idCine: Int): Result<Cine?> {
        return withContext(Dispatchers.IO) {
            try {
                val cine = client.from("Cine")
                    .select {
                        filter {
                            eq("id", idCine)
                        }
                    }
                    .decodeSingleOrNull<Cine>()

                Result.success(cine)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(e)
            }
        }
    }
}