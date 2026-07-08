package com.kiladarbar.ui.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kiladarbar.data.remote.dto.AddressDto
import com.kiladarbar.data.remote.dto.CartDto
import com.kiladarbar.data.remote.dto.CreateAddressRequest
import com.kiladarbar.ui.components.*
import com.kiladarbar.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onBack:        () -> Unit,
    onOrderPlaced: (orderId: String) -> Unit,
    viewModel:     CheckoutViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    // Navigate exactly once when the order lands
    LaunchedEffect(uiState.placedOrderId) {
        uiState.placedOrderId?.let(onOrderPlaced)
    }

    if (uiState.showAddAddress) {
        AddAddressSheet(
            isSaving  = uiState.isSavingAddress,
            onSave    = viewModel::addAddress,
            onDismiss = { viewModel.showAddAddress(false) },
        )
    }

    Scaffold(
        containerColor = Obsidian,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "CHECKOUT",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ivory,
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Gold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Obsidian),
            )
        },
        bottomBar = {
            uiState.cart?.let { cart ->
                PlaceOrderBar(
                    total     = cart.totalAmount,
                    isPlacing = uiState.isPlacingOrder,
                    enabled   = uiState.selectedAddressId != null && !uiState.isPlacingOrder,
                    onPlace   = viewModel::placeOrder,
                )
            }
        },
    ) { padding ->
        when {
            uiState.isLoading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator(color = Gold) }

            uiState.cart == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(uiState.error ?: "Your cart is empty", color = IvoryDim)
                    Spacer(Modifier.height(16.dp))
                    GhostButton("Go Back", onClick = onBack)
                }
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    AddressSection(
                        addresses  = uiState.addresses,
                        selectedId = uiState.selectedAddressId,
                        onSelect   = viewModel::selectAddress,
                        onAddNew   = { viewModel.showAddAddress(true) },
                    )
                }
                item {
                    OrderItemsSection(cart = uiState.cart!!)
                }
                item {
                    InstructionsSection(
                        value    = uiState.instructions,
                        onChange = viewModel::setInstructions,
                    )
                }
                item {
                    PaymentSection()
                }
                item {
                    BillSection(cart = uiState.cart!!)
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }

    // Non-blocking error snackbar substitute
    uiState.error?.takeIf { uiState.cart != null }?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            containerColor   = Surface1,
            title   = { Text("Oops", color = Ivory) },
            text    = { Text(message, color = IvoryDim) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) { Text("OK", color = Gold) }
            },
        )
    }
}

/* ── Delivery address ── */

@Composable
private fun AddressSection(
    addresses:  List<AddressDto>,
    selectedId: String?,
    onSelect:   (String) -> Unit,
    onAddNew:   () -> Unit,
) {
    Column {
        EyebrowLabel("DELIVER TO")
        Spacer(Modifier.height(12.dp))

        if (addresses.isEmpty()) {
            LuxuryCard(onClick = onAddNew) {
                Row(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.LocationOn, null, tint = Gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Add a delivery address", color = Ivory, fontWeight = FontWeight.SemiBold)
                        Text("We need to know where the feast goes",
                            color = IvoryDim, fontSize = 13.sp)
                    }
                    Icon(Icons.Default.Add, null, tint = Gold)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                addresses.forEach { address ->
                    AddressCard(
                        address    = address,
                        isSelected = address.id == selectedId,
                        onClick    = { address.id?.let(onSelect) },
                    )
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onAddNew)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Add, null, tint = Gold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add New Address", color = Gold, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun AddressCard(
    address:    AddressDto,
    isSelected: Boolean,
    onClick:    () -> Unit,
) {
    val borderColor = if (isSelected) Gold else GoldBorder
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Radio
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(1.5.dp, if (isSelected) Gold else IvoryDim, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (isSelected) Box(Modifier.size(10.dp).clip(CircleShape).background(Gold))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    address.label?.uppercase() ?: "ADDRESS",
                    color = Gold, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp,
                )
                if (address.isDefault) {
                    Spacer(Modifier.width(8.dp))
                    Text("DEFAULT", color = IvoryDim, fontSize = 10.sp, letterSpacing = 1.sp)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                buildString {
                    append(address.addressLine1)
                    address.addressLine2?.takeIf { it.isNotBlank() }?.let { append(", $it") }
                    append(", ${address.city} - ${address.pincode}")
                },
                color = Ivory, fontSize = 14.sp, lineHeight = 20.sp,
            )
        }
    }
}

/* ── Order items ── */

@Composable
private fun OrderItemsSection(cart: CartDto) {
    Column {
        EyebrowLabel("YOUR ORDER")
        Spacer(Modifier.height(12.dp))
        LuxuryCard {
            Column(Modifier.padding(16.dp)) {
                cart.items.forEachIndexed { index, item ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "${item.quantity}×",
                            color = Gold, fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(36.dp),
                        )
                        Text(item.name, color = Ivory, modifier = Modifier.weight(1f), fontSize = 14.sp)
                        Text("₹${"%.0f".format(item.totalPrice)}", color = Ivory, fontSize = 14.sp)
                    }
                    if (index != cart.items.lastIndex) GoldDivider()
                }
            }
        }
    }
}

/* ── Instructions ── */

