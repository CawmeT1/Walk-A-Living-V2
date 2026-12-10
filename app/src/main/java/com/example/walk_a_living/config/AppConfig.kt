package com.example.walk_a_living.config

object AppConfig {
    /**
     * Build flag to enable or disable manual step entry for demonstration.
     * Set to false for production release builds to completely hide manual entry.
     */
    const val ENABLE_DEMO_MANUAL_ENTRY = true

    /**
     * Shared secret string used for prototype-level cryptographic checksum generation & validation.
     * Stored locally on both the customer app and the father's helper page for trusted trial builds.
     */
    const val SECRET = "LEKGALONG_PILOT_2026_SECRET"

    /**
     * Helper's WhatsApp number for prefilled customer application help requests (international format without leading +).
     * e.g. "27820000000" for South Africa.
     */
    const val HELPER_WHATSAPP_NUMBER = "27820000000"
}
