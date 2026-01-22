package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.Distribution
import com.example.waqfblockchain.data.model.DistributionStatus
import kotlinx.coroutines.flow.Flow

interface DistributionRepository {
    suspend fun createDistribution(distribution: Distribution): Resource<String>
    suspend fun updateDistribution(distribution: Distribution): Resource<Unit>
    suspend fun getDistributionById(distributionId: String): Resource<Distribution?>
    suspend fun getAllDistributions(): Resource<List<Distribution>>
    suspend fun getDistributionsByTrustee(trusteeId: String): Resource<List<Distribution>>
    suspend fun getDistributionsByBeneficiary(beneficiaryId: String): Resource<List<Distribution>>
    suspend fun getDistributionsByAsset(assetId: String): Resource<List<Distribution>>
    suspend fun updateDistributionStatus(distributionId: String, status: DistributionStatus): Resource<Unit>
    fun observeDistributionsByTrustee(trusteeId: String): Flow<List<Distribution>>
    fun observeDistributionsByBeneficiary(beneficiaryId: String): Flow<List<Distribution>>
    fun observeDistributionsByAsset(assetId: String): Flow<List<Distribution>>
    fun observeAllDistributions(): Flow<List<Distribution>>
}
