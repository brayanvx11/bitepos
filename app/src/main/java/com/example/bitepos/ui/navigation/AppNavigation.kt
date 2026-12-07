package com.example.bitepos.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.bitepos.ui.theme.TextSecondary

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
    var tabSeleccionada by rememberSaveable { mutableStateOf(AdminTab.POS) }

    val posViewModel: PosViewModel = viewModel(key = "pos_${session.negocioId}") {
        PosViewModel(session.negocioId, session.nombreNegocio)
    }
    val ordenesViewModel: AdminOrdenesViewModel = viewModel(key = "ordenes_${session.negocioId}") {
        AdminOrdenesViewModel(session.negocioId)
    }
    val menuViewModel: AdminMenuViewModel = viewModel(key = "menu_${session.negocioId}") {
        AdminMenuViewModel(session.negocioId)
    }
    val reportesViewModel: ReportesViewModel = viewModel(key = "reportes_${session.negocioId}") {
        ReportesViewModel(session.negocioId)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isPhoneLandscape = maxWidth >= 600.dp && maxHeight < 500.dp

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
                                Text(
                                    session.nombreNegocio,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isPhoneLandscape) 15.sp else 16.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!isPhoneLandscape) {
                                    Text(
                                        session.email,
                                        fontSize = 11.sp,
                                        color = Color.LightGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onCerrarSesion,
                            modifier = Modifier.testTag("btn_logout")
                        ) {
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
                if (!isPhoneLandscape) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = tabSeleccionada == AdminTab.POS,
                            onClick = { tabSeleccionada = AdminTab.POS },
                            icon = { Icon(Icons.Default.PointOfSale, contentDescription = null) },
                            label = { Text("Caja / POS", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BurgerOrange,
                                selectedTextColor = BurgerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = BurgerOrange.copy(alpha = 0.15f)
                            )
                        )
                        NavigationBarItem(
                            selected = tabSeleccionada == AdminTab.ORDENES,
                            onClick = { tabSeleccionada = AdminTab.ORDENES },
                            icon = { Icon(Icons.Default.ListAlt, contentDescription = null) },
                            label = { Text("Órdenes", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BurgerOrange,
                                selectedTextColor = BurgerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = BurgerOrange.copy(alpha = 0.15f)
                            )
                        )
                        NavigationBarItem(
                            selected = tabSeleccionada == AdminTab.MENU,
                            onClick = { tabSeleccionada = AdminTab.MENU },
                            icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                            label = { Text("Menú", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BurgerOrange,
                                selectedTextColor = BurgerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = BurgerOrange.copy(alpha = 0.15f)
                            )
                        )
                        NavigationBarItem(
                            selected = tabSeleccionada == AdminTab.REPORTES,
                            onClick = { tabSeleccionada = AdminTab.REPORTES },
                            icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                            label = { Text("Reportes", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BurgerOrange,
                                selectedTextColor = BurgerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = BurgerOrange.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (isPhoneLandscape) {
                    NavigationRail(
                        containerColor = Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavigationRailItem(
                            selected = tabSeleccionada == AdminTab.POS,
                            onClick = { tabSeleccionada = AdminTab.POS },
                            icon = { Icon(Icons.Default.PointOfSale, contentDescription = null) },
                            label = { Text("POS", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = BurgerOrange,
                                selectedTextColor = BurgerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = BurgerOrange.copy(alpha = 0.15f)
                            )
                        )
                        NavigationRailItem(
                            selected = tabSeleccionada == AdminTab.ORDENES,
                            onClick = { tabSeleccionada = AdminTab.ORDENES },
                            icon = { Icon(Icons.Default.ListAlt, contentDescription = null) },
                            label = { Text("Órdenes", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = BurgerOrange,
                                selectedTextColor = BurgerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = BurgerOrange.copy(alpha = 0.15f)
                            )
                        )
                        NavigationRailItem(
                            selected = tabSeleccionada == AdminTab.MENU,
                            onClick = { tabSeleccionada = AdminTab.MENU },
                            icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                            label = { Text("Menú", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = BurgerOrange,
                                selectedTextColor = BurgerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = BurgerOrange.copy(alpha = 0.15f)
                            )
                        )
                        NavigationRailItem(
                            selected = tabSeleccionada == AdminTab.REPORTES,
                            onClick = { tabSeleccionada = AdminTab.REPORTES },
                            icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                            label = { Text("Reportes", fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = BurgerOrange,
                                selectedTextColor = BurgerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = BurgerOrange.copy(alpha = 0.15f)
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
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
    }
}
