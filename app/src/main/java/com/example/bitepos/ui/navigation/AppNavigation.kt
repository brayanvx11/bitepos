package com.example.bitepos.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bitepos.data.model.Rol
import com.example.bitepos.data.model.UserSession
import com.example.bitepos.ui.components.OfflineBanner
import com.example.bitepos.ui.screens.admin.menu.AdminMenuScreen
import com.example.bitepos.ui.screens.admin.menu.AdminMenuViewModel
import com.example.bitepos.ui.screens.admin.ordenes.AdminOrdenesScreen
import com.example.bitepos.ui.screens.admin.ordenes.AdminOrdenesViewModel
import com.example.bitepos.ui.screens.admin.pos.PosScreen
import com.example.bitepos.ui.screens.admin.pos.PosViewModel
import com.example.bitepos.ui.screens.admin.reportes.ReportesScreen
import com.example.bitepos.ui.screens.admin.reportes.ReportesViewModel
import com.example.bitepos.ui.screens.auth.AuthScreen
import com.example.bitepos.ui.screens.auth.AuthViewModel
import com.example.bitepos.ui.screens.cocinero.KdsScreen
import com.example.bitepos.ui.screens.cocinero.KdsViewModel
import com.example.bitepos.ui.theme.BurgerOrange
import com.example.bitepos.ui.theme.CharcoalDark

enum class AdminTab(val title: String) {
    POS("Caja / POS"),
    ORDENES("Órdenes"),
    MENU("Menú"),
    REPORTES("Reportes")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    isOnline: Boolean,
    authViewModel: AuthViewModel = viewModel()
) {
    val session by authViewModel.currentSession.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // RFN07: Banner visual que advierte desconexión de red
        OfflineBanner(isOnline = isOnline)

        if (session == null) {
            AuthScreen(
                viewModel = authViewModel,
                onLoginSuccess = {}
            )
        } else {
            val user = session!!
            when (user.rol) {
                Rol.ADMIN -> {
                    AdminContainer(
                        session = user,
                        onCerrarSesion = { authViewModel.cerrarSesion() }
                    )
                }
                Rol.COCINERO -> {
                    val kdsViewModel = remember(user.negocioId) {
                        KdsViewModel(user.negocioId, user.nombreNegocio)
                    }
                    KdsScreen(
                        viewModel = kdsViewModel,
                        onCerrarSesion = { authViewModel.cerrarSesion() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminContainer(
    session: UserSession,
    onCerrarSesion: () -> Unit
) {
    var tabSeleccionada by remember { mutableStateOf(AdminTab.POS) }

    val posViewModel = remember(session.negocioId) {
        PosViewModel(session.negocioId, session.nombreNegocio)
    }
    val ordenesViewModel = remember(session.negocioId) {
        AdminOrdenesViewModel(session.negocioId)
    }
    val menuViewModel = remember(session.negocioId) {
        AdminMenuViewModel(session.negocioId)
    }
    val reportesViewModel = remember(session.negocioId) {
        ReportesViewModel(session.negocioId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BurgerOrange)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("ADMIN", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(session.nombreNegocio, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                            Text(session.email, fontSize = 11.sp, color = Color.LightGray)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar Sesión", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CharcoalDark,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = tabSeleccionada == AdminTab.POS,
                    onClick = { tabSeleccionada = AdminTab.POS },
                    icon = { Icon(Icons.Default.PointOfSale, contentDescription = null) },
                    label = { Text("Caja / POS") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = BurgerOrange, indicatorColor = BurgerOrange.copy(alpha = 0.15f))
                )
                NavigationBarItem(
                    selected = tabSeleccionada == AdminTab.ORDENES,
                    onClick = { tabSeleccionada = AdminTab.ORDENES },
                    icon = { Icon(Icons.Default.ListAlt, contentDescription = null) },
                    label = { Text("Órdenes") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = BurgerOrange, indicatorColor = BurgerOrange.copy(alpha = 0.15f))
                )
                NavigationBarItem(
                    selected = tabSeleccionada == AdminTab.MENU,
                    onClick = { tabSeleccionada = AdminTab.MENU },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                    label = { Text("Menú") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = BurgerOrange, indicatorColor = BurgerOrange.copy(alpha = 0.15f))
                )
                NavigationBarItem(
                    selected = tabSeleccionada == AdminTab.REPORTES,
                    onClick = { tabSeleccionada = AdminTab.REPORTES },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                    label = { Text("Reportes") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = BurgerOrange, indicatorColor = BurgerOrange.copy(alpha = 0.15f))
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (tabSeleccionada) {
                AdminTab.POS -> PosScreen(viewModel = posViewModel)
                AdminTab.ORDENES -> AdminOrdenesScreen(viewModel = ordenesViewModel)
                AdminTab.MENU -> AdminMenuScreen(viewModel = menuViewModel)
                AdminTab.REPORTES -> ReportesScreen(viewModel = reportesViewModel)
            }
        }
    }
}