@Composable
private fun InstructionsSection(value: String, onChange: (String) -> Unit) {
    Column {
        EyebrowLabel("DELIVERY INSTRUCTIONS")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ring the bell, leave at the gate…", color = IvoryDim, fontSize = 14.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = Gold,
                unfocusedBorderColor = GoldBorder,
                focusedTextColor     = Ivory,
                unfocusedTextColor   = Ivory,
                cursorColor          = Gold,
            ),
            shape = RoundedCornerShape(14.dp),
            maxLines = 3,
        )
    }
}

/* ── Payment — COD only ── */

@Composable
private fun PaymentSection() {
    Column {
        EyebrowLabel("PAYMENT METHOD")
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Surface1)
                .border(1.5.dp, Gold, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Gold.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Payments, null, tint = Gold, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Cash on Delivery", color = Ivory, fontWeight = FontWeight.SemiBold)
                Text("Pay in cash when your order arrives", color = IvoryDim, fontSize = 13.sp)
            }
            Box(
                Modifier.size(22.dp).clip(CircleShape).background(Gold),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Check, null, tint = Obsidian, modifier = Modifier.size(14.dp))
            }
        }
    }
}

/* ── Bill details ── */

@Composable
private fun BillSection(cart: CartDto) {
    Column {
        EyebrowLabel("BILL DETAILS")
        Spacer(Modifier.height(12.dp))
        LuxuryCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BillRow("Item Total", cart.subtotal)
                if (cart.discountAmount > 0) BillRow("Discount", -cart.discountAmount, valueColor = Gold)
                BillRow("GST (5%)", cart.gstAmount)
                BillRow(
                    "Delivery Charge",
                    cart.deliveryCharge,
                    valueColor = if (cart.deliveryCharge == 0.0) Gold else Ivory,
                    zeroLabel  = "FREE",
                )
                GoldDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("To Pay (Cash)", color = Ivory, fontWeight = FontWeight.Bold)
                    Text("₹${"%.0f".format(cart.totalAmount)}", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    amount: Double,
    valueColor: Color = Ivory,
    zeroLabel: String? = null,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = IvoryDim, fontSize = 14.sp)
        Text(
            if (amount == 0.0 && zeroLabel != null) zeroLabel
            else "₹${"%.2f".format(kotlin.math.abs(amount)).removeSuffix(".00")}"
                .let { if (amount < 0) "− $it" else it },
            color = valueColor, fontSize = 14.sp,
        )
    }
}

/* ── Bottom bar ── */

@Composable
private fun PlaceOrderBar(
    total:     Double,
    isPlacing: Boolean,
    enabled:   Boolean,
    onPlace:   () -> Unit,
) {
    Surface(color = Surface1, shadowElevation = 12.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("₹${"%.0f".format(total)}", color = Ivory,
                    fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Cash on Delivery", color = Gold, fontSize = 12.sp)
            }
            Spacer(Modifier.width(20.dp))
            Box(Modifier.weight(1f)) {
                if (isPlacing) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Gold.copy(alpha = 0.35f))
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = Obsidian, strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    GoldButton(
                        text = "Place Order",
                        onClick = onPlace,
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/* ── Add address bottom sheet ── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAddressSheet(
    isSaving:  Boolean,
    onSave:    (CreateAddressRequest) -> Unit,
    onDismiss: () -> Unit,
) {
    var label by remember { mutableStateOf("Home") }
    var line1 by remember { mutableStateOf("") }
    var line2 by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var stateName by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }

    val valid = line1.isNotBlank() && city.isNotBlank() &&
                stateName.isNotBlank() && pincode.length == 6

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = Surface1,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Add New Address", color = Ivory,
                fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Home", "Work", "Other").forEach { option ->
                    val selected = label == option
                    Text(
                        option,
                        color = if (selected) Obsidian else IvoryDim,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) Gold else Surface2)
                            .clickable { label = option }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }

            AddressField(line1, { line1 = it }, "House / Flat / Street *")
            AddressField(line2, { line2 = it }, "Area / Sector (optional)")
            AddressField(landmark, { landmark = it }, "Landmark (optional)")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AddressField(city, { city = it }, "City *", Modifier.weight(1f))
                AddressField(stateName, { stateName = it }, "State *", Modifier.weight(1f))
            }
            AddressField(
                pincode,
                { if (it.length <= 6 && it.all(Char::isDigit)) pincode = it },
                "Pincode *",
            )

            Spacer(Modifier.height(4.dp))
            GoldButton(
                text = if (isSaving) "Saving…" else "Save Address",
                enabled = valid && !isSaving,
                onClick = {
                    onSave(
                        CreateAddressRequest(
                            label        = label,
                            addressLine1 = line1.trim(),
                            addressLine2 = line2.trim().ifBlank { null },
                            landmark     = landmark.trim().ifBlank { null },
                            city         = city.trim(),
                            state        = stateName.trim(),
                            pincode      = pincode,
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AddressField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        placeholder = { Text(placeholder, color = IvoryDim, fontSize = 14.sp) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = Gold,
            unfocusedBorderColor = GoldBorder,
            focusedTextColor     = Ivory,
            unfocusedTextColor   = Ivory,
            cursorColor          = Gold,
        ),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
    )
}
