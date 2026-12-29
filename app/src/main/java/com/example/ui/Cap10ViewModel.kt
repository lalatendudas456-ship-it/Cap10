package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Cap10Database
import com.example.data.Cap10Repository
import com.example.data.CommunityEventEntity
import com.example.data.DriverProfileEntity
import com.example.data.KycDocumentEntity
import com.example.data.PayoutTransactionEntity
import com.example.data.RideCategory
import com.example.data.RideEntity
import com.example.data.SafetyAlertEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class Cap10UiState(
    val isLoading: Boolean = true,
    val profile: DriverProfileEntity? = null,
    val allRides: List<RideEntity> = emptyList(),
    val selectedCategory: RideCategory? = null,
    val transactions: List<PayoutTransactionEntity> = emptyList(),
    val kycDocuments: List<KycDocumentEntity> = emptyList(),
    val safetyAlerts: List<SafetyAlertEntity> = emptyList(),
    val communityEvents: List<CommunityEventEntity> = emptyList(),
    val activeLocationStatus: String = "Connaught Place Outer Circle, New Delhi"
) {
    val activeRide: RideEntity?
        get() = allRides.firstOrNull { it.status == "ACTIVE" }

    val availableRides: List<RideEntity>
        get() = allRides
            .filter { it.status == "AVAILABLE" }
            .filter { selectedCategory == null || it.category == selectedCategory.name }

    val completedRides: List<RideEntity>
        get() = allRides.filter { it.status == "COMPLETED" }

    val activeAlerts: List<SafetyAlertEntity>
        get() = safetyAlerts.filter { it.status == "ACTIVE" }

    val verifiedDocCount: Int
        get() = kycDocuments.count { it.status == "VERIFIED" }
}

private data class CoreStreams(
    val profile: DriverProfileEntity?,
    val rides: List<RideEntity>,
    val transactions: List<PayoutTransactionEntity>,
    val kycDocs: List<KycDocumentEntity>,
    val alerts: List<SafetyAlertEntity>
)

class Cap10ViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: Cap10Repository

    private val _selectedCategory = MutableStateFlow<RideCategory?>(null)
    val selectedCategory: StateFlow<RideCategory?> = _selectedCategory.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val uiState: StateFlow<Cap10UiState>

    init {
        val db = Cap10Database.getInstance(application)
        repository = Cap10Repository(db.cap10Dao())

        viewModelScope.launch {
            repository.ensureSeeded()
        }

        val coreFlow = combine(
            repository.profile,
            repository.rides,
            repository.transactions,
            repository.kycDocuments,
            repository.safetyAlerts
        ) { profile, rides, txns, docs, alerts ->
            CoreStreams(profile, rides, txns, docs, alerts)
        }

        uiState = combine(
            coreFlow,
            repository.communityEvents,
            _selectedCategory
        ) { core, events, selectedCat ->
            Cap10UiState(
                isLoading = core.profile == null,
                profile = core.profile,
                allRides = core.rides,
                selectedCategory = selectedCat,
                transactions = core.transactions,
                kycDocuments = core.kycDocs,
                safetyAlerts = core.alerts,
                communityEvents = events
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Cap10UiState(isLoading = true)
        )
    }

    fun selectCategory(category: RideCategory?) {
        _selectedCategory.value = category
    }

    fun toggleOnlineStatus() {
        val current = uiState.value.profile ?: return
        viewModelScope.launch {
            val next = !current.isOnline
            repository.setOnlineStatus(next)
            _toastMessage.emit(
                if (next) "You are ONLINE — accepting all ride types"
                else "You are OFFLINE — paused incoming requests"
            )
        }
    }

    fun toggleLiveLocationSharing(enabled: Boolean) {
        viewModelScope.launch {
            repository.setLiveLocationSharing(enabled)
            _toastMessage.emit(
                if (enabled) "Live GPS sharing active with family & control room"
                else "Live GPS sharing paused"
            )
        }
    }

    fun acceptRide(ride: RideEntity) {
        viewModelScope.launch {
            if (uiState.value.activeRide != null) {
                _toastMessage.emit("Complete your active ride before accepting another.")
                return@launch
            }
            repository.acceptRide(ride.id)
            _toastMessage.emit("Ride accepted! Navigate to pickup point.")
        }
    }

    fun declineRide(ride: RideEntity) {
        viewModelScope.launch {
            repository.declineRide(ride.id)
            _toastMessage.emit("Ride request dismissed")
        }
    }

    fun completeRide(ride: RideEntity) {
        viewModelScope.launch {
            repository.completeRide(ride)
            _toastMessage.emit("Trip completed! +₹${ride.netEarning.toInt()} added to wallet.")
        }
    }

    fun withdrawInstantPayout(amount: Double) {
        viewModelScope.launch {
            val ok = repository.withdrawInstantPayout(amount)
            if (ok) {
                _toastMessage.emit("₹${amount.toInt()} sent instantly to HDFC •••• 4419")
            } else {
                _toastMessage.emit("Insufficient balance for withdrawal")
            }
        }
    }

    fun requestEmergencyAdvance(amount: Double) {
        viewModelScope.launch {
            repository.requestEmergencyAdvance(amount)
            _toastMessage.emit("Emergency support of ₹${amount.toInt()} credited at 0% interest.")
        }
    }

    fun triggerSosAlert(
        alertType: String = "SOS",
        title: String = "Emergency SOS Broadcasted",
        message: String = "Control room, 112 & 12 nearby CAP10 drivers alerted with live GPS."
    ) {
        viewModelScope.launch {
            repository.triggerSafetyAlert(
                alertType = alertType,
                title = title,
                message = message,
                locationLabel = uiState.value.activeLocationStatus,
                nearbyDriversCount = 12
            )
            _toastMessage.emit("SOS sent! Control room & 12 nearby drivers notified.")
        }
    }

    fun resolveSafetyAlert(alertId: Int) {
        viewModelScope.launch {
            repository.resolveSafetyAlert(alertId)
            _toastMessage.emit("Alert marked safe & resolved.")
        }
    }

    fun uploadKycDocument(doc: KycDocumentEntity, uriString: String) {
        viewModelScope.launch {
            repository.uploadAndVerifyKycDoc(doc, uriString)
            _toastMessage.emit("${doc.title} uploaded & auto-verified!")
        }
    }

    fun toggleEventRsvp(event: CommunityEventEntity) {
        viewModelScope.launch {
            val next = !event.isRsvped
            repository.toggleEventRsvp(event)
            _toastMessage.emit(
                if (next) "Seat reserved for ${event.title}"
                else "RSVP cancelled for ${event.title}"
            )
        }
    }
}
