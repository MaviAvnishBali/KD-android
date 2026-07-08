package com.kiladarbar.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kiladarbar.ui.components.GoldButton
import com.kiladarbar.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteProfileSheet(viewModel: CompleteProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    if (!state.visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val f = state.form

    ModalBottomSheet(
        onDismissRequest = viewModel::skip,
        sheetState       = sheetState,
        containerColor   = Surface1,
        shape            = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("👑", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Complete your profile",
                style = MaterialTheme.typography.titleLarge,
                color = Ivory,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Tell us a bit about you so we can personalise your orders and deliver to the right place.",
                style = MaterialTheme.typography.bodySmall,
                color = IvoryDim.copy(0.65f),
            )

            Field("Full Name", f.name, Icons.Filled.Person, KeyboardType.Text) { v ->
                viewModel.updateForm { it.copy(name = v) }
            }
            Field("Email (optional)", f.email, Icons.Filled.Email, KeyboardType.Email) { v ->
                viewModel.updateForm { it.copy(email = v) }
            }

            Text(
                "Delivery Address (optional)",
                style = MaterialTheme.typography.labelMedium,
                color = Gold.copy(0.8f),
                modifier = Modifier.padding(top = 4.dp),
            )
            Field("Flat / House / Street", f.line1, Icons.Filled.Home, KeyboardType.Text) { v ->
                viewModel.updateForm { it.copy(line1 = v) }
            }
            Field("Area / Locality (optional)", f.line2, Icons.Filled.LocationCity, KeyboardType.Text) { v ->
                viewModel.updateForm { it.copy(line2 = v) }
            }
            Field("Landmark (optional)", f.landmark, Icons.Filled.Place, KeyboardType.Text) { v ->
                viewModel.updateForm { it.copy(landmark = v) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    Field("City", f.city, Icons.Filled.LocationCity, KeyboardType.Text) { v ->
                        viewModel.updateForm { it.copy(city = v) }
                    }
                }
                Box(Modifier.weight(1f)) {
                    Field("State", f.state, Icons.Filled.Map, KeyboardType.Text) { v ->
                        viewModel.updateForm { it.copy(state = v) }
                    }
                }
            }
            Field("Pincode", f.pincode, Icons.Filled.Pin, KeyboardType.Number) { v ->
                if (v.length <= 6) viewModel.updateForm { it.copy(pincode = v.filter(Char::isDigit)) }
            }

            state.error?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCF6679))
            }

            Spacer(Modifier.height(4.dp))
            GoldButton(
                text     = if (state.submitting) "Saving…" else "Save & Continue",
                onClick  = viewModel::submit,
                enabled  = !state.submitting,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                onClick  = viewModel::skip,
                enabled  = !state.submitting,
                modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
            ) {
                if (state.submitting) {
                    CircularProgressIndicator(Modifier.size(16.dp), color = Gold, strokeWidth = 2.dp)
                } else {
                    Text("Skip for now", color = IvoryDim.copy(0.6f))
                }
            }
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    icon: ImageVector,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface2)
            .border(1.dp, GoldBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, null, tint = Gold.copy(0.7f), modifier = Modifier.size(16.dp))
        BasicTextField(
            value         = value,
            onValueChange = onValueChange,
            modifier      = Modifier.weight(1f),
            textStyle     = MaterialTheme.typography.bodyMedium.copy(color = Ivory),
            singleLine    = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = IvoryDim.copy(0.3f))
                    }
                    inner()
                }
            },
        )
    }
}
