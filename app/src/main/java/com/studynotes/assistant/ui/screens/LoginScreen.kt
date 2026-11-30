package com.studynotes.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studynotes.assistant.ui.theme.AppColors
import com.studynotes.assistant.viewmodel.AuthFormMode
import com.studynotes.assistant.viewmodel.AuthViewModel

@Composable
fun LoginScreen(viewModel: AuthViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val colors = AppColors.colors

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Brand mark + title
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color(0xFF1C1B19), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text("\uABC3", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Text("Study Notes Assistant", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text("Sign in to access your notes", fontSize = 13.sp, color = colors.textSecondary)

            Spacer(Modifier.height(28.dp))

            // Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.bgSurface, RoundedCornerShape(20.dp))
                    .border(1.dp, colors.borderDefault, RoundedCornerShape(20.dp))
                    .padding(24.dp),
            ) {
                OutlinedButton(
                    onClick = { viewModel.signInWithGoogle(context) },
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.borderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
                ) {
                    Text("Continue with Google", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }

                if (!uiState.showEmailForm) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { viewModel.toggleEmailForm(true) },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.borderDefault),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary),
                    ) {
                        Text("Continue with Email", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Divider(modifier = Modifier.weight(1f), color = colors.borderDefault)
                        Text(
                            text = if (uiState.formMode == AuthFormMode.SIGN_UP) "  or create an account  " else "  or sign in with email  ",
                            fontSize = 11.sp,
                            color = colors.textMuted,
                        )
                        Divider(modifier = Modifier.weight(1f), color = colors.borderDefault)
                    }
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("you@example.com", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = colors.textSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = colors.bgSurfaceSubtle,
                            focusedContainerColor = colors.bgSurfaceSubtle,
                            unfocusedBorderColor = colors.borderDefault,
                            focusedBorderColor = colors.borderStrong,
                        ),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("Password", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = colors.textSecondary) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = colors.bgSurfaceSubtle,
                            focusedContainerColor = colors.bgSurfaceSubtle,
                            unfocusedBorderColor = colors.borderDefault,
                            focusedBorderColor = colors.borderStrong,
                        ),
                    )

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (uiState.formMode == AuthFormMode.SIGN_UP) "Have an account? Sign in" else "New here? Create account",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            modifier = Modifier.clickableNoRipple { viewModel.toggleFormMode() },
                        )
                        if (uiState.formMode == AuthFormMode.SIGN_IN) {
                            Text(
                                text = "Forgot?",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                modifier = Modifier.clickableNoRipple { viewModel.forgotPassword(email) },
                            )
                        }
                    }

                    uiState.error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFFB91C1C))
                    }
                    uiState.info?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF047857))
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.submitEmailForm(email, password) },
                        enabled = !uiState.isBusy,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentBtnBg,
                            contentColor = colors.accentBtnText,
                        ),
                    ) {
                        Text(
                            if (uiState.formMode == AuthFormMode.SIGN_UP) "Create Account" else "Sign In",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        "\u2190 Back to all options",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickableNoRipple { viewModel.toggleEmailForm(false) },
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Payment/premium placeholder - no action wired yet
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(colors.bgSurface, RoundedCornerShape(999.dp))
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color(0xFFD97706), CircleShape),
                )
                Spacer(Modifier.width(8.dp))
                Text("Free plan · 5 documents", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            }
        }
    }
}

/** Simple no-ripple clickable text modifier, matches the web's plain underlined link style. */
@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    return this.then(
        Modifier.clickableNoIndication(onClick)
    )
}

@Composable
private fun Modifier.clickableNoIndication(onClick: () -> Unit): Modifier {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    return this.then(
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )
    )
}
