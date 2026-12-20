package com.example.travelplanner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.account.AccountAction
import com.example.travelplanner.data.account.AccountIdentity
import com.example.travelplanner.data.account.AccountResult
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.account_acknowledge
import com.example.travelplanner.resources.account_back_login
import com.example.travelplanner.resources.account_code
import com.example.travelplanner.resources.account_code_hint
import com.example.travelplanner.resources.account_confirm
import com.example.travelplanner.resources.account_copied
import com.example.travelplanner.resources.account_copy
import com.example.travelplanner.resources.account_forgot
import com.example.travelplanner.resources.account_hide
import com.example.travelplanner.resources.account_hide_code
import com.example.travelplanner.resources.account_incorrect_code
import com.example.travelplanner.resources.account_invalid
import com.example.travelplanner.resources.account_login
import com.example.travelplanner.resources.account_login_intro
import com.example.travelplanner.resources.account_mismatch
import com.example.travelplanner.resources.account_network
import com.example.travelplanner.resources.account_new_password
import com.example.travelplanner.resources.account_offline
import com.example.travelplanner.resources.account_password
import com.example.travelplanner.resources.account_password_hint
import com.example.travelplanner.resources.account_recover
import com.example.travelplanner.resources.account_recover_intro
import com.example.travelplanner.resources.account_register
import com.example.travelplanner.resources.account_register_intro
import com.example.travelplanner.resources.account_reissue
import com.example.travelplanner.resources.account_reissue_intro
import com.example.travelplanner.resources.account_reissue_password_error
import com.example.travelplanner.resources.account_save_code
import com.example.travelplanner.resources.account_save_code_hint
import com.example.travelplanner.resources.account_show
import com.example.travelplanner.resources.account_show_code
import com.example.travelplanner.resources.account_taken
import com.example.travelplanner.resources.account_throttled
import com.example.travelplanner.resources.account_unauthorized
import com.example.travelplanner.resources.account_unavailable
import com.example.travelplanner.resources.account_username
import com.example.travelplanner.resources.account_username_hint
import com.example.travelplanner.resources.account_working
import com.example.travelplanner.ui.layout.OrbitDialog
import com.example.travelplanner.ui.theme.LocalDarkTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val UsernamePattern = Regex("[a-z0-9_]{3,30}")
private val RecoveryPattern = Regex("[a-f0-9]{32}")

