package com.example.bitepos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.example.bitepos.data.repository.RepositoryProvider
import com.example.bitepos.ui.navigation.AppNavigation
import com.example.bitepos.ui.theme.BitePOSTheme
import com.example.bitepos.util.NetworkMonitor

class MainActivity : ComponentActivity() {

    private lateinit var networkMonitor: NetworkMonitor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inicializar proveedores de repositorios (Firebase o Mock local)
        RepositoryProvider.init(applicationContext)
        networkMonitor = NetworkMonitor(applicationContext)

        setContent {
            val isOnline by networkMonitor.isConnected.collectAsState()

            BitePOSTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { testTagsAsResourceId = true }
                ) {
                    AppNavigation(isOnline = isOnline)
                }
            }
        }
    }
}
