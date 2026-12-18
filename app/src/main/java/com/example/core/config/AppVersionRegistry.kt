package com.example.core.config

import com.example.BuildConfig
import java.util.Calendar
import java.util.TimeZone

/**
 * Centralized version and Ramadan 2027 metadata registry.
 * Aligned with Islamic Foundation Bangladesh 1448 AH (2027) official schedule.
 */
object AppVersionRegistry {
    const val APP_NAME = "Ramadan 2027"
    const val APP_NAME_BN = "রমজান ২০২৭"
    const val VERSION_NAME: String = BuildConfig.VERSION_NAME
    const val VERSION_CODE: Int = BuildConfig.VERSION_CODE
    const val RELEASE_CHANNEL = "Stable"
    const val DEVELOPER_NAME = "mirazKBR"
    const val BUILD_YEAR = 2027
    const val HIJRI_YEAR = 1448

    const val DEFAULT_DISTRICT_ID = "noakhali"
    const val REFERENCE_DISTRICT_ID = "dhaka"
    const val BANGLADESH_TIMEZONE_ID = "Asia/Dhaka"
    const val BANGLADESH_UTC_OFFSET_HOURS = 6.0

    /**
     * Islamic Foundation Bangladesh 1448 AH (2027) expected 1 Ramadan start date:
     * Tuesday, February 9, 2027 (subject to National Moon Sighting Committee confirmation).
     */
    const val BASE_START_YEAR = 2027
    const val BASE_START_MONTH_ZERO_BASED = Calendar.FEBRUARY
    const val BASE_START_DAY = 9
    const val RAMADAN_DAYS_COUNT = 30

    // Official source attribution
    const val OFFICIAL_SOURCE_NAME = "Islamic Foundation Bangladesh"
    const val OFFICIAL_SOURCE_NAME_BN = "ইসলামিক ফাউন্ডেশন বাংলাদেশ"
    const val OFFICIAL_SOURCE_URL = "https://islamicfoundation.gov.bd"
    const val COMMITTEE_CHAIR = "Mufti Mohammad Abdul Malek (Baitul Mukarram)"
    const val PROJECTED_QADR_DATE_EN = "Night of Sat, 6 Mar 2027"
    const val PROJECTED_QADR_DATE_BN = "৬ মার্চ ২০২৭ দিবাগত রাত"
    const val PROJECTED_EID_DATE_EN = "Thu, 11 Mar 2027 (Probable)"
    const val PROJECTED_EID_DATE_BN = "১১ মার্চ ২০২৭ (সম্ভাব্য)"

    val bangladeshTimeZone: TimeZone
        get() = TimeZone.getTimeZone(BANGLADESH_TIMEZONE_ID)
}
