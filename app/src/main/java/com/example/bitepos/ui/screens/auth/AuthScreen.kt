package com.example.bitepos.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bitepos.data.model.Rol
import com.example.bitepos.data.model.UserSession
import com.example.bitepos.ui.theme.BurgerOrange
import com.example.bitepos.ui.theme.BurgerOrangeDark
import com.example.bitepos.ui.theme.CardBorder
import com.example.bitepos.ui.theme.CharcoalDark
import com.example.bitepos.ui.theme.TextPrimary
import com.example.bitepos.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (UserSession) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Iniciar Sesión, 1: Registrar Negocio
    var loginRol by remember { mutableStateOf(Rol.ADMIN) } // ADMIN o COCINERO

    // Campos Login Admin
    var adminEmail by remember { mutableStateOf("admin@bitepos.com") }
    var adminPassword by remember { mutableStateOf("admin123") }

    // Campos Login Cocinero
    var cocinaNegocioId by remember { mutableStateOf("Bite Burgers & Grill") }
    var cocinaPin by remember { mutableStateOf("1234") }

    // Campos Registro de Negocio
    var regNombreNegocio by remember { mutableStateOf("") }
    var regAdminEmail by remember { mutableStateOf("") }
    var regAdminPassword by remember { mutableStateOf("") }
    var regCocinaPin by remember { mutableStateOf("") }

    if (uiState is AuthUiState.Success) {
        onLoginSuccess((uiState as AuthUiState.Success).session)
    }

    val authTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = BurgerOrange,
        unfocusedLabelColor = TextSecondary,
        focusedLeadingIconColor = BurgerOrange,
        unfocusedLeadingIconColor = TextSecondary,
        cursorColor = BurgerOrange,
        focusedBorderColor = BurgerOrange,
        unfocusedBorderColor = CardBorder
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalDark),
        contentAlignment = Alignment.Center
    ) {
        val isCompact = maxWidth < 600.dp
        val outerPadding = if (isCompact) 16.dp else 24.dp
        val cardPadding = if (isCompact) 16.dp else 24.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(outerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header con Logo
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BurgerOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fastfood,
                        contentDescription = "Logo bitePOS",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "bitePOS",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "POS & Kitchen Display System",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Card Principal
            Card(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(cardPadding)
                ) {
                    // Pestañas Login vs Registro
                    PrimaryTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = BurgerOrange
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            selectedContentColor = BurgerOrange,
                            unselectedContentColor = TextSecondary,
                            text = {
                                Text(
                                    "Iniciar Sesión",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            selectedContentColor = BurgerOrange,
                            unselectedContentColor = TextSecondary,
                            text = {
                                Text(
                                    "Registrar Negocio",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (selectedTab == 0) {
                        // Selector de Rol para Login
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEEEEEE))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                onClick = { loginRol = Rol.ADMIN },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (loginRol == Rol.ADMIN) BurgerOrange else Color.Transparent,
                                    contentColor = if (loginRol == Rol.ADMIN) Color.White else Color.DarkGray
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_role_admin")
                            ) {
                                Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Caja (Admin)", fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Button(
                                onClick = { loginRol = Rol.COCINERO },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (loginRol == Rol.COCINERO) BurgerOrange else Color.Transparent,
                                    contentColor = if (loginRol == Rol.COCINERO) Color.White else Color.DarkGray
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_role_cocinero")
                            ) {
                                Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cocina (KDS)", fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        if (loginRol == Rol.ADMIN) {
                            // Formulario Admin
                            OutlinedTextField(
                                value = adminEmail,
                                onValueChange = { adminEmail = it },
                                label = { Text("Correo de Administrador") },
                                leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null) },
                                colors = authTextFieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_admin_email"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = adminPassword,
                                onValueChange = { adminPassword = it },
                                label = { Text("Contraseña") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                colors = authTextFieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_admin_password"),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = { viewModel.loginAdmin(adminEmail, adminPassword) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_login_admin"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurgerOrange,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                enabled = uiState !is AuthUiState.Loading
                            ) {
                                if (uiState is AuthUiState.Loading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                } else {
                                    Text("Ingresar como Administrador", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        } else {
                            // Formulario Cocinero con PIN
                            OutlinedTextField(
                                value = cocinaNegocioId,
                                onValueChange = { cocinaNegocioId = it },
                                label = { Text("Nombre o ID del Negocio") },
                                leadingIcon = { Icon(Icons.Default.Store, contentDescription = null) },
                                colors = authTextFieldColors,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = cocinaPin,
                                onValueChange = { cocinaPin = it },
                                label = { Text("PIN de Cocina (ej. 1234)") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                colors = authTextFieldColors,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation()
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = { viewModel.loginCocinero(cocinaNegocioId, cocinaPin) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BurgerOrangeDark,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                enabled = uiState !is AuthUiState.Loading
                            ) {
                                if (uiState is AuthUiState.Loading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                } else {
                                    Text("Entrar a Pantalla de Cocina", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    } else {
                        // Formulario Registrar Negocio (RF01, RF03)
                        Text(
                            text = "Da de alta tu establecimiento para generar tu espacio multi-tenant aislado y credenciales de acceso.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = regNombreNegocio,
                            onValueChange = { regNombreNegocio = it },
                            label = { Text("Nombre del Negocio (ej. Smash Burgers)") },
                            leadingIcon = { Icon(Icons.Default.Fastfood, contentDescription = null) },
                            colors = authTextFieldColors,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = regAdminEmail,
                            onValueChange = { regAdminEmail = it },
                            label = { Text("Correo del Administrador") },
                            leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null) },
                            colors = authTextFieldColors,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = regAdminPassword,
                            onValueChange = { regAdminPassword = it },
                            label = { Text("Contraseña de Admin (mínimo 6 car.)") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            colors = authTextFieldColors,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = regCocinaPin,
                            onValueChange = { regCocinaPin = it },
                            label = { Text("PIN para Pantalla de Cocina (4 dígitos)") },
                            leadingIcon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                            colors = authTextFieldColors,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                viewModel.registrarNegocio(
                                    regNombreNegocio,
                                    regAdminEmail,
                                    regAdminPassword,
                                    regCocinaPin
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurgerOrange,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            enabled = uiState !is AuthUiState.Loading
                        ) {
                            if (uiState is AuthUiState.Loading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Text("Registrar Negocio y Crear Cuenta", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }

                    // Mensaje de Error
                    if (uiState is AuthUiState.Error) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = (uiState as AuthUiState.Error).message,
                            color = Color(0xFFC62828),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
