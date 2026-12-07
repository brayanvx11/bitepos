package com.example.bitepos.data.firebase

import com.example.bitepos.data.model.EstadoOrden
import com.example.bitepos.data.model.ItemOrden
import com.example.bitepos.data.model.MetodoPago
import com.example.bitepos.data.model.Modificador
import com.example.bitepos.data.model.ModificadorSnapshot
import com.example.bitepos.data.model.Negocio
import com.example.bitepos.data.model.Orden
import com.example.bitepos.data.model.Producto
import com.example.bitepos.data.model.ReporteVentas
import com.example.bitepos.data.model.Rol
import com.example.bitepos.data.model.TipoConsumo
import com.example.bitepos.data.model.UserSession
import com.example.bitepos.data.repository.AuthRepository
import com.example.bitepos.data.repository.MenuRepository
import com.example.bitepos.data.repository.OrdenRepository
import com.example.bitepos.data.repository.ReporteRepository
import com.example.bitepos.util.DateUtils
import com.example.bitepos.util.OrderMetricsHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class FirestoreAuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    private val _currentSession = MutableStateFlow<UserSession?>(null)
    override val currentSession: StateFlow<UserSession?> = _currentSession.asStateFlow()

    override suspend fun registrarNegocio(
        nombreNegocio: String,
        adminEmail: String,
        adminPassword: String,
        cocinaPin: String
    ): Result<UserSession> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(adminEmail.trim(), adminPassword).await()
            val userId = authResult.user?.uid ?: throw Exception("Error al crear usuario en Firebase Auth")

            val negocioId = "negocio_" + UUID.randomUUID().toString().take(8)
            val negocioData = hashMapOf(
                "id" to negocioId,
                "nombre" to nombreNegocio.trim(),
                "adminEmail" to adminEmail.trim().lowercase(),
                "cocinaPin" to cocinaPin.trim(),
                "adminUserId" to userId,
                "fechaCreacion" to System.currentTimeMillis()
            )

            // Guardar documento del negocio
            firestore.collection("negocios").document(negocioId).set(negocioData).await()

            // Guardar índice de usuario a negocio
            firestore.collection("usuarios").document(userId).set(
                hashMapOf(
                    "userId" to userId,
                    "negocioId" to negocioId,
                    "nombreNegocio" to nombreNegocio.trim(),
                    "email" to adminEmail.trim().lowercase(),
                    "rol" to Rol.ADMIN.name
                )
            ).await()

            // Sembrar catálogo inicial para el nuevo negocio
            try {
                val batch = firestore.batch()
                val prodCollection = firestore.collection("negocios").document(negocioId).collection("productos")
                val modCollection = firestore.collection("negocios").document(negocioId).collection("modificadores")

                val defaultMods = listOf(
                    "Sin cebolla" to 0.0,
                    "Sin pepinillos" to 0.0,
                    "Extra tocino" to 25.0,
                    "Extra queso cheddar" to 18.0,
                    "Papas grandes" to 20.0,
                    "Término bien cocido" to 0.0
                )
                for ((mNombre, mPrecio) in defaultMods) {
                    val modRef = modCollection.document()
                    batch.set(modRef, hashMapOf(
                        "id" to modRef.id,
                        "negocioId" to negocioId,
                        "nombre" to mNombre,
                        "precioExtra" to mPrecio
                    ))
                }

                val defaultProds = listOf(
                    hashMapOf(
                        "nombre" to "Hamburguesa Clásica",
                        "descripcion" to "150g de carne de res, lechuga, jitomate, cebolla morada y aderezo especial",
                        "precio" to 115.0,
                        "categoria" to "Hamburguesas",
                        "activo" to true,
                        "modificadoresDisponibles" to listOf("Sin cebolla", "Sin pepinillos", "Extra tocino", "Extra queso cheddar", "Término bien cocido")
                    ),
                    hashMapOf(
                        "nombre" to "Doble Tocino & Cheddar",
                        "descripcion" to "Doble carne (300g), doble cheddar fundido y tiras de tocino crujiente",
                        "precio" to 165.0,
                        "categoria" to "Hamburguesas",
                        "activo" to true,
                        "modificadoresDisponibles" to listOf("Sin cebolla", "Sin pepinillos", "Extra tocino", "Extra queso cheddar")
                    ),
                    hashMapOf(
                        "nombre" to "Papas a la Francesa Clásicas",
                        "descripcion" to "Papas corte recto doradas y sazonadas con sal de mar",
                        "precio" to 45.0,
                        "categoria" to "Complementos",
                        "activo" to true,
                        "modificadoresDisponibles" to listOf("Papas grandes", "Extra queso cheddar")
                    ),
                    hashMapOf(
                        "nombre" to "Refresco 600ml",
                        "descripcion" to "Variedad de sabores bien frío",
                        "precio" to 35.0,
                        "categoria" to "Bebidas",
                        "activo" to true,
                        "modificadoresDisponibles" to emptyList<String>()
                    )
                )

                for (prodData in defaultProds) {
                    val pRef = prodCollection.document()
                    prodData["id"] = pRef.id
                    prodData["negocioId"] = negocioId
                    batch.set(pRef, prodData)
                }

                batch.commit().await()
            } catch (_: Exception) {
                // En caso de fallo en el sembrado inicial, continuar normalmente
            }

            val session = UserSession(
                userId = userId,
                negocioId = negocioId,
                nombreNegocio = nombreNegocio.trim(),
                email = adminEmail.trim().lowercase(),
                rol = Rol.ADMIN
            )
            _currentSession.value = session
            Result.success(session)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginAdmin(email: String, password: String): Result<UserSession> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val userId = authResult.user?.uid ?: throw Exception("Usuario no autenticado")

            val userDoc = firestore.collection("usuarios").document(userId).get().await()
            if (userDoc.exists()) {
                val negocioId = userDoc.getString("negocioId") ?: ""
                val nombreNegocio = userDoc.getString("nombreNegocio") ?: ""
                val rolStr = userDoc.getString("rol") ?: Rol.ADMIN.name
                val rol = runCatching { Rol.valueOf(rolStr) }.getOrDefault(Rol.ADMIN)

                val session = UserSession(
                    userId = userId,
                    negocioId = negocioId,
                    nombreNegocio = nombreNegocio,
                    email = email.trim(),
                    rol = rol
                )
                _currentSession.value = session
                Result.success(session)
            } else {
                Result.failure(Exception("Perfil de negocio no encontrado para este usuario."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginCocinero(codigoONegocioId: String, pin: String): Result<UserSession> {
        return try {
            val query = codigoONegocioId.trim()
            val pinTrim = pin.trim()

            // Buscar documento del negocio (por Document ID, por campo 'id' o por 'nombre')
            val docById = try {
                firestore.collection("negocios").document(query).get().await()
            } catch (e: Exception) {
                null
            }

            val doc = if (docById != null && docById.exists() && docById.getString("cocinaPin") == pinTrim) {
                docById
            } else {
                val snapById = firestore.collection("negocios")
                    .whereEqualTo("id", query)
                    .limit(1)
                    .get()
                    .await()
                val foundById = snapById.documents.firstOrNull()
                if (foundById != null && foundById.getString("cocinaPin") == pinTrim) {
                    foundById
                } else {
                    val snapByName = firestore.collection("negocios")
                        .whereEqualTo("nombre", query)
                        .limit(1)
                        .get()
                        .await()
                    val foundByName = snapByName.documents.firstOrNull()
                    if (foundByName != null && foundByName.getString("cocinaPin") == pinTrim) {
                        foundByName
                    } else {
                        null
                    }
                }
            }

            if (doc != null) {
                val negocioId = doc.getString("id") ?: doc.id
                val nombreNegocio = doc.getString("nombre") ?: "Cocina"

                val session = UserSession(
                    userId = "cocina_$negocioId",
                    negocioId = negocioId,
                    nombreNegocio = nombreNegocio,
                    email = "cocina@$negocioId.local",
                    rol = Rol.COCINERO
                )
                _currentSession.value = session
                Result.success(session)
            } else {
                Result.failure(Exception("PIN o identificador de negocio no válido."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cerrarSesion() {
        auth.signOut()
        _currentSession.value = null
    }
}

class FirestoreMenuRepository(
    private val firestore: FirebaseFirestore
) : MenuRepository {

    override fun getProductos(negocioId: String, soloActivos: Boolean): Flow<List<Producto>> = callbackFlow {
        val ref = firestore.collection("negocios").document(negocioId).collection("productos")
        val query = if (soloActivos) ref.whereEqualTo("activo", true) else ref

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                android.util.Log.e("FirestoreMenuRepo", "Error al obtener productos: ${error.message}", error)
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                Producto(
                    id = doc.id,
                    negocioId = negocioId,
                    nombre = doc.getString("nombre") ?: "",
                    descripcion = doc.getString("descripcion") ?: "",
                    precio = doc.getDouble("precio") ?: 0.0,
                    categoria = doc.getString("categoria") ?: "Hamburguesas",
                    activo = doc.getBoolean("activo") ?: true,
                    modificadoresDisponibles = (doc.get("modificadoresDisponibles") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                )
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    override suspend fun guardarProducto(producto: Producto): Result<Unit> {
        return try {
            val docRef = if (producto.id.isNotBlank()) {
                firestore.collection("negocios").document(producto.negocioId)
                    .collection("productos").document(producto.id)
            } else {
                firestore.collection("negocios").document(producto.negocioId)
                    .collection("productos").document()
            }

            val data = hashMapOf(
                "id" to docRef.id,
                "negocioId" to producto.negocioId,
                "nombre" to producto.nombre,
                "descripcion" to producto.descripcion,
                "precio" to producto.precio,
                "categoria" to producto.categoria,
                "activo" to producto.activo,
                "modificadoresDisponibles" to producto.modificadoresDisponibles
            )
            docRef.set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cambiarEstadoActivoProducto(negocioId: String, productoId: String, activo: Boolean): Result<Unit> {
        return try {
            firestore.collection("negocios").document(negocioId)
                .collection("productos").document(productoId)
                .update("activo", activo).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getModificadores(negocioId: String): Flow<List<Modificador>> = callbackFlow {
        val listener = firestore.collection("negocios").document(negocioId)
            .collection("modificadores")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("FirestoreMenuRepo", "Error al obtener modificadores: ${error.message}", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    Modificador(
                        id = doc.id,
                        negocioId = negocioId,
                        nombre = doc.getString("nombre") ?: "",
                        precioExtra = doc.getDouble("precioExtra") ?: 0.0
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun guardarModificador(modificador: Modificador): Result<Unit> {
        return try {
            val docRef = if (modificador.id.isNotBlank()) {
                firestore.collection("negocios").document(modificador.negocioId)
                    .collection("modificadores").document(modificador.id)
            } else {
                firestore.collection("negocios").document(modificador.negocioId)
                    .collection("modificadores").document()
            }
            val data = hashMapOf(
                "id" to docRef.id,
                "negocioId" to modificador.negocioId,
                "nombre" to modificador.nombre,
                "precioExtra" to modificador.precioExtra
            )
            docRef.set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class FirestoreOrdenRepository(
    private val firestore: FirebaseFirestore
) : OrdenRepository {

    override fun getOrdenesActivas(negocioId: String): Flow<List<Orden>> = callbackFlow {
        if (negocioId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = try {
            firestore.collection("negocios").document(negocioId)
                .collection("ordenes")
                .whereEqualTo("estado", EstadoOrden.ACTIVA.name)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("FirestoreOrdenRepo", "Error escuchando órdenes activas: ${error.message}", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = try {
                        snapshot?.documents?.mapNotNull { mapDocumentToOrden(it) }
                            ?.sortedBy { it.timestampCobro } ?: emptyList()
                    } catch (e: Exception) {
                        emptyList()
                    }
                    trySend(list)
                }
        } catch (e: Exception) {
            android.util.Log.e("FirestoreOrdenRepo", "Error configurando listener: ${e.message}", e)
            trySend(emptyList())
            null
        }
        awaitClose { listener?.remove() }
    }

    override fun getOrdenesDelDia(negocioId: String): Flow<List<Orden>> = callbackFlow {
        if (negocioId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val inicioDia = DateUtils.getInicioDelDia()
        val listener = try {
            firestore.collection("negocios").document(negocioId)
                .collection("ordenes")
                .whereGreaterThanOrEqualTo("timestampCobro", inicioDia)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("FirestoreOrdenRepo", "Error escuchando órdenes del día: ${error.message}", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = try {
                        snapshot?.documents?.mapNotNull { mapDocumentToOrden(it) } ?: emptyList()
                    } catch (e: Exception) {
                        emptyList()
                    }
                    trySend(list)
                }
        } catch (e: Exception) {
            android.util.Log.e("FirestoreOrdenRepo", "Error configurando listener del día: ${e.message}", e)
            trySend(emptyList())
            null
        }
        awaitClose { listener?.remove() }
    }

    override fun getProximoFolio(negocioId: String): Flow<Int> = callbackFlow {
        if (negocioId.isBlank()) {
            trySend(1)
            close()
            return@callbackFlow
        }
        val hoyStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val listener = try {
            firestore.collection("negocios").document(negocioId)
                .collection("metadatos").document("folio_diario")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(1)
                        return@addSnapshotListener
                    }
                    val fechaGuardada = snapshot?.getString("fecha") ?: ""
                    val ultimoFolio = snapshot?.getLong("ultimoFolio") ?: 0L
                    val proximo = if (fechaGuardada == hoyStr) (ultimoFolio + 1).toInt() else 1
                    trySend(proximo)
                }
        } catch (e: Exception) {
            trySend(1)
            null
        }
        awaitClose { listener?.remove() }
    }

    override suspend fun crearOrden(orden: Orden): Result<Orden> {
        return try {
            val negocioRef = firestore.collection("negocios").document(orden.negocioId)
            val hoyStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
            val folioDocRef = negocioRef.collection("metadatos").document("folio_diario")

            // Transacción atómica para obtener el consecutivo diario legible (#001, #002)
            val siguienteFolio = firestore.runTransaction { transaction ->
                val snapshot = transaction.get(folioDocRef)
                val fechaGuardada = snapshot.getString("fecha") ?: ""
                val ultimoFolio = snapshot.getLong("ultimoFolio") ?: 0L

                val nuevoFolio = if (fechaGuardada == hoyStr) {
                    ultimoFolio + 1
                } else {
                    1L
                }

                transaction.set(
                    folioDocRef,
                    hashMapOf("fecha" to hoyStr, "ultimoFolio" to nuevoFolio)
                )
                nuevoFolio.toInt()
            }.await()

            val ordenDocRef = negocioRef.collection("ordenes").document()
            val ordenFinal = orden.copy(
                id = ordenDocRef.id,
                folioDiario = siguienteFolio,
                estado = EstadoOrden.ACTIVA,
                timestampCobro = System.currentTimeMillis()
            )

            val itemsMap = ordenFinal.items.map { item ->
                hashMapOf(
                    "productoId" to item.productoId,
                    "nombreProductoSnapshot" to item.nombreProductoSnapshot,
                    "precioUnitarioSnapshot" to item.precioUnitarioSnapshot,
                    "cantidad" to item.cantidad,
                    "notasEspecificas" to item.notasEspecificas,
                    "modificadores" to item.modificadores.map { mod ->
                        hashMapOf("nombre" to mod.nombre, "precioExtra" to mod.precioExtra)
                    }
                )
            }

            val data = hashMapOf(
                "id" to ordenFinal.id,
                "folioDiario" to ordenFinal.folioDiario,
                "negocioId" to ordenFinal.negocioId,
                "tipoConsumo" to ordenFinal.tipoConsumo.name,
                "total" to ordenFinal.total,
                "metodoPago" to ordenFinal.metodoPago.name,
                "estado" to ordenFinal.estado.name,
                "timestampCobro" to ordenFinal.timestampCobro,
                "motivoCancelacion" to ordenFinal.motivoCancelacion,
                "items" to itemsMap
            )

            ordenDocRef.set(data).await()
            Result.success(ordenFinal)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun marcarOrdenEntregada(negocioId: String, ordenId: String): Result<Unit> {
        return try {
            firestore.collection("negocios").document(negocioId)
                .collection("ordenes").document(ordenId)
                .update(
                    mapOf(
                        "estado" to EstadoOrden.ENTREGADA.name,
                        "timestampEntrega" to System.currentTimeMillis()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelarOrden(negocioId: String, ordenId: String, motivo: String): Result<Unit> {
        return try {
            firestore.collection("negocios").document(negocioId)
                .collection("ordenes").document(ordenId)
                .update(
                    mapOf(
                        "estado" to EstadoOrden.CANCELADA.name,
                        "motivoCancelacion" to motivo
                    )
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getOrdenesHistoricas(negocioId: String, fechaInicio: Long, fechaFin: Long): Result<List<Orden>> {
        return try {
            val snapshot = firestore.collection("negocios").document(negocioId)
                .collection("ordenes")
                .whereGreaterThanOrEqualTo("timestampCobro", fechaInicio)
                .whereLessThanOrEqualTo("timestampCobro", fechaFin)
                .get()
                .await()

            val list = snapshot.documents.mapNotNull { mapDocumentToOrden(it) }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapDocumentToOrden(doc: com.google.firebase.firestore.DocumentSnapshot): Orden? {
        return try {
            val id = doc.getString("id") ?: doc.id
            val folioDiario = doc.getLong("folioDiario")?.toInt() ?: 1
            val negocioId = doc.getString("negocioId") ?: ""
            val tipoConsumoStr = doc.getString("tipoConsumo") ?: TipoConsumo.COMER_AQUI.name
            val tipoConsumo = runCatching { TipoConsumo.valueOf(tipoConsumoStr) }.getOrDefault(TipoConsumo.COMER_AQUI)
            val total = doc.getDouble("total") ?: 0.0
            val metodoPagoStr = doc.getString("metodoPago") ?: MetodoPago.EFECTIVO.name
            val metodoPago = runCatching { MetodoPago.valueOf(metodoPagoStr) }.getOrDefault(MetodoPago.EFECTIVO)
            val estadoStr = doc.getString("estado") ?: EstadoOrden.ACTIVA.name
            val estado = runCatching { EstadoOrden.valueOf(estadoStr) }.getOrDefault(EstadoOrden.ACTIVA)
            val timestampCobro = doc.getLong("timestampCobro") ?: 0L
            val timestampEntrega = doc.getLong("timestampEntrega")
            val motivoCancelacion = doc.getString("motivoCancelacion")

            val rawItems = doc.get("items") as? List<*> ?: emptyList<Any>()
            val items = rawItems.mapNotNull { rawItem ->
                val map = rawItem as? Map<*, *> ?: return@mapNotNull null
                val prodId = map["productoId"]?.toString() ?: ""
                val nombreSnap = map["nombreProductoSnapshot"]?.toString() ?: ""
                val precioSnap = (map["precioUnitarioSnapshot"] as? Number)?.toDouble() ?: 0.0
                val cant = (map["cantidad"] as? Number)?.toInt() ?: 1
                val notas = map["notasEspecificas"]?.toString() ?: ""

                val rawMods = map["modificadores"] as? List<*> ?: emptyList<Any>()
                val mods = rawMods.mapNotNull { rawMod ->
                    val modMap = rawMod as? Map<*, *> ?: return@mapNotNull null
                    ModificadorSnapshot(
                        nombre = modMap["nombre"]?.toString() ?: "",
                        precioExtra = (modMap["precioExtra"] as? Number)?.toDouble() ?: 0.0
                    )
                }

                ItemOrden(
                    productoId = prodId,
                    nombreProductoSnapshot = nombreSnap,
                    precioUnitarioSnapshot = precioSnap,
                    cantidad = cant,
                    modificadores = mods,
                    notasEspecificas = notas
                )
            }

            Orden(
                id = id,
                folioDiario = folioDiario,
                negocioId = negocioId,
                tipoConsumo = tipoConsumo,
                items = items,
                total = total,
                metodoPago = metodoPago,
                estado = estado,
                timestampCobro = timestampCobro,
                timestampEntrega = timestampEntrega,
                motivoCancelacion = motivoCancelacion
            )
        } catch (e: Exception) {
            null
        }
    }
}

class FirestoreReporteRepository(
    private val ordenRepository: OrdenRepository
) : ReporteRepository {

    override suspend fun generarReporte(
        negocioId: String,
        fechaInicio: Long,
        fechaFin: Long,
        horaInicio: Int?,
        horaFin: Int?
    ): Result<ReporteVentas> {
        return try {
            val ordenesResult = ordenRepository.getOrdenesHistoricas(negocioId, fechaInicio, fechaFin)
            val ordenes = ordenesResult.getOrThrow()
            Result.success(
                OrderMetricsHelper.construirReporte(
                    fechaInicio = fechaInicio,
                    fechaFin = fechaFin,
                    horaInicio = horaInicio,
                    horaFin = horaFin,
                    ordenesPeriodo = ordenes
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
