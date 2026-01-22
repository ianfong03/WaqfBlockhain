package com.example.waqfblockchain.core.common

object Constants {
    // Firestore Collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_WAQF_ASSETS = "waqf_assets"
    const val COLLECTION_DONATIONS = "donations"
    const val COLLECTION_DISTRIBUTIONS = "distributions"
    const val COLLECTION_TRANSACTIONS = "transactions"
    const val COLLECTION_BENEFIT_REQUESTS = "benefit_requests"
    const val COLLECTION_TRUSTEE_REGISTRATIONS = "trustee_registrations"
    const val COLLECTION_APP_CONFIG = "app_config"

    // App Config Document IDs
    const val CONFIG_BLOCKCHAIN = "blockchain_config"
    const val CONFIG_ADMIN = "admin_config"

    // Genesis Block
    const val GENESIS_HASH = "0"
    const val GENESIS_BLOCK_NUMBER = 0L

    // Admin Registration Code
    const val ADMIN_REGISTRATION_CODE = "WAQF_ADMIN_2024"

    // Fixed Admin Account
    const val FIXED_ADMIN_EMAIL = "admin@waqfblockchain.com"
    const val FIXED_ADMIN_PASSWORD = "WaqfAdmin@2024"
    const val FIXED_ADMIN_DISPLAY_NAME = "System Administrator"
}
