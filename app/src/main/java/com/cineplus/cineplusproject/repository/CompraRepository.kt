package com.cineplus.cineplusproject.repository

import android.util.Log
import com.cineplus.cineplusproject.data.SupabaseClientInstance
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable


@Serializable
data class CompraConDetalles(
    val compra: CompraSimple,
    val pelicula: PeliculaSimple,
    val cine: CineSimple,
    val funcion: FuncionSimple,
    val asientos: List<String>,
    val detallesEntrada: List<DetalleEntradaConTipo>
)

@Serializable
data class DetalleEntradaConTipo(
    val tipoEntrada: String,
    val cantidad: Int,
    val subtotal: Double
)

///////////////////////////////////////////////////////

@Serializable
data class CompraSimple(
    val id: Int,
    val idCliente: Int,
    val idFuncion: Int?,
    val dni: String,
    val nombreTitular: String,
    val fechaCompra: String,
    val total: Double?
)

@Serializable
data class PeliculaSimple(
    val id: Int,
    val titulo: String,
    val sinopsis: String?,
    val idioma: String,
    val formato: String?,
    val portada: String?,
    val estadoCartelera: String
)

@Serializable
data class CineSimple(
    val id: Int,
    val nombre: String,
    val direccion: String,
    val latitud: Double?,
    val longitud: Double?
)

@Serializable
data class FuncionSimple(
    val id: Int,
    val idPelicula: Int,
    val idCine: Int,
    val fecha: String,
    val hora: String,
    val sala: String?,
    val formatoFuncion: String?,
    val idiomaFuncion: String
)

@Serializable
private data class AsientoCompraSimple(
    val id: Int,
    val idCompra: Int,
    val idAsientoFuncion: Int
)

@Serializable
private data class AsientoFuncionSimple(
    val id: Int,
    val asiento: String
)

@Serializable
private data class DetalleEntradaSimple(
    val id: Int,
    val idCompra: Int,
    val idTipoEntrada: Int,
    val cantidad: Int,
    val subtotal: Double
)

@Serializable
private data class TipoEntradaSimple(
    val id: Int,
    val nombre: String
)

object CompraRepository {

    private val client = SupabaseClientInstance.client

    suspend fun obtenerComprasXCliente(idCliente: Int): Result<List<CompraConDetalles>> {
        return withContext(Dispatchers.IO) {
            try {
                //Obtener compras del cliente
                val compras = client.from("CompraEntrada")
                    .select {
                        filter {
                            eq("idCliente", idCliente)
                        }
                    }
                    .decodeList<CompraSimple>()

                val comprasConDetalles = mutableListOf<CompraConDetalles>()

                for (compra in compras) {
                    try {
                        val idFuncion = compra.idFuncion
                        if (idFuncion == null) {
                            continue
                        }

                        //Obtener función
                        val funcion = client.from("Funcion")
                            .select {
                                filter {
                                    eq("id", idFuncion)
                                }
                            }
                            .decodeSingle<FuncionSimple>()

                        //Obtener película
                        val pelicula = client.from("Pelicula")
                            .select {
                                filter {
                                    eq("id", funcion.idPelicula)
                                }
                            }
                            .decodeSingle<PeliculaSimple>()


                        //Obtener cine
                        val cine = client.from("Cine")
                            .select {
                                filter {
                                    eq("id", funcion.idCine)
                                }
                            }
                            .decodeSingle<CineSimple>()

                        //Obtener asientos
                        val asientosCompra = client.from("AsientoCompra")
                            .select {
                                filter {
                                    eq("idCompra", compra.id)
                                }
                            }
                            .decodeList<AsientoCompraSimple>()

                        val asientos = mutableListOf<String>()
                        for (asientoCompra in asientosCompra) {
                            try {
                                val asientoFuncion = client.from("AsientoFuncion")
                                    .select {
                                        filter {
                                            eq("id", asientoCompra.idAsientoFuncion)
                                        }
                                    }
                                    .decodeSingle<AsientoFuncionSimple>()
                                asientos.add(asientoFuncion.asiento)
                            } catch (e: Exception) {
                            }
                        }


                        //Obtener detalles entrada con tipos
                        val detalles = client.from("DetalleEntrada")
                            .select {
                                filter {
                                    eq("idCompra", compra.id)
                                }
                            }
                            .decodeList<DetalleEntradaSimple>()

                        val detallesConTipo = mutableListOf<DetalleEntradaConTipo>()
                        for (detalle in detalles) {
                            try {
                                val tipoEntrada = client.from("TipoEntrada")
                                    .select {
                                        filter {
                                            eq("id", detalle.idTipoEntrada)
                                        }
                                    }
                                    .decodeSingle<TipoEntradaSimple>()

                                detallesConTipo.add(
                                    DetalleEntradaConTipo(
                                        tipoEntrada = tipoEntrada.nombre,
                                        cantidad = detalle.cantidad,
                                        subtotal = detalle.subtotal
                                    )
                                )
                            } catch (e: Exception) {
                                detallesConTipo.add(
                                    DetalleEntradaConTipo(
                                        tipoEntrada = "Entrada",
                                        cantidad = detalle.cantidad,
                                        subtotal = detalle.subtotal
                                    )
                                )
                            }
                        }

                        // Agregar la compra completa
                        comprasConDetalles.add(
                            CompraConDetalles(
                                compra = compra,
                                pelicula = pelicula,
                                cine = cine,
                                funcion = funcion,
                                asientos = asientos,
                                detallesEntrada = detallesConTipo
                            )
                        )


                    } catch (e: Exception) {
                    }
                }

                Result.success(comprasConDetalles)

            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}