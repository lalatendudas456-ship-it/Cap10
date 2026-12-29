package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface Cap10Dao {

    // Driver Profile
    @Query("SELECT * FROM driver_profile WHERE id = 1")
    fun observeProfile(): Flow<DriverProfileEntity?>

    @Query("SELECT * FROM driver_profile WHERE id = 1")
    suspend fun getProfileOnce(): DriverProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: DriverProfileEntity)

    @Query("UPDATE driver_profile SET isOnline = :online WHERE id = 1")
    suspend fun setOnlineStatus(online: Boolean)

    @Query("UPDATE driver_profile SET liveLocationSharing = :enabled WHERE id = 1")
    suspend fun setLiveLocationSharing(enabled: Boolean)

    // Rides
    @Query("SELECT * FROM rides ORDER BY isPriority DESC, createdAt DESC")
    fun observeAllRides(): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE id = :rideId")
    suspend fun getRideById(rideId: Int): RideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRides(rides: List<RideEntity>)

    @Query("UPDATE rides SET status = :status WHERE id = :rideId")
    suspend fun updateRideStatus(rideId: Int, status: String)

    // Payout Transactions
    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<PayoutTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: PayoutTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<PayoutTransactionEntity>)

    // KYC Documents
    @Query("SELECT * FROM kyc_documents ORDER BY CASE docType WHEN 'DL' THEN 1 WHEN 'AADHAAR' THEN 2 WHEN 'PAN' THEN 3 ELSE 4 END")
    fun observeKycDocuments(): Flow<List<KycDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKycDocuments(docs: List<KycDocumentEntity>)

    @Update
    suspend fun updateKycDocument(doc: KycDocumentEntity)

    // Safety Alerts
    @Query("SELECT * FROM safety_alerts ORDER BY createdAt DESC")
    fun observeSafetyAlerts(): Flow<List<SafetyAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyAlert(alert: SafetyAlertEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyAlerts(alerts: List<SafetyAlertEntity>)

    @Query("UPDATE safety_alerts SET status = 'RESOLVED' WHERE id = :alertId")
    suspend fun resolveSafetyAlert(alertId: Int)

    // Community Events
    @Query("SELECT * FROM community_events ORDER BY isFeatured DESC, id ASC")
    fun observeCommunityEvents(): Flow<List<CommunityEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityEvents(events: List<CommunityEventEntity>)

    @Query("UPDATE community_events SET isRsvped = :rsvped, registeredCount = registeredCount + :delta WHERE id = :eventId")
    suspend fun updateEventRsvp(eventId: Int, rsvped: Boolean, delta: Int)
}
