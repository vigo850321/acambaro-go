package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.BuildConfig
import com.example.R
import com.example.data.supabase.SupabaseConfig
import com.example.ui.components.PillBadge
import com.example.ui.components.PrimaryOrangeButton
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnPrimaryWhite
import com.example.ui.theme.OutlineVariantSage
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceCream
import com.example.util.LegalConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

@Composable
fun LoginScreen(
    phone: String,
    isBackendConfigured: Boolean = false,
    isAuthenticating: Boolean = false,
    otpSent: Boolean = false,
    otpError: String? = null,
    authError: String? = null,
    sessionExpired: Boolean = false,
    onPhoneChange: (String) -> Unit,
    onGoogleIdToken: (idToken: String, rawNonce: String?) -> Unit = { _, _ -> },
    onEmailSignIn: (email: String, password: String) -> Unit = { _, _ -> },
    onSendOtp: (String) -> Unit = {},
    onVerifyOtp: (String) -> Unit = {},
    onContinueToRoles: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var otpCode by remember { mutableStateOf("") }
    var useEmailMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var legalDialogTitle by remember { mutableStateOf<String?>(null) }

    val displayError = authError ?: otpError ?: localError

    val handleGoogleSignIn: () -> Unit = {
        localError = null
        if (!isBackendConfigured || !SupabaseConfig.isGoogleSignInConfigured) {
            if (BuildConfig.DEBUG) {
                onContinueToRoles()
            } else {
                localError = "Configura SUPABASE_URL, SUPABASE_ANON_KEY y GOOGLE_WEB_CLIENT_ID en Secrets."
            }
        } else if (!SupabaseConfig.googleWebClientId.endsWith(".apps.googleusercontent.com")) {
            localError = "GOOGLE_WEB_CLIENT_ID debe terminar en .apps.googleusercontent.com (usa el Client ID Web completo, no el número)."
        } else {
            scope.launch {
                runCatching {
                    val rawNonce = UUID.randomUUID().toString()
                    val digest = MessageDigest.getInstance("SHA-256").digest(rawNonce.toByteArray())
                    val hashedNonce = digest.joinToString("") { "%02x".format(it) }
                    val googleOption = GetSignInWithGoogleOption.Builder(SupabaseConfig.googleWebClientId)
                        .setNonce(hashedNonce)
                        .build()
                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleOption)
                        .build()
                    val credentialManager = CredentialManager.create(context)
                    val response = credentialManager.getCredential(context, request)
                    val credential = response.credential
                    if (credential is CustomCredential &&
                        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                    ) {
                        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                        onGoogleIdToken(token, rawNonce)
                    } else {
                        localError = "No se pudo obtener la credencial de Google."
                    }
                }.onFailure { err ->
                    localError = err.message ?: "Inicio de sesión con Google cancelado."
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Logo & Welcome
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
                shadowElevation = 2.dp,
                modifier = Modifier.size(112.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_acambaro_go),
                    contentDescription = "Acámbaro Go",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "¡Qué gusto verte!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Entra para pedir de tus locales favoritos o hacer un mandado en Acámbaro.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Auth Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.6f)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (sessionExpired) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ErrorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Tu sesión expiró. Vuelve a iniciar sesión para continuar.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = OnErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (displayError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ErrorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_error_banner")
                    ) {
                        Text(
                            text = displayError,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = OnErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Surface(
                    onClick = handleGoogleSignIn,
                    enabled = !isAuthenticating,
                    shape = RoundedCornerShape(999.dp),
                    color = PrimaryGreen,
                    contentColor = OnPrimaryWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_sign_in_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isAuthenticating) {
                            CircularProgressIndicator(
                                color = OnPrimaryWhite,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLowest),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "G",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen
                                )
                            }
                        }
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(
                            text = if (isAuthenticating) "Conectando…" else "Continuar con Google",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnPrimaryWhite
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = OutlineVariantSage)
                    Text(
                        text = if (useEmailMode) "o entra con tu correo" else "o entra con tu número",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = OutlineVariantSage)
                }

                // Method selector pill (Phone/OTP vs Email/Password)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, OutlineVariantSage.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = {
                                useEmailMode = false
                                localError = null
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (!useEmailMode) SurfaceContainerLowest else SurfaceContainerLow,
                            shadowElevation = if (!useEmailMode) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("login_mode_phone_button")
                        ) {
                            Text(
                                text = "Teléfono / OTP",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (!useEmailMode) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (!useEmailMode) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        Surface(
                            onClick = {
                                useEmailMode = true
                                localError = null
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (useEmailMode) SurfaceContainerLowest else SurfaceContainerLow,
                            shadowElevation = if (useEmailMode) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("login_mode_email_button")
                        ) {
                            Text(
                                text = "Correo",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (useEmailMode) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (useEmailMode) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                if (useEmailMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Correo electrónico",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                localError = null
                                email = it
                            },
                            placeholder = { Text("correo@ejemplo.com") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Email,
                                    contentDescription = null,
                                    tint = PrimaryGreen
                                )
                            },
                            singleLine = true,
                            enabled = !isAuthenticating,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = OutlineVariantSage
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("email_input")
                        )

                        Text(
                            text = "Contraseña",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                localError = null
                                password = it
                            },
                            placeholder = { Text("Tu contraseña") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = PrimaryGreen
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            singleLine = true,
                            enabled = !isAuthenticating,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = OutlineVariantSage
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input")
                        )
                    }

                    PrimaryOrangeButton(
                        text = if (isAuthenticating) "Ingresando…" else "Iniciar sesión con correo",
                        testTag = "email_login_button",
                        onClick = {
                            localError = null
                            if (!isBackendConfigured) {
                                if (BuildConfig.DEBUG) {
                                    onContinueToRoles()
                                } else {
                                    localError = "Configura Supabase en Secrets para iniciar sesión con correo."
                                }
                            } else {
                                onEmailSignIn(email, password)
                            }
                        }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Teléfono o WhatsApp (10 dígitos)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                localError = null
                                onPhoneChange(it)
                            },
                            placeholder = { Text("Ej. 417 104 8290") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Chat,
                                    contentDescription = null,
                                    tint = PrimaryGreen
                                )
                            },
                            singleLine = true,
                            enabled = !isAuthenticating,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = OutlineVariantSage
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_input")
                        )

                        if (otpSent) {
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { otpCode = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("Código OTP (6 dígitos)") },
                                placeholder = { Text("123456") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Pin,
                                        contentDescription = null,
                                        tint = PrimaryGreen
                                    )
                                },
                                singleLine = true,
                                enabled = !isAuthenticating,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow,
                                    focusedBorderColor = PrimaryGreen,
                                    unfocusedBorderColor = OutlineVariantSage
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_code_input")
                            )
                        }

                        Text(
                            text = if (otpSent) {
                                "Te enviamos un código SMS a +52 $phone. Ingrésalo para continuar."
                            } else {
                                "Te enviaremos un código de verificación por SMS/WhatsApp"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (otpSent) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    PrimaryOrangeButton(
                        text = if (otpSent) "Verificar código y entrar" else "Enviar código de acceso",
                        testTag = "whatsapp_login_button",
                        onClick = {
                            localError = null
                            if (!isBackendConfigured) {
                                if (BuildConfig.DEBUG) {
                                    onContinueToRoles()
                                } else {
                                    localError = "Configura Supabase en Secrets para iniciar sesión con teléfono."
                                }
                            } else if (!otpSent) {
                                onSendOtp(phone)
                            } else {
                                onVerifyOtp(otpCode)
                            }
                        }
                    )
                }

                if (BuildConfig.DEBUG) {
                    TextButton(
                        onClick = onContinueToRoles,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("debug_skip_login_button")
                    ) {
                        Text(
                            text = "Continuar sin cuenta (solo modo DEBUG)",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryGreen
                        )
                    }
                }
            }
        }

        // Footer Support & Legal
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillBadge(
                text = "Soporte por WhatsApp · Lun–Dom 9:00–21:00",
                backgroundColor = PrimaryContainer,
                contentColor = PrimaryGreen,
                icon = Icons.Filled.SupportAgent
            )
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Al continuar aceptas ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Términos",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = PrimaryGreen,
                    modifier = Modifier
                        .clickable { LegalConfig.openSafeHttpsUrl(context, LegalConfig.termsUrl) }
                        .padding(vertical = 4.dp)
                )
                Text(
                    text = " y ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Privacidad",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = PrimaryGreen,
                    modifier = Modifier
                        .clickable { LegalConfig.openSafeHttpsUrl(context, LegalConfig.privacyPolicyUrl) }
                        .padding(vertical = 4.dp)
                )
            }
        }
    }

    if (legalDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { legalDialogTitle = null },
            title = { Text(legalDialogTitle ?: "") },
            text = {
                Text(
                    "Acámbaro Go opera en Acámbaro, Guanajuato con 0% de comisión para negocios locales y transparencia total en tarifas por zona (IVA incluido). Tus datos se utilizan únicamente para gestionar tus pedidos, mandados y viajes."
                )
            },
            confirmButton = {
                TextButton(onClick = { legalDialogTitle = null }) {
                    Text("Entendido", color = PrimaryGreen)
                }
            }
        )
    }
}
