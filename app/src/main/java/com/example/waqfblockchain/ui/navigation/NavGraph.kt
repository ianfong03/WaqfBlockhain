package com.example.waqfblockchain.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.waqfblockchain.ui.admin.AdminAllAssetsScreen
import com.example.waqfblockchain.ui.admin.AdminAllTransactionsScreen
import com.example.waqfblockchain.ui.admin.AdminDashboardScreen
import com.example.waqfblockchain.ui.admin.AdminTrusteeApprovalsScreen
import com.example.waqfblockchain.ui.admin.AdminUserManagementScreen
import com.example.waqfblockchain.ui.auth.AuthViewModel
import com.example.waqfblockchain.ui.auth.LoginScreen
import com.example.waqfblockchain.ui.auth.RegisterScreen
import com.example.waqfblockchain.ui.auth.SplashScreen
import com.example.waqfblockchain.ui.beneficiary.BeneficiaryActivityHistoryScreen
import com.example.waqfblockchain.ui.beneficiary.BeneficiaryDashboardScreen
import com.example.waqfblockchain.ui.beneficiary.BeneficiaryViewModel
import com.example.waqfblockchain.ui.beneficiary.BeneficiaryEligibleBenefitsScreen
import com.example.waqfblockchain.ui.beneficiary.BeneficiaryMyRequestsScreen
import com.example.waqfblockchain.ui.beneficiary.BeneficiaryReceivedDistributionsScreen
import com.example.waqfblockchain.ui.beneficiary.BeneficiaryRequestAssistanceScreen
import com.example.waqfblockchain.ui.donor.DonorDashboardScreen
import com.example.waqfblockchain.ui.donor.DonorHistoryScreen
import com.example.waqfblockchain.ui.donor.DonorMakeDonationScreen
import com.example.waqfblockchain.ui.donor.DonorProjectDetailScreen
import com.example.waqfblockchain.ui.donor.DonorViewModel
import com.example.waqfblockchain.ui.donor.DonorWaqfProjectsScreen
import com.example.waqfblockchain.ui.trustee.TrusteeAssetDetailScreen
import com.example.waqfblockchain.ui.trustee.TrusteeBenefitRequestsScreen
import com.example.waqfblockchain.ui.trustee.TrusteeCreateAssetScreen
import com.example.waqfblockchain.ui.profile.EditProfileScreen
import com.example.waqfblockchain.ui.profile.UserProfileScreen
import com.example.waqfblockchain.ui.publicview.PublicBlockchainScreen
import com.example.waqfblockchain.ui.publicview.PublicTransactionDetailScreen
import com.example.waqfblockchain.ui.trustee.TrusteeActivityHistoryScreen
import com.example.waqfblockchain.ui.trustee.TrusteeCreateDistributionScreen
import com.example.waqfblockchain.ui.trustee.TrusteeDashboardScreen
import com.example.waqfblockchain.ui.trustee.TrusteeViewModel
import com.example.waqfblockchain.ui.trustee.TrusteeDistributionDetailScreen
import com.example.waqfblockchain.ui.trustee.TrusteeDistributionsScreen
import com.example.waqfblockchain.ui.trustee.TrusteeEditAssetScreen
import com.example.waqfblockchain.ui.trustee.TrusteeMyAssetsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.authState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth Screens
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToMain = { role ->
                    navController.navigate(getStartDestinationForRole(role)) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                authState = authState
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authState = authState,
                onLogin = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToMain = { role ->
                    navController.navigate(getStartDestinationForRole(role)) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToPublicBlockchain = {
                    navController.navigate(Screen.PublicBlockchain.route)
                },
                onClearError = { authViewModel.clearError() }
            )
        }

        // Public Blockchain (Guest Access)
        composable(Screen.PublicBlockchain.route) {
            PublicBlockchainScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.PublicBlockchain.route) { inclusive = true }
                    }
                },
                onNavigateToTransactionDetail = { transactionId ->
                    navController.navigate(Screen.PublicTransactionDetail.createRoute(transactionId))
                }
            )
        }

        composable(
            route = Screen.PublicTransactionDetail.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
            PublicTransactionDetailScreen(
                transactionId = transactionId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authState = authState,
                onRegister = { email, password, displayName, role, phone, address, org, exp, cat ->
                    authViewModel.register(email, password, displayName, role, phone, address, org, exp, cat)
                },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMain = { role ->
                    authViewModel.resetRegistrationSuccess()
                    navController.navigate(getStartDestinationForRole(role)) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onClearError = { authViewModel.clearError() }
            )
        }

        // Shared Profile Screens
        composable(Screen.UserProfile.route) {
            UserProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { navController.navigate(Screen.EditProfile.route) }
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onProfileUpdated = { navController.popBackStack() }
            )
        }

        // Admin Screens
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                onNavigateToUserManagement = { navController.navigate(Screen.AdminUserManagement.route) },
                onNavigateToTrusteeApprovals = { navController.navigate(Screen.AdminTrusteeApprovals.route) },
                onNavigateToAllAssets = { navController.navigate(Screen.AdminAllAssets.route) },
                onNavigateToAllTransactions = { navController.navigate(Screen.AdminAllTransactions.route) },
                onNavigateToProfile = { navController.navigate(Screen.UserProfile.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminUserManagement.route) {
            AdminUserManagementScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminTrusteeApprovals.route) {
            AdminTrusteeApprovalsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminAllAssets.route) {
            AdminAllAssetsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminAllTransactions.route) {
            AdminAllTransactionsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Trustee Screens - Share ViewModel across all trustee screens
        composable(Screen.TrusteeDashboard.route) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeDashboardScreen(
                viewModel = sharedViewModel,
                onNavigateToMyAssets = { navController.navigate(Screen.TrusteeMyAssets.route) },
                onNavigateToDistributions = { navController.navigate(Screen.TrusteeDistributions.route) },
                onNavigateToAssetDetail = { assetId ->
                    navController.navigate(Screen.TrusteeAssetDetail.createRoute(assetId))
                },
                onNavigateToActivityHistory = { navController.navigate(Screen.TrusteeActivityHistory.route) },
                onNavigateToProfile = { navController.navigate(Screen.UserProfile.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.TrusteeMyAssets.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeMyAssetsScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateAsset = { navController.navigate(Screen.TrusteeCreateAsset.route) },
                onNavigateToAssetDetail = { assetId ->
                    navController.navigate(Screen.TrusteeAssetDetail.createRoute(assetId))
                }
            )
        }

        composable(
            route = Screen.TrusteeAssetDetail.route,
            arguments = listOf(navArgument("assetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeAssetDetailScreen(
                viewModel = sharedViewModel,
                assetId = assetId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { navController.navigate(Screen.TrusteeEditAsset.createRoute(assetId)) },
                onNavigateToCreateDistribution = {
                    navController.navigate(Screen.TrusteeCreateDistribution.createRoute(assetId))
                },
                onNavigateToBenefitRequests = {
                    navController.navigate(Screen.TrusteeBenefitRequests.createRoute(assetId))
                }
            )
        }

        composable(Screen.TrusteeCreateAsset.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeCreateAssetScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() },
                onAssetCreated = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TrusteeEditAsset.route,
            arguments = listOf(navArgument("assetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeEditAssetScreen(
                viewModel = sharedViewModel,
                assetId = assetId,
                onNavigateBack = { navController.popBackStack() },
                onAssetUpdated = { navController.popBackStack() }
            )
        }

        composable(Screen.TrusteeDistributions.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeDistributionsScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDistributionDetail = { distributionId ->
                    navController.navigate(Screen.TrusteeDistributionDetail.createRoute(distributionId))
                }
            )
        }

        composable(
            route = Screen.TrusteeDistributionDetail.route,
            arguments = listOf(navArgument("distributionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val distributionId = backStackEntry.arguments?.getString("distributionId") ?: ""
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeDistributionDetailScreen(
                viewModel = sharedViewModel,
                distributionId = distributionId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TrusteeCreateDistribution.route,
            arguments = listOf(navArgument("assetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeCreateDistributionScreen(
                viewModel = sharedViewModel,
                assetId = assetId,
                onNavigateBack = { navController.popBackStack() },
                onDistributionCreated = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TrusteeBenefitRequests.route,
            arguments = listOf(navArgument("assetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeBenefitRequestsScreen(
                viewModel = sharedViewModel,
                assetId = assetId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Donor Screens - Share ViewModel across all donor screens
        composable(Screen.DonorDashboard.route) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.DonorDashboard.route)
            }
            val sharedViewModel: DonorViewModel = hiltViewModel(parentEntry)
            DonorDashboardScreen(
                viewModel = sharedViewModel,
                onNavigateToProjects = { navController.navigate(Screen.DonorWaqfProjects.route) },
                onNavigateToHistory = { navController.navigate(Screen.DonorHistory.route) },
                onNavigateToProjectDetail = { assetId ->
                    navController.navigate(Screen.DonorProjectDetail.createRoute(assetId))
                },
                onNavigateToProfile = { navController.navigate(Screen.UserProfile.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.DonorWaqfProjects.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.DonorDashboard.route)
            }
            val sharedViewModel: DonorViewModel = hiltViewModel(parentEntry)
            DonorWaqfProjectsScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToProjectDetail = { assetId ->
                    navController.navigate(Screen.DonorProjectDetail.createRoute(assetId))
                }
            )
        }

        composable(
            route = Screen.DonorProjectDetail.route,
            arguments = listOf(navArgument("assetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.DonorDashboard.route)
            }
            val sharedViewModel: DonorViewModel = hiltViewModel(parentEntry)
            DonorProjectDetailScreen(
                viewModel = sharedViewModel,
                assetId = assetId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDonate = {
                    navController.navigate(Screen.DonorMakeDonation.createRoute(assetId))
                }
            )
        }

        composable(
            route = Screen.DonorMakeDonation.route,
            arguments = listOf(navArgument("assetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.DonorDashboard.route)
            }
            val sharedViewModel: DonorViewModel = hiltViewModel(parentEntry)
            DonorMakeDonationScreen(
                viewModel = sharedViewModel,
                assetId = assetId,
                onNavigateBack = { navController.popBackStack() },
                onDonationComplete = {
                    // ViewModel handles refresh internally via refreshTrigger
                    navController.popBackStack()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.DonorHistory.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.DonorDashboard.route)
            }
            val sharedViewModel: DonorViewModel = hiltViewModel(parentEntry)
            DonorHistoryScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Beneficiary Screens - Share ViewModel across all beneficiary screens
        composable(Screen.BeneficiaryDashboard.route) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.BeneficiaryDashboard.route)
            }
            val sharedViewModel: BeneficiaryViewModel = hiltViewModel(parentEntry)
            BeneficiaryDashboardScreen(
                viewModel = sharedViewModel,
                onNavigateToEligibleBenefits = { navController.navigate(Screen.BeneficiaryEligibleBenefits.route) },
                onNavigateToMyRequests = { navController.navigate(Screen.BeneficiaryMyRequests.route) },
                onNavigateToReceivedDistributions = { navController.navigate(Screen.BeneficiaryReceivedDistributions.route) },
                onNavigateToRequestAssistance = { assetId ->
                    navController.navigate(Screen.BeneficiaryRequestAssistance.createRoute(assetId))
                },
                onNavigateToActivityHistory = { navController.navigate(Screen.BeneficiaryActivityHistory.route) },
                onNavigateToProfile = { navController.navigate(Screen.UserProfile.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.BeneficiaryEligibleBenefits.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.BeneficiaryDashboard.route)
            }
            val sharedViewModel: BeneficiaryViewModel = hiltViewModel(parentEntry)
            BeneficiaryEligibleBenefitsScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRequestAssistance = { assetId ->
                    navController.navigate(Screen.BeneficiaryRequestAssistance.createRoute(assetId))
                }
            )
        }

        composable(
            route = Screen.BeneficiaryRequestAssistance.route,
            arguments = listOf(navArgument("assetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.BeneficiaryDashboard.route)
            }
            val sharedViewModel: BeneficiaryViewModel = hiltViewModel(parentEntry)
            BeneficiaryRequestAssistanceScreen(
                viewModel = sharedViewModel,
                assetId = assetId,
                onNavigateBack = { navController.popBackStack() },
                onRequestSubmitted = {
                    // ViewModel handles refresh internally via refreshTrigger
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.BeneficiaryMyRequests.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.BeneficiaryDashboard.route)
            }
            val sharedViewModel: BeneficiaryViewModel = hiltViewModel(parentEntry)
            BeneficiaryMyRequestsScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.BeneficiaryReceivedDistributions.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.BeneficiaryDashboard.route)
            }
            val sharedViewModel: BeneficiaryViewModel = hiltViewModel(parentEntry)
            BeneficiaryReceivedDistributionsScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.BeneficiaryActivityHistory.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.BeneficiaryDashboard.route)
            }
            val sharedViewModel: BeneficiaryViewModel = hiltViewModel(parentEntry)
            BeneficiaryActivityHistoryScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.TrusteeActivityHistory.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(Screen.TrusteeDashboard.route)
            }
            val sharedViewModel: TrusteeViewModel = hiltViewModel(parentEntry)
            TrusteeActivityHistoryScreen(
                viewModel = sharedViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
