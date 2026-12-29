package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RideCategory(val label: String, val badge: String) {
    NORMAL("City Ride", "CITY"),
    MEDICAL("Medical SOS", "PRIORITY"),
    OUTSTATION("Outstation", "HIGHWAY"),
    RENTAL("Hourly Rental", "RENTAL"),
    MULTI_DAY("Multi-Day Tour", "TOUR")
}

enum class RideStatus {
    AVAILABLE,
    ACTIVE,
    COMPLETED,
    DECLINED
}

enum class WelfareTier(
    val displayName: String,
    val commissionPercent: Int,
    val minRides: Int,
    val minRating: Double,
    val monthlyBonus: Int,
    val fuelDiscountPercent: Int
) {
    BRONZE("Bronze", 18, 0, 4.0, 1000, 2),
    SILVER("Silver", 14, 150, 4.5, 3500, 4),
    GOLD("Gold", 10, 350, 4.75, 7500, 6),
    PLATINUM("Platinum", 7, 650, 4.9, 15000, 8)
}

enum class KycStatus(val label: String) {
    VERIFIED("Verified"),
    PENDING("Under Review"),
    ACTION_REQUIRED("Upload Required")
}

@Entity(tableName = "driver_profile")
data class DriverProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val driverCode: String,
    val phone: String,
    val city: String,
    val vehicleModel: String,
    val vehicleNumber: String,
    val rating: Double,
    val totalRides: Int,
    val completedThisMonth: Int,
    val isOnline: Boolean,
    val currentTier: String,
    val walletBalance: Double,
    val todayEarnings: Double,
    val fuelCashbackBalance: Double,
    val fuelPassCode: String,
    val liveLocationSharing: Boolean,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val autoApprovalScore: Int,
    val approvedStatus: String
)

@Entity(tableName = "rides")
data class RideEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val status: String,
    val passengerName: String,
    val passengerRating: Double,
    val pickupAddress: String,
    val dropAddress: String,
    val distanceKm: Double,
    val durationLabel: String,
    val baseFare: Double,
    val distanceFare: Double,
    val bonusFare: Double,
    val platformFee: Double,
    val netEarning: Double,
    val isPriority: Boolean,
    val notes: String,
    val scheduledTime: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class PayoutTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val category: String, // RIDE_EARNING, INSTANT_PAYOUT, FUEL_DISCOUNT, TIER_BONUS, EMERGENCY_ADVANCE
    val amount: Double,
    val isCredit: Boolean,
    val status: String, // COMPLETED, PROCESSING
    val referenceCode: String,
    val timestampLabel: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "kyc_documents")
data class KycDocumentEntity(
    @PrimaryKey val docType: String, // DL, AADHAAR, PAN, BACKGROUND_CHECK
    val title: String,
    val subtitle: String,
    val docNumberMasked: String,
    val status: String,
    val uploadedUri: String? = null,
    val autoCheckNote: String,
    val lastUpdatedLabel: String
)

@Entity(tableName = "safety_alerts")
data class SafetyAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alertType: String, // SOS, DRIVER_HEALTH, PASSENGER_MISBEHAVIOR, BREAKDOWN
    val title: String,
    val message: String,
    val locationLabel: String,
    val nearbyDriversNotified: Int,
    val status: String, // ACTIVE, RESOLVED
    val timestampLabel: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_events")
data class CommunityEventEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val subtitle: String,
    val category: String,
    val dateLabel: String,
    val timeLabel: String,
    val venue: String,
    val city: String,
    val capacity: Int,
    val registeredCount: Int,
    val isRsvped: Boolean,
    val isFeatured: Boolean
)
