package com.example.travelplanner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.travelplanner.data.trip.LocalTravelerProfile
import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.companion_rohan
import com.example.travelplanner.resources.companions_blogger
import com.example.travelplanner.resources.profile_edit
import com.example.travelplanner.resources.profile_edit_description
import com.example.travelplanner.resources.profile_name
import com.example.travelplanner.resources.profile_name_required
import com.example.travelplanner.resources.profile_role
import com.example.travelplanner.resources.profile_role_required
import com.example.travelplanner.resources.profile_save
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TravelerProfileEditorScreen(
    profile: LocalTravelerProfile?,
    saving: Boolean,
    onSave: (LocalTravelerProfile) -> Unit,
    onBack: () -> Unit,
) {
    val initialName = profile?.name ?: DefaultTravelerName
    val initialRole = profile?.role ?: stringResource(Res.string.companions_blogger)
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var role by rememberSaveable(initialRole) { mutableStateOf(initialRole) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val fieldShape = RoundedCornerShape(14.dp)
    val colors = MaterialTheme.colorScheme
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = colors.surfaceContainerLow,
        unfocusedContainerColor = colors.surfaceContainerLow,
        focusedBorderColor = tripAccent(),
        unfocusedBorderColor = colors.outlineVariant,
    )

    fun submit() {
        if (saving) return
        submitted = true
        if (name.isNotBlank() && role.isNotBlank()) {
            focus.clearFocus()
            onSave(LocalTravelerProfile(name.trim(), role.trim()))
        }
    }

    OrbitFeatureScreen(title = stringResource(Res.string.profile_edit), onBack = onBack, compactHeader = true) {
        Image(
            painterResource(Res.drawable.companion_rohan),
            contentDescription = null,
            modifier = Modifier.align(Alignment.CenterHorizontally).size(64.dp).clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
        Text(
            stringResource(Res.string.profile_edit_description),
            modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(max = 300.dp),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        val nameError = submitted && name.isBlank()
        val roleError = submitted && role.isBlank()
        OutlinedTextField(
            value = name,
            onValueChange = { value ->
                if (value.length <= LocalTravelerProfile.MaxNameLength && value.none { it.isISOControl() }) name = value
            },
            label = { Text(stringResource(Res.string.profile_name)) },
            enabled = !saving,
            isError = nameError,
            supportingText = if (nameError) ({ Text(stringResource(Res.string.profile_name_required)) }) else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = fieldShape,
            colors = fieldColors,
        )
        OutlinedTextField(
            value = role,
            onValueChange = { value ->
                if (value.length <= LocalTravelerProfile.MaxRoleLength && value.none { it.isISOControl() }) role = value
            },
            label = { Text(stringResource(Res.string.profile_role)) },
            enabled = !saving,
            isError = roleError,
            supportingText = if (roleError) ({ Text(stringResource(Res.string.profile_role_required)) }) else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier.fillMaxWidth(),
            shape = fieldShape,
            colors = fieldColors,
        )
        TripPrimaryButton(
            stringResource(Res.string.profile_save),
            enabled = !saving,
            onClick = ::submit,
            planningStep = true,
        )
    }
}
