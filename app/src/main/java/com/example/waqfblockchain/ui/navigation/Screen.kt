package com.example.waqfblockchain.ui.navigation

sealed class Screen(val route: String) {
    // Public (Guest Access)
    data object PublicBlockchain : Screen("public_blockchain")
    data object PublicTransactionDetail : Screen("public_transaction_detail/{transactionId}") {
        fun createRoute(transactionId: String) = "public_transaction_detail/$transactionId"
    }

    // Auth
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Shared Profile
    data object UserProfile : Screen("user_profile")
    data object EditProfile : Screen("edit_profile")

    // Admin
    data object AdminDashboard : Screen("admin_dashboard")
    data object AdminUserManagement : Screen("admin_user_management")
    data object AdminTrusteeApprovals : Screen("admin_trustee_approvals")
    data object AdminAllAssets : Screen("admin_all_assets")
    data object AdminAllTransactions : Screen("admin_all_transactions")
    data object AdminActivityHistory : Screen("admin_activity_history")

    // Trustee
    data object TrusteeDashboard : Screen("trustee_dashboard")
    data object TrusteeMyAssets : Screen("trustee_my_assets")
    data object TrusteeAssetDetail : Screen("trustee_asset_detail/{assetId}") {
        fun createRoute(assetId: String) = "trustee_asset_detail/$assetId"
    }
    data object TrusteeCreateAsset : Screen("trustee_create_asset")
    data object TrusteeEditAsset : Screen("trustee_edit_asset/{assetId}") {
        fun createRoute(assetId: String) = "trustee_edit_asset/$assetId"
    }
    data object TrusteeDistributions : Screen("trustee_distributions")
    data object TrusteeCreateDistribution : Screen("trustee_create_distribution/{assetId}") {
        fun createRoute(assetId: String) = "trustee_create_distribution/$assetId"
    }
    data object TrusteeBenefitRequests : Screen("trustee_benefit_requests/{assetId}") {
        fun createRoute(assetId: String) = "trustee_benefit_requests/$assetId"
    }
    data object TrusteeActivityHistory : Screen("trustee_activity_history")
    data object TrusteeDistributionDetail : Screen("trustee_distribution_detail/{distributionId}") {
        fun createRoute(distributionId: String) = "trustee_distribution_detail/$distributionId"
    }

    // Donor
    data object DonorDashboard : Screen("donor_dashboard")
    data object DonorWaqfProjects : Screen("donor_waqf_projects")
    data object DonorProjectDetail : Screen("donor_project_detail/{assetId}") {
        fun createRoute(assetId: String) = "donor_project_detail/$assetId"
    }
    data object DonorMakeDonation : Screen("donor_make_donation/{assetId}") {
        fun createRoute(assetId: String) = "donor_make_donation/$assetId"
    }
    data object DonorHistory : Screen("donor_history")

    // Beneficiary
    data object BeneficiaryDashboard : Screen("beneficiary_dashboard")
    data object BeneficiaryEligibleBenefits : Screen("beneficiary_eligible_benefits")
    data object BeneficiaryRequestAssistance : Screen("beneficiary_request_assistance/{assetId}") {
        fun createRoute(assetId: String) = "beneficiary_request_assistance/$assetId"
    }
    data object BeneficiaryMyRequests : Screen("beneficiary_my_requests")
    data object BeneficiaryReceivedDistributions : Screen("beneficiary_received_distributions")
    data object BeneficiaryActivityHistory : Screen("beneficiary_activity_history")
}

fun getStartDestinationForRole(role: String): String {
    return when (role) {
        "ADMIN" -> Screen.AdminDashboard.route
        "TRUSTEE" -> Screen.TrusteeDashboard.route
        "DONOR" -> Screen.DonorDashboard.route
        "BENEFICIARY" -> Screen.BeneficiaryDashboard.route
        else -> Screen.Login.route
    }
}
