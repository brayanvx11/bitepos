package com.example.bitepos.data.repository

import android.content.Context
import com.example.bitepos.data.firebase.FirestoreAuthRepository
import com.example.bitepos.data.firebase.FirestoreMenuRepository
import com.example.bitepos.data.firebase.FirestoreOrdenRepository
import com.example.bitepos.data.firebase.FirestoreReporteRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

object RepositoryProvider {

    private var initialized = false
    private var isUsingFirebase = false

    lateinit var authRepository: AuthRepository private set
    lateinit var menuRepository: MenuRepository private set
    lateinit var ordenRepository: OrdenRepository private set
    lateinit var reporteRepository: ReporteRepository private set

    fun init(context: Context) {
        if (initialized) return

        val firebaseApp = try {
            FirebaseApp.getInstance()
        } catch (e: IllegalStateException) {
            try {
                FirebaseApp.initializeApp(context)
            } catch (ex: Exception) {
                null
            }
        } catch (e: Exception) {
            null
        }

        if (firebaseApp != null) {
            try {
                val firestore = FirebaseFirestore.getInstance(firebaseApp)
                // RFN07: Configurar persistencia offline de Firestore
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
                firestore.firestoreSettings = settings

                val auth = FirebaseAuth.getInstance(firebaseApp)
                val firestoreOrdenRepo = FirestoreOrdenRepository(firestore)

                authRepository = FirestoreAuthRepository(auth, firestore)
                menuRepository = FirestoreMenuRepository(firestore)
                ordenRepository = firestoreOrdenRepo
                reporteRepository = FirestoreReporteRepository(firestoreOrdenRepo)
                isUsingFirebase = true
            } catch (e: Exception) {
                setupMock()
            }
        } else {
            setupMock()
        }

        initialized = true
    }

    private fun setupMock() {
        val mock = MockRepository()
        authRepository = mock
        menuRepository = mock
        ordenRepository = mock
        reporteRepository = mock
        isUsingFirebase = false
    }

    fun isFirebaseActive(): Boolean = isUsingFirebase
}
