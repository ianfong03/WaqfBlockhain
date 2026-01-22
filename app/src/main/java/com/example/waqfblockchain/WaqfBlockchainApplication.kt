package com.example.waqfblockchain

import android.app.Application
import com.example.waqfblockchain.core.init.AdminSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class WaqfBlockchainApplication : Application() {

    @Inject
    lateinit var adminSeeder: AdminSeeder

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        // Ensure admin account exists on app startup
        applicationScope.launch {
            adminSeeder.ensureAdminExists()
        }
    }
}
