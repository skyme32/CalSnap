package com.skyme32.calsnap.di

import android.content.Context
import com.skyme32.calsnap.data.calendar.AndroidCalendarRepository
import com.skyme32.calsnap.data.ocr.MlKitOcrRepository
import com.skyme32.calsnap.domain.repository.CalendarRepository
import com.skyme32.calsnap.domain.repository.OcrRepository
import com.skyme32.calsnap.domain.usecase.CalendarUseCase
import com.skyme32.calsnap.domain.usecase.ScanScheduleUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOcrRepository(@ApplicationContext context: Context):
            OcrRepository = MlKitOcrRepository(context)

    @Provides
    @Singleton
    fun provideCalendarRepository(@ApplicationContext context: Context):
            CalendarRepository = AndroidCalendarRepository(context)

    @Provides
    fun provideScanScheduleUseCase(ocrRepository: OcrRepository):
            ScanScheduleUseCase = ScanScheduleUseCase(ocrRepository)

    @Provides
    fun provideCalendarUseCaseUseCase(calendarRepository: CalendarRepository):
            CalendarUseCase = CalendarUseCase(calendarRepository)
}