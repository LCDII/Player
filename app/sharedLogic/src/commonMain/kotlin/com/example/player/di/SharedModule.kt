package com.example.player.di

import com.example.player.data.MusicRepositoryImpl
import com.example.player.data.ProfileRepositoryImpl
import com.example.player.domain.MusicRepository
import com.example.player.domain.ProfileRepository
import org.koin.dsl.module

val sharedModule = module {
    single<MusicRepository> { MusicRepositoryImpl(get()) }
    single<ProfileRepository> { ProfileRepositoryImpl(get()) }
}
