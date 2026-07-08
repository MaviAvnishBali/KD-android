package com.kiladarbar.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiladarbar.data.local.SessionManager
import com.kiladarbar.data.remote.dto.CreateAddressRequest
import com.kiladarbar.data.remote.dto.UpdateProfileRequest
import com.kiladarbar.data.repository.NetworkResult
import com.kiladarbar.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompleteProfileForm(
    val name:     String = "",
    val email:    String = "",
    val line1:    String = "",
    val line2:    String = "",
    val landmark: String = "",
    val city:     String = "",
    val state:    String = "",
    val pincode:  String = "",
)

data class CompleteProfileUiState(
    val visible:    Boolean = false,
    val submitting: Boolean = false,
    val error:      String? = null,
    val form:       CompleteProfileForm = CompleteProfileForm(),
)

/**
 * Drives the "Complete your profile" bottom sheet on Home. Shown once per app
 * launch to a logged-in (non-guest) user whose profile has no name yet — i.e.
 * someone who signed in with phone OTP and hasn't filled their details.
 * Skippable: dismissing hides it for this session; it re-prompts next launch
 * while the profile stays incomplete.
 */
@HiltViewModel
class CompleteProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompleteProfileUiState())
    val uiState = _uiState.asStateFlow()

    init { checkProfile() }

    private fun checkProfile() {
        viewModelScope.launch {
            if (sessionManager.isGuest()) return@launch
            when (val r = userRepository.getProfile()) {
                is NetworkResult.Success -> {
                    val p = r.data
                    if (p.name.isNullOrBlank()) {
                        _uiState.update {
                            it.copy(
                                visible = true,
                                form = it.form.copy(email = p.email ?: ""),
                            )
                        }
                    }
                }
                else -> Unit // network error/offline → don't nag
            }
        }
    }

    fun updateForm(transform: (CompleteProfileForm) -> CompleteProfileForm) =
        _uiState.update { it.copy(form = transform(it.form), error = null) }

    /** Skip for now — hides for this session, re-prompts on next launch. */
    fun skip() = _uiState.update { it.copy(visible = false) }

    fun submit() {
        val f = _uiState.value.form
        val name = f.name.trim()
        val email = f.email.trim()

        if (name.isBlank()) {
            _uiState.update { it.copy(error = "Please enter your name") }
            return
        }
        if (email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(error = "Please enter a valid email") }
            return
        }

        // Address is optional; if any part is started, require the essentials.
        val wantsAddress = f.line1.isNotBlank() || f.city.isNotBlank() ||
                f.state.isNotBlank() || f.pincode.isNotBlank()
        if (wantsAddress) {
            when {
                f.line1.isBlank()          -> return err("Enter the address line")
                f.city.isBlank()           -> return err("Enter the city")
                f.state.isBlank()          -> return err("Enter the state")
                f.pincode.length != 6      -> return err("Enter a valid 6-digit pincode")
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(submitting = true, error = null) }

            val profileRes = userRepository.updateProfile(
                UpdateProfileRequest(name = name, email = email.ifBlank { null })
            )
            if (profileRes is NetworkResult.Error) {
                _uiState.update { it.copy(submitting = false, error = profileRes.message) }
                return@launch
            }

            if (wantsAddress) {
                val addrRes = userRepository.addAddress(
                    CreateAddressRequest(
                        label        = "Home",
                        addressLine1 = f.line1.trim(),
                        addressLine2 = f.line2.trim().ifBlank { null },
                        landmark     = f.landmark.trim().ifBlank { null },
                        city         = f.city.trim(),
                        state        = f.state.trim(),
                        pincode      = f.pincode.trim(),
                    )
                )
                if (addrRes is NetworkResult.Error) {
                    // Name/email were saved; surface the address error but keep the sheet open.
                    _uiState.update { it.copy(submitting = false, error = "Saved your details, but address failed: ${addrRes.message}") }
                    return@launch
                }
            }

            // Keep the session name in sync so we don't re-prompt.
            sessionManager.updateUserName(name)
            _uiState.update { it.copy(submitting = false, visible = false) }
        }
    }

    private fun err(msg: String) = _uiState.update { it.copy(error = msg) }
}
