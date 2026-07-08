package com.kiladarbar.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiladarbar.data.remote.dto.*
import com.kiladarbar.data.repository.CartRepository
import com.kiladarbar.data.repository.NetworkResult
import com.kiladarbar.data.repository.OrderRepository
import com.kiladarbar.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CheckoutUiState(
    val isLoading:         Boolean          = true,
    val cart:              CartDto?         = null,
    val addresses:         List<AddressDto> = emptyList(),
    val selectedAddressId: String?          = null,
    val branchId:          String?          = null,
    val branchName:        String?          = null,
    val instructions:      String           = "",
    val isPlacingOrder:    Boolean          = false,
    val isSavingAddress:   Boolean          = false,
    val showAddAddress:    Boolean          = false,
    val error:             String?          = null,
    val placedOrderId:     String?          = null,
)

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartRepository:  CartRepository,
    private val orderRepository: OrderRepository,
    private val userRepository:  UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val cartD      = async { cartRepository.getCart() }
            val addressesD = async { userRepository.getAddresses() }
            val branchesD  = async { orderRepository.getBranches() }

            val cart      = (cartD.await() as? NetworkResult.Success)?.data
            val addresses = (addressesD.await() as? NetworkResult.Success)?.data.orEmpty()
            val branches  = (branchesD.await() as? NetworkResult.Success)?.data.orEmpty()

            if (cart == null || cart.items.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, error = "Your cart is empty") }
                return@launch
            }
            if (branches.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, error = "Restaurant is currently unavailable") }
                return@launch
            }

            _uiState.update { state ->
                state.copy(
                    isLoading         = false,
                    cart              = cart,
                    addresses         = addresses,
                    selectedAddressId = state.selectedAddressId
                        ?: addresses.firstOrNull { it.isDefault }?.id
                        ?: addresses.firstOrNull()?.id,
                    branchId          = branches.first().id,
                    branchName        = branches.first().name,
                )
            }
        }
    }

    fun selectAddress(id: String)          = _uiState.update { it.copy(selectedAddressId = id) }
    fun setInstructions(value: String)     = _uiState.update { it.copy(instructions = value.take(200)) }
    fun showAddAddress(show: Boolean)      = _uiState.update { it.copy(showAddAddress = show) }
    fun dismissError()                     = _uiState.update { it.copy(error = null) }

    fun addAddress(request: CreateAddressRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAddress = true) }
            when (val result = userRepository.addAddress(request)) {
                is NetworkResult.Success -> _uiState.update { state ->
                    state.copy(
                        isSavingAddress   = false,
                        showAddAddress    = false,
                        addresses         = state.addresses + result.data,
                        selectedAddressId = result.data.id,
                    )
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(isSavingAddress = false, error = result.message)
                }
                else -> _uiState.update { it.copy(isSavingAddress = false) }
            }
        }
    }

    fun placeOrder() {
        val state = _uiState.value
        val cart = state.cart ?: return
        val branchId = state.branchId ?: return

        if (state.selectedAddressId == null) {
            _uiState.update { it.copy(error = "Please select a delivery address") }
            return
        }
        if (state.isPlacingOrder) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPlacingOrder = true, error = null) }

            val request = PlaceOrderRequest(
                branchId             = branchId,
                orderType            = "DELIVERY",
                items                = cart.items.map {
                    OrderItemRequest(
                        menuItemId         = it.menuItemId,
                        quantity           = it.quantity,
                        specialInstruction = it.specialInstruction,
                    )
                },
                deliveryAddressId    = state.selectedAddressId,
                couponCode           = cart.appliedCoupon,
                deliveryInstructions = state.instructions.ifBlank { null },
                paymentMethod        = "COD",
            )

            when (val result = orderRepository.placeOrder(request)) {
                is NetworkResult.Success -> {
                    cartRepository.clearCart()
                    _uiState.update {
                        it.copy(isPlacingOrder = false, placedOrderId = result.data.id)
                    }
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(isPlacingOrder = false, error = result.message)
                }
                else -> _uiState.update { it.copy(isPlacingOrder = false) }
            }
        }
    }
}
