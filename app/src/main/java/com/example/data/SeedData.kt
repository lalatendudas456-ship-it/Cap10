package com.example.data

object SeedData {
    val defaultProfile = DriverProfileEntity(
        id = 1,
        name = "Rajesh Verma",
        driverCode = "CAP10-DL-4829",
        phone = "+91 98110 44219",
        city = "New Delhi NCR",
        vehicleModel = "Maruti Dzire Tour S (CNG)",
        vehicleNumber = "DL 1R TB 4829",
        rating = 4.86,
        totalRides = 412,
        completedThisMonth = 94,
        isOnline = true,
        currentTier = WelfareTier.GOLD.name,
        walletBalance = 6840.0,
        todayEarnings = 1920.0,
        fuelCashbackBalance = 485.0,
        fuelPassCode = "CAP10-FUEL-8842",
        liveLocationSharing = true,
        emergencyContactName = "Sunita Verma (Wife)",
        emergencyContactPhone = "+91 98110 99012",
        autoApprovalScore = 96,
        approvedStatus = "Verified Partner"
    )

    fun initialRides(): List<RideEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            RideEntity(
                category = RideCategory.MEDICAL.name,
                status = RideStatus.AVAILABLE.name,
                passengerName = "Dr. Ananya Sharma",
                passengerRating = 4.95,
                pickupAddress = "Sector 18 Metro Gate 2, Noida",
                dropAddress = "Max Super Speciality Hospital, Saket",
                distanceKm = 18.4,
                durationLabel = "34 min • Priority Lane",
                baseFare = 120.0,
                distanceFare = 380.0,
                bonusFare = 150.0,
                platformFee = 0.0,
                netEarning = 650.0,
                isPriority = true,
                notes = "Medical transport • 0% platform commission",
                scheduledTime = "Immediate Pickup",
                createdAt = now - 60_000L
            ),
            RideEntity(
                category = RideCategory.NORMAL.name,
                status = RideStatus.AVAILABLE.name,
                passengerName = "Vikram Malhotra",
                passengerRating = 4.82,
                pickupAddress = "Connaught Place Block B, Delhi",
                dropAddress = "IGI Airport Terminal 3",
                distanceKm = 16.2,
                durationLabel = "38 min",
                baseFare = 65.0,
                distanceFare = 315.0,
                bonusFare = 45.0,
                platformFee = 38.0,
                netEarning = 387.0,
                isPriority = false,
                notes = "Airport surge bonus included",
                scheduledTime = "2 min away",
                createdAt = now - 120_000L
            ),
            RideEntity(
                category = RideCategory.OUTSTATION.name,
                status = RideStatus.AVAILABLE.name,
                passengerName = "Meera & Family",
                passengerRating = 4.91,
                pickupAddress = "CyberHub Tower C, Gurugram",
                dropAddress = "Jaipur Pink City (One-Way)",
                distanceKm = 248.0,
                durationLabel = "4 hr 40 min",
                baseFare = 450.0,
                distanceFare = 3420.0,
                bonusFare = 380.0,
                platformFee = 387.0,
                netEarning = 3863.0,
                isPriority = false,
                notes = "Toll & state tax extra • Driver allowance ₹400",
                scheduledTime = "Today, 6:30 PM",
                createdAt = now - 180_000L
            ),
            RideEntity(
                category = RideCategory.RENTAL.name,
                status = RideStatus.AVAILABLE.name,
                passengerName = "Arjun Kapoor",
                passengerRating = 4.78,
                pickupAddress = "Aerocity Business Park",
                dropAddress = "8 Hr / 80 km Local Package",
                distanceKm = 80.0,
                durationLabel = "8 Hours Package",
                baseFare = 300.0,
                distanceFare = 1480.0,
                bonusFare = 120.0,
                platformFee = 178.0,
                netEarning = 1722.0,
                isPriority = false,
                notes = "Corporate meetings • Multiple stops",
                scheduledTime = "Tomorrow, 9:00 AM",
                createdAt = now - 240_000L
            ),
            RideEntity(
                category = RideCategory.MULTI_DAY.name,
                status = RideStatus.AVAILABLE.name,
                passengerName = "Priya Deshmukh",
                passengerRating = 4.94,
                pickupAddress = "Vasant Kunj Enclave, Delhi",
                dropAddress = "Agra • Mathura • Vrindavan (3 Days)",
                distanceKm = 490.0,
                durationLabel = "3 Days / 2 Nights",
                baseFare = 1200.0,
                distanceFare = 7600.0,
                bonusFare = 950.0,
                platformFee = 880.0,
                netEarning = 8870.0,
                isPriority = false,
                notes = "Hotel stay + ₹500/day driver food allowance",
                scheduledTime = "Fri, 6:00 AM",
                createdAt = now - 300_000L
            ),
            RideEntity(
                category = RideCategory.NORMAL.name,
                status = RideStatus.COMPLETED.name,
                passengerName = "Rohan Sengupta",
                passengerRating = 4.9,
                pickupAddress = "Hauz Khas Village",
                dropAddress = "Noida Sector 62",
                distanceKm = 21.6,
                durationLabel = "44 min",
                baseFare = 65.0,
                distanceFare = 410.0,
                bonusFare = 40.0,
                platformFee = 47.0,
                netEarning = 468.0,
                isPriority = false,
                notes = "Paid via UPI • 5★ tip received",
                scheduledTime = "Today, 2:15 PM",
                createdAt = now - 3_600_000L
            )
        )
    }

    fun initialTransactions(): List<PayoutTransactionEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            PayoutTransactionEntity(
                title = "City Ride #CR-9041",
                subtitle = "Hauz Khas → Noida Sec 62 • Gold 10% fee",
                category = "RIDE_EARNING",
                amount = 468.0,
                isCredit = true,
                status = "COMPLETED",
                referenceCode = "CAP10-R9041",
                timestampLabel = "Today, 2:59 PM",
                createdAt = now - 3_600_000L
            ),
            PayoutTransactionEntity(
                title = "Fuel Cashback (HPCL)",
                subtitle = "6% Gold Tier discount on ₹2,100 CNG",
                category = "FUEL_DISCOUNT",
                amount = 126.0,
                isCredit = true,
                status = "COMPLETED",
                referenceCode = "HPCL-7721",
                timestampLabel = "Today, 11:20 AM",
                createdAt = now - 7_200_000L
            ),
            PayoutTransactionEntity(
                title = "Instant Payout to HDFC",
                subtitle = "Bank A/C •••• 4419 via IMPS",
                category = "INSTANT_PAYOUT",
                amount = 3200.0,
                isCredit = false,
                status = "COMPLETED",
                referenceCode = "IMPS-61842",
                timestampLabel = "Yesterday, 8:45 PM",
                createdAt = now - 86_400_000L
            ),
            PayoutTransactionEntity(
                title = "Gold Weekly Streak Bonus",
                subtitle = "Completed 28 rides with 4.86★ rating",
                category = "TIER_BONUS",
                amount = 1250.0,
                isCredit = true,
                status = "COMPLETED",
                referenceCode = "GOLD-WK52",
                timestampLabel = "Mon, 9:00 AM",
                createdAt = now - 172_800_000L
            ),
            PayoutTransactionEntity(
                title = "Medical Priority Ride #MD-204",
                subtitle = "AIIMS Gate 1 → Apollo Sarita Vihar • 0% fee",
                category = "RIDE_EARNING",
                amount = 540.0,
                isCredit = true,
                status = "COMPLETED",
                referenceCode = "CAP10-M204",
                timestampLabel = "Sun, 4:10 PM",
                createdAt = now - 259_200_000L
            )
        )
    }

    fun initialKycDocs(): List<KycDocumentEntity> = listOf(
        KycDocumentEntity(
            docType = "DL",
            title = "Commercial Driving Licence",
            subtitle = "LMV-TR / Yellow Badge • Valid till 2031",
            docNumberMasked = "DL-04 2019 •••• 841",
            status = KycStatus.VERIFIED.name,
            autoCheckNote = "Vahan & Parivahan auto-verified",
            lastUpdatedLabel = "Verified 14 Mar 2026"
        ),
        KycDocumentEntity(
            docType = "AADHAAR",
            title = "Aadhaar e-KYC",
            subtitle = "Identity & Address proof via DigiLocker",
            docNumberMasked = "XXXX XXXX 7291",
            status = KycStatus.VERIFIED.name,
            autoCheckNote = "Biometric & face match 99.1%",
            lastUpdatedLabel = "Verified 14 Mar 2026"
        ),
        KycDocumentEntity(
            docType = "PAN",
            title = "PAN Card Verification",
            subtitle = "Linked for instant payout & 1% TDS",
            docNumberMasked = "ABCPV •••• K",
            status = KycStatus.VERIFIED.name,
            autoCheckNote = "NSDL name match confirmed",
            lastUpdatedLabel = "Verified 15 Mar 2026"
        ),
        KycDocumentEntity(
            docType = "BACKGROUND_CHECK",
            title = "Police Background Clearance",
            subtitle = "Annual safety renewal certificate due",
            docNumberMasked = "PCC-DL-2026-0918",
            status = KycStatus.PENDING.name,
            autoCheckNote = "Auto-approval in progress (24h ETA)",
            lastUpdatedLabel = "Updated 2 days ago"
        )
    )

    fun initialSafetyAlerts(): List<SafetyAlertEntity> = listOf(
        SafetyAlertEntity(
            alertType = "BREAKDOWN",
            title = "Tyre Puncture Assist Closed",
            message = "Nearby CAP10 partner Amit S. arrived in 7 minutes with spare kit.",
            locationLabel = "NH-48 Near Mahipalpur Flyover",
            nearbyDriversNotified = 6,
            status = "RESOLVED",
            timestampLabel = "Dec 21, 10:42 PM",
            createdAt = System.currentTimeMillis() - 600_000_000L
        )
    )

    fun initialCommunityEvents(): List<CommunityEventEntity> = listOf(
        CommunityEventEntity(
            id = 1,
            title = "CAP10 Annual Driver Summit 2027",
            subtitle = "Top earner awards, health insurance camp, EV upgrade subsidies & family dinner.",
            category = "Annual Program",
            dateLabel = "18 Jan 2027",
            timeLabel = "10:00 AM – 5:30 PM",
            venue = "Jawaharlal Nehru Stadium Auditorium",
            city = "New Delhi",
            capacity = 800,
            registeredCount = 614,
            isRsvped = true,
            isFeatured = true
        ),
        CommunityEventEntity(
            id = 2,
            title = "Emergency First-Aid & CPR Workshop",
            subtitle = "Certified Red Cross training for Medical Emergency priority ride partners.",
            category = "Safety Training",
            dateLabel = "29 Jan 2027",
            timeLabel = "2:00 PM – 4:30 PM",
            venue = "CAP10 Training Hub, Okhla Phase III",
            city = "New Delhi",
            capacity = 120,
            registeredCount = 87,
            isRsvped = false,
            isFeatured = false
        ),
        CommunityEventEntity(
            id = 3,
            title = "Tax Filing & EV Loan Helpdesk",
            subtitle = "Free CA consultation for ITR, GST refunds & 0% down-payment EV fleet offers.",
            category = "Financial Welfare",
            dateLabel = "06 Feb 2027",
            timeLabel = "11:00 AM – 3:00 PM",
            venue = "Sector 62 Community Hall",
            city = "Noida",
            capacity = 200,
            registeredCount = 132,
            isRsvped = false,
            isFeatured = false
        ),
        CommunityEventEntity(
            id = 4,
            title = "Family Health & Eye Checkup Camp",
            subtitle = "Free vision test, BP/sugar screening & medicines for drivers and their families.",
            category = "Health Camp",
            dateLabel = "19 Feb 2027",
            timeLabel = "9:00 AM – 1:30 PM",
            venue = "Leisure Valley Park Pavilion",
            city = "Gurugram",
            capacity = 350,
            registeredCount = 248,
            isRsvped = false,
            isFeatured = false
        )
    )
}
