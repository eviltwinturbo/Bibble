package com.bibble.app.di

import com.bibble.app.data.database.BabyDatabase
import com.bibble.app.data.repository.*
import com.bibble.app.services.*
import com.bibble.app.viewmodels.*
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    
    // Database
    single { BabyDatabase.getDatabase(androidContext()) }
    single { get<BabyDatabase>().babyDao() }
    single { get<BabyDatabase>().postDao() }
    single { get<BabyDatabase>().appointmentDao() }
    single { get<BabyDatabase>().storyDao() }
    
    // Repositories
    single<BabyRepository> { BabyRepositoryImpl(get()) }
    single<PostRepository> { PostRepositoryImpl(get()) }
    single<AppointmentRepository> { AppointmentRepositoryImpl(get()) }
    single<StoryRepository> { StoryRepositoryImpl(get()) }
    
    // Services
    single<AuthenticationService> { AuthenticationServiceImpl(androidContext()) }
    single<TextToSpeechService> { TextToSpeechServiceImpl(androidContext()) }
    single<SpeechRecognitionService> { SpeechRecognitionServiceImpl(androidContext()) }
    single<GoogleCalendarService> { GoogleCalendarServiceImpl(androidContext()) }
    
    // ViewModels
    viewModel { MainViewModel(get()) }
    viewModel { OnboardingViewModel(get()) }
    viewModel { TimelineViewModel(get(), get()) }
    viewModel { StoryTimeViewModel(get(), get(), get()) }
    viewModel { SmartsViewModel(get(), get()) }
    viewModel { AppointmentsViewModel(get(), get(), get()) }
    viewModel { ProfileViewModel(get(), get()) }
}