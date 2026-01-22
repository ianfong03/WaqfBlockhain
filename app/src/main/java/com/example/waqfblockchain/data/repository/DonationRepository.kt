package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Donation
import com.example.waqfblockchain.data.model.DonationStatus
import kotlinx.coroutines.flow.Flow

interface DonationRepository {
    suspend fun createDonation(donation: Donation): Resource<String>
    suspend fun updateDonation(donation: Donation): Resource<Unit>
    suspend fun deleteDonation(donationId: String): Resource<Unit>
    suspend fun getDonationById(donationId: String): Resource<Donation?>
    suspend fun getAllDonations(): Resource<List<Donation>>
    suspend fun getDonationsByDonor(donorId: String): Resource<List<Donation>>
    suspend fun getDonationsByAsset(assetId: String): Resource<List<Donation>>
    suspend fun updateDonationStatus(donationId: String, status: DonationStatus, transactionId: String?): Resource<Unit>
    fun observeDonationsByDonor(donorId: String): Flow<List<Donation>>
    fun observeDonationsByAsset(assetId: String): Flow<List<Donation>>
    fun observeAllDonations(): Flow<List<Donation>>
}