@Composable
internal fun AccountScreen(
    submitting: Boolean,
    onBack: () -> Unit,
    authenticate: suspend (AccountAction, String, String, String?) -> AccountResult,
    onSignedIn: (AccountIdentity) -> Unit,
    onCopyRecoveryCode: (String) -> Unit,
    recoveryToShow: AccountResult.Success?,
    onRecoveryPending: (AccountResult.Success?) -> Unit,
    reissueFor: String? = null,
) {
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    var action by remember(reissueFor) {
        mutableStateOf(if (reissueFor == null) AccountAction.Login else AccountAction.Reissue)
    }
    var username by remember(reissueFor) { mutableStateOf(reissueFor.orEmpty()) }
    var busy by remember { mutableStateOf(false) }
    val active = !busy && !submitting && recoveryToShow == null
    val title = stringResource(
        when (action) {
            AccountAction.Login -> Res.string.account_login
            AccountAction.Register -> Res.string.account_register
            AccountAction.Recover -> Res.string.account_recover
            AccountAction.Reissue -> Res.string.account_reissue
        },
    )

    Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
        Canvas(Modifier.fillMaxWidth().height(218.dp)) {
            val center = Offset(size.width - 14.dp.toPx(), -92.dp.toPx())
            drawCircle(colors.primaryContainer.copy(alpha = if (dark) 0.22f else 0.42f), 222.dp.toPx(), center)
            drawCircle(colors.primary.copy(alpha = 0.09f), 250.dp.toPx(), center, style = Stroke(2.dp.toPx()))
        }
        Column(Modifier.widthIn(max = 480.dp).fillMaxSize().padding(horizontal = 22.dp)) {
            OrbitBackButton(onBack, Modifier.padding(top = 14.dp), enabled = active)
            key(action, reissueFor) {
                var password by remember { mutableStateOf("") }
                var confirmation by remember { mutableStateOf("") }
                var recovery by remember { mutableStateOf("") }
                var error by remember { mutableStateOf<StringResource?>(null) }
                val login = action == AccountAction.Login
                val recovering = action == AccountAction.Recover
                val reissuing = action == AccountAction.Reissue
                val newPassword = recovering || action == AccountAction.Register

                fun submit() {
                    if (!active || busy) return
                    focus.clearFocus()
                    val name = reissueFor ?: username.trim().lowercase()
                    val code = if (recovering) recovery.trim().replace("-", "").lowercase() else null
                    error = when {
                        !UsernamePattern.matches(name) -> Res.string.account_username_hint
                        code != null && !RecoveryPattern.matches(code) -> Res.string.account_code_hint
                        password.count { !it.isLowSurrogate() } !in 10..128 -> Res.string.account_password_hint
                        newPassword && confirmation != password -> Res.string.account_mismatch
                        else -> null
                    }
                    if (error != null) return
                    busy = true
                    scope.launch {
                        try {
                            when (val result = authenticate(action, name, password, code)) {
                                is AccountResult.Failure -> error = result.message(action)
                                is AccountResult.Success -> {
                                    password = ""
                                    confirmation = ""
                                    recovery = ""
                                    if (result.recoveryCode != null) onRecoveryPending(result)
                                    else onSignedIn(result.identity)
                                }
                            }
                        } finally {
                            busy = false
                        }
                    }
                }

                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 16.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val endColor = if (dark) Color(0xFFFFCB91) else Color(0xFFD54A0B)
                    Text(
                        title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            brush = Brush.horizontalGradient(listOf(colors.primary, endColor)),
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        stringResource(
                            when (action) {
                                AccountAction.Login -> Res.string.account_login_intro
                                AccountAction.Register -> Res.string.account_register_intro
                                AccountAction.Recover -> Res.string.account_recover_intro
                                AccountAction.Reissue -> Res.string.account_reissue_intro
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 22.dp),
                    )
                    AccountField(
                        label = Res.string.account_username,
                        value = username,
                        enabled = active,
                        readOnly = reissuing,
                        hint = if (action == AccountAction.Register) Res.string.account_username_hint else null,
                        onChange = { username = it; error = null },
                    )
                    if (recovering) {
                        AccountField(
                            label = Res.string.account_code,
                            value = recovery,
                            enabled = active,
                            secret = true,
                            onChange = { recovery = it; error = null },
                        )
                    }
                    AccountField(
                        label = if (recovering) Res.string.account_new_password else Res.string.account_password,
                        value = password,
                        enabled = active,
                        secret = true,
                        hint = if (newPassword) Res.string.account_password_hint else null,
                        onChange = { password = it; error = null },
                        onDone = when {
                            login -> ::submit
                            reissuing -> ({ focus.clearFocus() })
                            else -> null
                        },
                    )
                    if (login) {
                        TextButton(
                            onClick = { focus.clearFocus(); action = AccountAction.Recover },
                            enabled = active,
                            modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(Res.string.account_forgot), style = compactTripActionTextStyle())
                        }
                    } else if (newPassword) {
                        AccountField(
                            label = Res.string.account_confirm,
                            value = confirmation,
                            enabled = active,
                            secret = true,
                            onChange = { confirmation = it; error = null },
                            onDone = ::submit,
                        )
                    }
                    error?.let {
                        Text(
                            stringResource(it),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                    TripPrimaryButton(
                        label = if (busy) stringResource(Res.string.account_working) else title,
                        enabled = active,
                        compact = true,
                        onClick = ::submit,
                    )
                    if (!reissuing) {
                        TextButton(
                            onClick = {
                                focus.clearFocus()
                                action = if (login) AccountAction.Register else AccountAction.Login
                            },
                            enabled = active,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                stringResource(if (login) Res.string.account_register else Res.string.account_back_login),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Text(
                        stringResource(Res.string.account_network),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (submitting || recoveryToShow?.recoveryCode != null) {
        OrbitDialog(onDismiss = {}) {
            Surface(
                modifier = Modifier.padding(18.dp).widthIn(max = 380.dp).fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.surfaceContainer,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val code = recoveryToShow?.recoveryCode
                    if (code == null) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                        Text(stringResource(Res.string.account_working))
                    } else {
                        var copied by remember(code) { mutableStateOf(false) }
                        Text(
                            stringResource(Res.string.account_save_code),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(
                            stringResource(Res.string.account_save_code_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            code,
                            modifier = Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                        )
                        TextButton(onClick = { onCopyRecoveryCode(code); copied = true }) {
                            Text(stringResource(if (copied) Res.string.account_copied else Res.string.account_copy))
                        }
                        TripPrimaryButton(
                            stringResource(Res.string.account_acknowledge),
                            enabled = true,
                            compact = true,
                            onClick = {
                                onRecoveryPending(null)
                                onSignedIn(recoveryToShow.identity)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountField(
    label: StringResource,
    value: String,
    enabled: Boolean,
    readOnly: Boolean = false,
    secret: Boolean = false,
    hint: StringResource? = null,
    onChange: (String) -> Unit,
    onDone: (() -> Unit)? = null,
) {
    var visible by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val tint = if (LocalDarkTheme.current) colors.surfaceContainer else Color(0xFFFFF6F0)
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyMedium,
        label = { Text(stringResource(label)) },
        enabled = enabled,
        readOnly = readOnly,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = tint,
            unfocusedContainerColor = tint,
            focusedBorderColor = tripAccent(),
            unfocusedBorderColor = colors.outlineVariant,
        ),
        supportingText = if (hint == null) null else ({ Text(stringResource(hint)) }),
        visualTransformation = if (secret && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (secret) KeyboardType.Password else KeyboardType.Ascii,
            imeAction = if (onDone == null) ImeAction.Next else ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        trailingIcon = if (!secret) null else ({
            val toggle = stringResource(
                when {
                    label == Res.string.account_code -> if (visible) Res.string.account_hide_code else Res.string.account_show_code
                    visible -> Res.string.account_hide
                    else -> Res.string.account_show
                },
            )
            IconButton(onClick = { visible = !visible }, enabled = enabled) {
                Canvas(Modifier.size(20.dp).semantics { contentDescription = toggle }) {
                    val line = 1.6.dp.toPx()
                    val ink = colors.onSurfaceVariant
                    drawOval(
                        ink,
                        topLeft = Offset(0f, size.height * 0.19f),
                        size = size.copy(height = size.height * 0.62f),
                        style = Stroke(line),
                    )
                    drawCircle(ink, size.minDimension * 0.14f)
                    if (!visible) {
                        drawLine(ink, Offset(2.dp.toPx(), 2.dp.toPx()), Offset(18.dp.toPx(), 18.dp.toPx()), line, StrokeCap.Round)
                    }
                }
            }
        }),
    )
}

private fun AccountResult.Failure.message(action: AccountAction): StringResource = when (this) {
    AccountResult.Failure.Invalid -> Res.string.account_invalid
    AccountResult.Failure.Unauthorized -> when (action) {
        AccountAction.Recover -> Res.string.account_incorrect_code
        AccountAction.Reissue -> Res.string.account_reissue_password_error
        else -> Res.string.account_unauthorized
    }
    AccountResult.Failure.Taken -> Res.string.account_taken
    AccountResult.Failure.Throttled -> Res.string.account_throttled
    AccountResult.Failure.Offline -> Res.string.account_offline
    AccountResult.Failure.Unavailable -> Res.string.account_unavailable
}
