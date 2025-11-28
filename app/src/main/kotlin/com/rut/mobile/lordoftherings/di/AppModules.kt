package com.rut.mobile.lordoftherings.di

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.rut.mobile.lordoftherings.BuildConfig
import com.rut.mobile.lordoftherings.data.local.LotrDatabase
import com.rut.mobile.lordoftherings.data.local.characters.CharacterLocalDataSource
import com.rut.mobile.lordoftherings.data.remote.OneApiHttpClientFactory
import com.rut.mobile.lordoftherings.data.repository.CharacterRepositoryImpl
import com.rut.mobile.lordoftherings.data.source.remote.characters.CharacterRemoteDataSource
import com.rut.mobile.lordoftherings.data.source.remote.characters.CharacterRemoteDataSourceImpl
import com.rut.mobile.lordoftherings.data.usecase.GetCharactersUseCaseImpl
import com.rut.mobile.lordoftherings.data.usecase.ObserveCharactersUseCaseImpl
import com.rut.mobile.lordoftherings.data.usecase.RefreshCharactersUseCaseImpl
import com.rut.mobile.lordoftherings.data.usecase.GetMaxStoredPageUseCaseImpl
import com.rut.mobile.lordoftherings.auth.data.AuthRepositoryImpl
import com.rut.mobile.lordoftherings.auth.domain.AuthRepository
import com.rut.mobile.lordoftherings.domain.repository.CharacterRepository
import com.rut.mobile.lordoftherings.domain.usecase.GetCharactersUseCase
import com.rut.mobile.lordoftherings.domain.usecase.GetMaxStoredPageUseCase
import com.rut.mobile.lordoftherings.domain.usecase.ObserveCharactersUseCase
import com.rut.mobile.lordoftherings.domain.usecase.RefreshCharactersUseCase
import com.rut.mobile.lordoftherings.home.presentation.HomeViewModel
import com.rut.mobile.lordoftherings.settings.SettingsViewModel
import com.rut.mobile.lordoftherings.settings.data.repository.BackupRepositoryImpl
import com.rut.mobile.lordoftherings.settings.data.repository.SettingsRepositoryImpl
import com.rut.mobile.lordoftherings.settings.domain.repository.BackupRepository
import com.rut.mobile.lordoftherings.settings.domain.repository.SettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

object AppModules {
    val networkModule =
        module {
            single {
                OneApiHttpClientFactory(
                    baseUrl = BuildConfig.THE_ONE_API_BASE_URL,
                    token = BuildConfig.THE_ONE_API_KEY,
                ).create()
            }
            single {
                Room.databaseBuilder(
                    androidContext(),
                    LotrDatabase::class.java,
                    "lotr.db",
                ).fallbackToDestructiveMigration().build()
            }
        }

    val dataModule =
        module {
            single<CharacterRemoteDataSource> { CharacterRemoteDataSourceImpl(get()) }
            single { get<LotrDatabase>().characterDao() }
            single { CharacterLocalDataSource(get()) }
            single<CharacterRepository> { CharacterRepositoryImpl(get(), get()) }
        }

    val domainModule =
        module {
            single<GetCharactersUseCase> { GetCharactersUseCaseImpl(get()) }
            single<ObserveCharactersUseCase> { ObserveCharactersUseCaseImpl(get()) }
            single<RefreshCharactersUseCase> { RefreshCharactersUseCaseImpl(get()) }
            single<GetMaxStoredPageUseCase> { GetMaxStoredPageUseCaseImpl(get()) }
        }

    val featureModule =
        module {
            viewModel { HomeViewModel(get(), get(), get()) }
        }

    val settingsModule =
        module {
            single<SharedPreferences> {
                androidContext().getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
            }
            single<DataStore<Preferences>> {
                PreferenceDataStoreFactory.create(
                    scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
                    produceFile = { androidContext().preferencesDataStoreFile("settings_datastore") },
                )
            }
            single<SettingsRepository> { SettingsRepositoryImpl(get(), get()) }
            single<BackupRepository> { BackupRepositoryImpl(androidContext(), get()) }
            single<AuthRepository> {
                AuthRepositoryImpl(
                    androidContext().getSharedPreferences("auth_prefs", Context.MODE_PRIVATE),
                )
            }
            viewModel { SettingsViewModel(get(), get(), get()) }
        }

    val all = listOf(networkModule, dataModule, domainModule, featureModule, settingsModule)
}
