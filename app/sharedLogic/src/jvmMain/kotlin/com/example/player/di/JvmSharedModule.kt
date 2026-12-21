package com.example.player.di

import com.example.player.data.auth.JvmAuthRepository
import com.example.player.data.customizer.JvmTrackTrimmer
import com.example.player.data.download.JvmTrackDownloader
import com.example.player.domain.AuthRepository
import com.example.player.domain.customizer.TrackTrimmer
import com.example.player.domain.download.TrackDownloader
import org.koin.dsl.module

val jvmSharedModule = module {
    single<AuthRepository> { JvmAuthRepository(get(), get()) }
    single<TrackDownloader> { JvmTrackDownloader() }
    single<TrackTrimmer> { JvmTrackTrimmer() }
}
