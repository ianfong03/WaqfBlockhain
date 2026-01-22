package com.example.waqfblockchain.data.repository

import com.example.waqfblockchain.core.common.Resource
import com.example.waqfblockchain.data.model.AssetStatus
import com.example.waqfblockchain.data.model.WaqfAsset
import kotlinx.coroutines.flow.Flow

interface WaqfAssetRepository {
    suspend fun createAsset(asset: WaqfAsset): Resource<String>
    suspend fun updateAsset(asset: WaqfAsset): Resource<Unit>
    suspend fun deleteAsset(assetId: String): Resource<Unit>
    suspend fun getAssetById(assetId: String): Resource<WaqfAsset?>
    suspend fun getAllAssets(): Resource<List<WaqfAsset>>
    suspend fun getAssetsByTrustee(trusteeId: String): Resource<List<WaqfAsset>>
    suspend fun getActiveAssets(): Resource<List<WaqfAsset>>
    suspend fun updateAssetStatus(assetId: String, status: AssetStatus): Resource<Unit>
    suspend fun updateDonationTotal(assetId: String, amount: Double): Resource<Unit>
    suspend fun updateDistributionTotal(assetId: String, amount: Double): Resource<Unit>
    fun observeAllAssets(): Flow<List<WaqfAsset>>
    fun observeActiveAssets(): Flow<List<WaqfAsset>>
    fun observeAssetsByTrustee(trusteeId: String): Flow<List<WaqfAsset>>
    fun observeAsset(assetId: String): Flow<WaqfAsset?>
}
