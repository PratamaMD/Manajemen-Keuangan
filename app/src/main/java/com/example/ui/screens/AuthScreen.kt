package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.GlassButton
import com.example.ui.theme.*
import com.example.viewmodel.FinanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: FinanceViewModel,
    onAuthSuccess: () -> Unit
) {
    var isLogin by remember { mutableStateOf(true) }
    
    // Form States
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // VM State
    val isAuthLoading by viewModel.isAuthLoading.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val authSuccessMessage by viewModel.authSuccessMessage.collectAsState()

    // Screen content with full edge-to-edge backdrop
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GlassBackground,
                        Color(0xFF13182C),
                        Color(0xFF0F172A)
                    )
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        // Decorative soft ambient glows (2 subtle circular glow shadows - No Neon)
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopStart)
                .offset(x = (-100).dp, y = (-50).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            CyanNeon.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(350.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = 100.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PinkNeon.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Main Adaptive Card Scroller
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            // Adapt structure for large screens vs phone screens
            val cardWidth = if (maxWidth > 480.dp) 440.dp else maxWidth * 0.92f
            
            Column(
                modifier = Modifier
                    .width(cardWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // App Logo / Icon Header with beautiful styling
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CyanNeon, PurpleNeon)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isLogin) Icons.Filled.Lock else Icons.Filled.AccountBox,
                        contentDescription = "Logo Keuangan",
                        tint = TextWhite,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Keuangan Glass",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = TextWhite,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isLogin) "Masuk untuk kelola aset Anda" else "Daftar akun keuangan baru",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Error and Success Toast Banners
                AnimatedVisibility(
                    visible = authError != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    authError?.let { err ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Peringatan",
                                    tint = DangerRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = TextWhite
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = authSuccessMessage != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    authSuccessMessage?.let { msg ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SafeGreen.copy(alpha = 0.15f)),
                            border = BorderStroke(1.dp, SafeGreen.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Sukses",
                                    tint = SafeGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = TextWhite
                                )
                            }
                        }
                    }
                }

                // Glassmorphic Input Container Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    // Segmented controller to switch between login and register
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (isLogin) CyanNeon.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { isLogin = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Masuk",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isLogin) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isLogin) TextWhite else TextGray
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (!isLogin) CyanNeon.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { isLogin = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Daftar",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (!isLogin) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (!isLogin) TextWhite else TextGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Fields transitions
                    Crossfade(
                        targetState = isLogin,
                        label = "form_crossfade"
                    ) { loginActive ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (loginActive) {
                                // Login Input fields
                                GlassTextField(
                                    value = username,
                                    onValueChange = { username = it },
                                    label = "Username",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = "Username",
                                            tint = TextGray
                                        )
                                    },
                                    testTag = "login_username_input"
                                )

                                GlassTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = "Password",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Password",
                                            tint = TextGray
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = "Toggle password visibility",
                                                tint = TextGray
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    testTag = "login_password_input",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                // Register Input fields
                                GlassTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = "Nama Lengkap",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Face,
                                            contentDescription = "Nama",
                                            tint = TextGray
                                        )
                                    },
                                    testTag = "register_name_input"
                                )

                                GlassTextField(
                                    value = username,
                                    onValueChange = { username = it },
                                    label = "Username",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = "Username",
                                            tint = TextGray
                                        )
                                    },
                                    testTag = "register_username_input"
                                )

                                GlassTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = "Email",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Email,
                                            contentDescription = "Email",
                                            tint = TextGray
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next
                                    ),
                                    testTag = "register_email_input"
                                )

                                GlassTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = "Nomor Telepon",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Phone,
                                            contentDescription = "Nomor Telepon",
                                            tint = TextGray
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Next
                                    ),
                                    testTag = "register_phone_input"
                                )

                                GlassTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = "Password",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Password",
                                            tint = TextGray
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = "Toggle password visibility",
                                                tint = TextGray
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    testTag = "register_password_input",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    // Login/Register Submit Button
                    if (isAuthLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CyanNeon)
                        }
                    } else {
                        GlassButton(
                            text = if (isLogin) "Masuk Sekarang" else "Daftar Akun Baru",
                            onClick = {
                                if (isLogin) {
                                    viewModel.loginUser(username, password, onAuthSuccess)
                                } else {
                                    viewModel.registerUser(
                                        username = username,
                                        name = name,
                                        email = email,
                                        phone = phone,
                                        passwordPlain = password,
                                        onSuccess = {
                                            // Reset inputs on success signup, redirect to login
                                            isLogin = true
                                            password = ""
                                        }
                                    )
                                }
                            },
                            glowColor = CyanNeon,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = if (isLogin) "login_submit_button" else "register_submit_button"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer Toggle Help link
                Text(
                    text = if (isLogin) "Belum punya akun? Ketuk Daftar di atas" else "Sudah punya akun? Ketuk Masuk di atas",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGray,
                    modifier = Modifier
                        .clickable { isLogin = !isLogin }
                        .padding(8.dp)
                )
            }
        }
    }
}
