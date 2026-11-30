package com.example.dossierr.di

import com.example.dossierr.data.repository.AuthRepositoryImpl
import com.example.dossierr.data.repository.CertificateRepositoryImpl
import com.example.dossierr.domain.repository.CertificateRepository
import com.example.dossierr.data.repository.EducationRepositoryImpl
import com.example.dossierr.data.repository.MediaRepositoryImpl
import com.example.dossierr.data.repository.PortfolioRepositoryImpl
import com.example.dossierr.data.repository.UserRepositoryImpl
import com.example.dossierr.data.repository.WorkRepositoryImpl
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.EducationRepository
import com.example.dossierr.domain.repository.MediaRepository
import com.example.dossierr.domain.repository.PortfolioRepository
import com.example.dossierr.domain.repository.UserRepository
import com.example.dossierr.domain.repository.WorkRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    // =================================================
    // Authentication Repository
    // =================================================

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implementation: AuthRepositoryImpl
    ): AuthRepository


    // =================================================
    // User Repository
    // =================================================

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        implementation: UserRepositoryImpl
    ): UserRepository


    // =================================================
    // Portfolio Repository
    // =================================================

    @Binds
    @Singleton
    abstract fun bindPortfolioRepository(
        implementation: PortfolioRepositoryImpl
    ): PortfolioRepository


    // =================================================
    // Work Repository
    // =================================================

    @Binds
    @Singleton
    abstract fun bindWorkRepository(
        implementation: WorkRepositoryImpl
    ): WorkRepository


    // =================================================
    // Education Repository
    // =================================================

    @Binds
    @Singleton
    abstract fun bindEducationRepository(
        implementation: EducationRepositoryImpl
    ): EducationRepository


    @Binds
    @Singleton
    abstract fun bindCertificateRepository(
        implementation: CertificateRepositoryImpl
    ): CertificateRepository

    // =================================================
    // Media Repository
    // =================================================

    @Binds
    @Singleton
    abstract fun bindMediaRepository(
        implementation: MediaRepositoryImpl
    ): MediaRepository

    // =================================================
    // Notification Repository
    // =================================================

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        implementation: com.example.dossierr.data.repository.NotificationRepositoryImpl
    ): com.example.dossierr.domain.repository.NotificationRepository
}