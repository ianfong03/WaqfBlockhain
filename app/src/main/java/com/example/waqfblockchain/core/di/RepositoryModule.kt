package com.example.waqfblockchain.core.di

import com.example.waqfblockchain.data.repository.AuthRepository
import com.example.waqfblockchain.data.repository.AuthRepositoryImpl
import com.example.waqfblockchain.data.repository.BenefitRequestRepository
import com.example.waqfblockchain.data.repository.BenefitRequestRepositoryImpl
import com.example.waqfblockchain.data.repository.DistributionRepository
import com.example.waqfblockchain.data.repository.DistributionRepositoryImpl
import com.example.waqfblockchain.data.repository.DonationRepository
import com.example.waqfblockchain.data.repository.DonationRepositoryImpl
import com.example.waqfblockchain.data.repository.TransactionRepository
import com.example.waqfblockchain.data.repository.TransactionRepositoryImpl
import com.example.waqfblockchain.data.repository.TrusteeRegistrationRepository
import com.example.waqfblockchain.data.repository.TrusteeRegistrationRepositoryImpl
import com.example.waqfblockchain.data.repository.UserRepository
import com.example.waqfblockchain.data.repository.UserRepositoryImpl
import com.example.waqfblockchain.data.repository.WaqfAssetRepository
import com.example.waqfblockchain.data.repository.WaqfAssetRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindWaqfAssetRepository(
        waqfAssetRepositoryImpl: WaqfAssetRepositoryImpl
    ): WaqfAssetRepository

    @Binds
    @Singleton
    abstract fun bindDonationRepository(
        donationRepositoryImpl: DonationRepositoryImpl
    ): DonationRepository

    @Binds
    @Singleton
    abstract fun bindDistributionRepository(
        distributionRepositoryImpl: DistributionRepositoryImpl
    ): DistributionRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        transactionRepositoryImpl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindBenefitRequestRepository(
        benefitRequestRepositoryImpl: BenefitRequestRepositoryImpl
    ): BenefitRequestRepository

    @Binds
    @Singleton
    abstract fun bindTrusteeRegistrationRepository(
        trusteeRegistrationRepositoryImpl: TrusteeRegistrationRepositoryImpl
    ): TrusteeRegistrationRepository
}
