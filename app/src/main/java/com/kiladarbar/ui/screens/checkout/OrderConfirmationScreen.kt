package com.kiladarbar.ui.screens.checkout

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiladarbar.data.remote.dto.OrderDto
import com.kiladarbar.data.repository.NetworkResult
import com.kiladarbar.data.repository.OrderRepository
import com.kiladarbar.ui.components.GhostButton
import com.kiladarbar.ui.components.GoldButton
import com.kiladarbar.ui.components.GoldDivider
import com.kiladarbar.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderConfirmationViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _order = MutableStateFlow<OrderDto?>(null)
    val order = _order.asStateFlow()

    fun load(orderId: String) {
        if (_order.value != null) return
        viewModelScope.launch {
            val result = orderRepository.getOrder(orderId)
            if (result is NetworkResult.Success) _order.value = result.data
        }
    }
}

@Composable
fun OrderConfirmationScreen(
    orderId:            String,
    onTrackOrder:       (String) -> Unit,
    onContinueShopping: () -> Unit,
    viewModel:          OrderConfirmationViewModel = hiltViewModel(),
) {
    val order by viewModel.order.collectAsState()
    LaunchedEffect(orderId) { viewModel.load(orderId) }

    // Entry animation for the golden seal
    val sealScale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        sealScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 180f))
    }
    val ringTransition = rememberInfiniteTransition(label = "ring")
    val ringAlpha by ringTransition.animateFloat(
        initialValue = 0.5f, targetValue = 0.15f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "ringAlpha",
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Obsidian),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(56.dp))

            // Golden seal
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(140.dp)
                        .scale(sealScale.value)
                        .clip(CircleShape)
                        .border(1.dp, Gold.copy(alpha = ringAlpha), CircleShape)
                )
                Box(
                    Modifier
                        .size(112.dp)
                        .scale(sealScale.value)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(listOf(GoldLight, Gold, GoldDeep))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Check, null,
                        tint = Obsidian,
                        modifier = Modifier.size(56.dp),
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            Text(
                "ORDER CONFIRMED",
                color = Gold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Your royal feast is being prepared",
                color = IvoryDim,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(32.dp))

            // Order summary card
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Surface1)
                    .border(1.dp, GoldBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ConfirmationRow("Order Number", order?.orderNumber ?: "…")
                order?.estimatedMinutes?.let {
                    ConfirmationRow("Estimated Delivery", "$it–${it + 10} mins")
                }
                order?.deliveryAddress?.let { ConfirmationRow("Deliver To", it) }
                GoldDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Pay on Delivery", color = Ivory, fontWeight = FontWeight.Bold)
                        Text("Cash only", color = IvoryDim, fontSize = 12.sp)
                    }
                    Text(
                        order?.let { "₹${"%.0f".format(it.totalAmount)}" } ?: "…",
                        color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    )
                }
                order?.deliveryInfo?.deliveryOtp?.let { otp ->
                    GoldDivider()
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Delivery OTP", color = Ivory, fontWeight = FontWeight.SemiBold)
                            Text("Share with your delivery partner", color = IvoryDim, fontSize = 12.sp)
                        }
                        Text(
                            otp,
                            color = Gold, fontSize = 22.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 6.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(36.dp))

            GoldButton(
                text = "Track Order",
                onClick = { onTrackOrder(orderId) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            GhostButton(
                text = "Continue Shopping",
                onClick = onContinueShopping,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ConfirmationRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, color = IvoryDim, fontSize = 14.sp)
        Spacer(Modifier.width(16.dp))
        Text(
            value, color = Ivory, fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}
