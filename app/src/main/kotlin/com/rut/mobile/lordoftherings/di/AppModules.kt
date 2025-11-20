package com.rut.mobile.lordoftherings.di

import com.rut.mobile.lordoftherings.BuildConfig
import com.rut.mobile.lordoftherings.data.remote.OneApiHttpClientFactory
import com.rut.mobile.lordoftherings.data.repository.CharacterRepositoryImpl
import com.rut.mobile.lordoftherings.data.source.remote.characters.CharacterRemoteDataSource
import com.rut.mobile.lordoftherings.data.source.remote.characters.CharacterRemoteDataSourceImpl
import com.rut.mobile.lordoftherings.data.usecase.GetCharactersUseCaseImpl
import com.rut.mobile.lordoftherings.domain.repository.CharacterRepository
import com.rut.mobile.lordoftherings.domain.usecase.GetCharactersUseCase
import com.rut.mobile.lordoftherings.home.presentation.HomeViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

object AppModules {
    val networkModule =
        module {
            single {
                OneApiHttpClientFactory(
                    baseUrl = BuildConfig.THE_ONE_API_BASE_URL,
                    token = BuildConfig.THE_ONE_API_KEY,
                ).create()
            }
        }

    val dataModule =
        module {
            single<CharacterRemoteDataSource> { CharacterRemoteDataSourceImpl(get()) }
            single<CharacterRepository> { CharacterRepositoryImpl(get()) }
        }

    val domainModule =
        module {
            single<GetCharactersUseCase> { GetCharactersUseCaseImpl(get()) }
        }

    val featureModule =
        module {
            viewModel { HomeViewModel(get()) }
        }

    val all = listOf(networkModule, dataModule, domainModule, featureModule)
}
