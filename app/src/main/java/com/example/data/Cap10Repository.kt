package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Cap10Repository(private val dao: Cap10Dao) {
    val profile: Flow<DriverProfileEntity?> = dao.observeProfile()
    val rides: Flow<List<RideEntity>> = dao.observeAllRides()
    val transactions: Flow<List<PayoutTransactionEntity>> = dao.observeTransactions()
    val kycDocuments: Flow<List<KycDocumentEntity>> = dao.observeKycDocuments()
    val safetyAlerts: Flow<List<SafetyAlertEntity>> = dao.observeSafetyAlerts()
    val communityEvents: Flow<List<CommunityEventEntity>> = dao.observeCommunityEvents()

    suspend fun ensureSeeded() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(SeedData.defaultProfile)
            dao.insertRides(SeedData.initialRides())
            dao.insertTransactions(SeedData.initialTransactions())
            dao.insertKycDocuments(SeedData.initialKycDocs())
            dao.insertSafetyAlerts(SeedData.initialSafetyAlerts())
            dao.insertCommunityEvents(SeedData.initialCommunityEvents())
        }
    }

    suspend fun setOnlineStatus(online: Boolean) = dao.setOnlineStatus(online)

    suspend fun setLiveLocationSharing(enabled: Boolean) = dao.setLiveLocationSharing(enabled)

    suspend fun acceptRide(rideId: Int) {
        dao.updateRideStatus(rideId, RideStatus.ACTIVE.name)
    }

    suspend fun declineRide(rideId: Int) {
        dao.updateRideStatus(rideId, RideStatus.DECLINED.name)
    }

    suspend fun completeRide(ride: RideEntity) {
        dao.updateRideStatus(ride.id, RideStatus.COMPLETED.name)
        val current = dao.getProfileOnce() ?: return
        val newTotalRides = current.totalRides + 1
        val newMonthRides = current.completedThisMonth + 1
        val updatedTier = computeTier(newTotalRides, current.rating)
        val updatedProfile = current.copy(
            totalRides = newTotalRides,
            completedThisMonth = newMonthRides,
            walletBalance = current.walletBalance + ride.netEarning,
            todayEarnings = current.todayEarnings + ride.netEarning,
            currentTier = updatedTier.name
        )
        dao.upsertProfile(updatedProfile)
        dao.insertTransaction(
            PayoutTransactionEntity(
                title = "${categoryLabel(ride.category)} • ${ride.passengerName}",
                subtitle = "${ride.pickupAddress.substringBefore(",")} → ${ride.dropAddress.substringBefore(",")}",
                category = "RIDE_EARNING",
                amount = ride.netEarning,
                isCredit = true,
                status = "COMPLETED",
                referenceCode = "CAP10-R${1000 + ride.id}",
                timestampLabel = nowTimeLabel()
            )
        )
    }

    suspend fun withdrawInstantPayout(amount: Double): Boolean {
        val current = dao.getProfileOnce() ?: return false
        if (amount <= 0.0 || amount > current.walletBalance) return false
        dao.upsertProfile(current.copy(walletBalance = current.walletBalance - amount))
        dao.insertTransaction(
            PayoutTransactionEntity(
                title = "Instant Payout to HDFC",
                subtitle = "IMPS transfer •••• 4419 • 0s hold",
                category = "INSTANT_PAYOUT",
                amount = amount,
                isCredit = false,
                status = "COMPLETED",
                referenceCode = "IMPS-${(10000..99999).random()}",
                timestampLabel = nowTimeLabel()
            )
        )
        return true
    }

    suspend fun requestEmergencyAdvance(amount: Double) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(walletBalance = current.walletBalance + amount))
        dao.insertTransaction(
            PayoutTransactionEntity(
                title = "Emergency Support Advance",
                subtitle = "0% interest • Repay in 4 weekly splits",
                category = "EMERGENCY_ADVANCE",
                amount = amount,
                isCredit = true,
                status = "COMPLETED",
                referenceCode = "SUP-${(1000..9999).random()}",
                timestampLabel = nowTimeLabel()
            )
        )
    }

    suspend fun triggerSafetyAlert(
        alertType: String,
        title: String,
        message: String,
        locationLabel: String,
        nearbyDriversCount: Int
    ) {
        dao.insertSafetyAlert(
            SafetyAlertEntity(
                alertType = alertType,
                title = title,
                message = message,
                locationLabel = locationLabel,
                nearbyDriversNotified = nearbyDriversCount,
                status = "ACTIVE",
                timestampLabel = nowTimeLabel()
            )
        )
    }

    suspend fun resolveSafetyAlert(alertId: Int) = dao.resolveSafetyAlert(alertId)

    suspend fun uploadAndVerifyKycDoc(doc: KycDocumentEntity, uriString: String) {
        val updated = doc.copy(
            status = KycStatus.VERIFIED.name,
            uploadedUri = uriString,
            autoCheckNote = "Automated OCR & registry match passed",
            lastUpdatedLabel = "Verified ${todayDateLabel()}"
        )
        dao.updateKycDocument(updated)
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(
            current.copy(
                autoApprovalScore = (current.autoApprovalScore + 4).coerceAtMost(100),
                approvedStatus = "100% Auto-Verified"
            )
        )
    }

    suspend fun toggleEventRsvp(event: CommunityEventEntity) {
        val newRsvped = !event.isRsvped
        val delta = if (newRsvped) 1 else -1
        dao.updateEventRsvp(event.id, newRsvped, delta)
    }

    private fun computeTier(totalRides: Int, rating: Double): WelfareTier {
        return when {
            totalRides >= WelfareTier.PLATINUM.minRides && rating >= WelfareTier.PLATINUM.minRating -> WelfareTier.PLATINUM
            totalRides >= WelfareTier.GOLD.minRides && rating >= WelfareTier.GOLD.minRating -> WelfareTier.GOLD
            totalRides >= WelfareTier.SILVER.minRides && rating >= WelfareTier.SILVER.minRating -> WelfareTier.SILVER
            else -> WelfareTier.BRONZE
        }
    }

    private fun categoryLabel(category: String): String =
        runCatching { RideCategory.valueOf(category).label }.getOrDefault("Ride")

    private fun nowTimeLabel(): String =
        "Today, " + SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date())

    private fun todayDateLabel(): String =
        SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(Date())
}
